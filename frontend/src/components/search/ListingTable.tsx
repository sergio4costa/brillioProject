import type { ReactNode } from 'react';
import {
  Box,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TableSortLabel,
  Typography,
} from '@mui/material';
import { useState } from 'react';
import INITIAL_SORT_DIRECTION from '../../constants/listingSort';
import type {
  ListingSearchPage,
  ListingSearchResult,
  ListingSortField,
  SortDirection,
} from '../../types/listing';
import sortListingResults from '../../utils/sortListingResults';

interface ListingTableProps {
  readonly data: ListingSearchPage
  readonly onPageChange: (page: number) => void
}

type TableColumn = {
  readonly key: ListingSortField
  readonly label: string
  readonly align?: 'right'
  readonly render: (result: ListingSearchResult) => ReactNode
}

const currencyFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0,
});

const TABLE_COLUMNS: readonly TableColumn[] = [
  {
    key: 'ids',
    label: 'IDs',
    render: ({ listing }) => (
      <>
        <Typography variant="body2">{ listing.source }</Typography>
        <Typography variant="body2" color="text.secondary">{ listing.id }</Typography>
      </>
    ),
  },
  {
    key: 'address',
    label: 'Address',
    render: ({ listing }) => <Typography className="property-address">{ listing.address }</Typography>,
  },
  {
    key: 'location',
    label: 'Location',
    render: ({ listing }) => `${listing.city}, ${listing.state} ${listing.zip}`,
  },
  {
    key: 'price',
    label: 'Price',
    render: ({ listing }) => listing.price === null ? 'N/A' : currencyFormatter.format(listing.price),
  },
  {
    key: 'details',
    label: 'Details',
    render: ({ listing }) => (
      <>
        { listing.bedrooms ?? '—' } bd · { listing.bathrooms ?? '—' } ba ·
        { listing.sqft?.toLocaleString() ?? '—' } sqft
      </>
    ),
  },
  {
    key: 'status',
    label: 'Status',
    render: ({ listing }) => (
      <Box className={ `status status-${listing.status}` }>{ listing.status }</Box>
    ),
  },
  {
    key: 'relevance',
    label: 'Relevance',
    align: 'right',
    render: ({ relevanceScore }) => `${relevanceScore.toFixed(1)}%`,
  },
];

const ListingTable = ({ data, onPageChange }: ListingTableProps) => {
  const [sortState, setSortState] = useState<{
    readonly field: ListingSortField
    readonly direction: SortDirection
  } | null>(null);

  const handleSort = (field: ListingSortField) => {
    setSortState((current) => (current?.field === field
      ? { field, direction: current.direction === 'asc' ? 'desc' : 'asc' }
      : { field, direction: INITIAL_SORT_DIRECTION[field] }));
  };

  const results = sortState
    ? sortListingResults(data.results, sortState.field, sortState.direction)
    : data.results;

  return (
    <Paper>
    <TableContainer>
      <Table>
        <TableHead>
          <TableRow>
            { TABLE_COLUMNS.map(({ key, label, align }) => (
              <TableCell
                key={ key }
                align={ align }
                sortDirection={ sortState?.field === key ? sortState.direction : false }
              >
                <TableSortLabel
                  active={ sortState?.field === key }
                  direction={ sortState?.field === key ? sortState.direction : INITIAL_SORT_DIRECTION[key] }
                  onClick={ () => handleSort(key) }
                >
                  { label }
                </TableSortLabel>
              </TableCell>
            )) }
          </TableRow>
        </TableHead>
        <TableBody>
          { results.map((result) => (
            <TableRow key={ `${result.listing.source}-${result.listing.id}` } hover>
              { TABLE_COLUMNS.map(({ key, align, render }) => (
                <TableCell key={ key } align={ align }>{ render(result) }</TableCell>
              )) }
            </TableRow>
          )) }
        </TableBody>
      </Table>
    </TableContainer>
    { data.totalPages > 1 && (
      <TablePagination
        component="div"
        count={ data.totalResults }
        page={ data.page - 1 }
        onPageChange={ (_, nextPage) => onPageChange(nextPage + 1) }
        rowsPerPage={ data.pageSize }
        rowsPerPageOptions={ [data.pageSize] }
      />
    ) }
  </Paper>
  );
};

export default ListingTable;
