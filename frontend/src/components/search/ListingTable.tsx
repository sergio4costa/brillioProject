import type { ReactNode } from 'react';
import {
  Box,
  LinearProgress,
  IconButton,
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
import PlaceOutlinedIcon from '@mui/icons-material/PlaceOutlined';
import Tooltip from '@mui/material/Tooltip';
import GOOGLE_MAPS_SEARCH_URL from '../../constants/googleMaps';
import INITIAL_SORT_DIRECTION from '../../constants/listingSort';
import LISTING_DATE_FORMATTER from '../../constants/listingDateFormatter';
import type {
  ListingSearchPage,
  ListingSearchResult,
  ListingSortField,
  SortDirection,
} from '../../types/listing';

interface ListingTableProps {
  readonly data: ListingSearchPage
  readonly sortBy: ListingSortField
  readonly sortDirection: SortDirection
  readonly onPageChange: (page: number) => void
  readonly onSortChange: (field: ListingSortField, direction: SortDirection) => void
}

type TableColumn = {
  readonly key: ListingSortField | 'map'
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
    key: 'map',
    label: 'Map',
    render: ({ listing }) => {
      if (listing.latitude === null || listing.longitude === null) return '—';

      const coordinates = encodeURIComponent(`${listing.latitude},${listing.longitude}`);
      return (
        <Tooltip title="Open in Google Maps">
          <IconButton
          className="map-action"
          component="a"
          href={ `${GOOGLE_MAPS_SEARCH_URL}?api=1&query=${coordinates}` }
          target="_blank"
          rel="noopener noreferrer"
          aria-label={ `Open ${listing.address} in Google Maps` }
          size="small"
        >
            <PlaceOutlinedIcon fontSize="small" />
          </IconButton>
        </Tooltip>
      );
    },
  },
  {
    key: 'price',
    label: 'Price',
    render: ({ listing }) => listing.price === null ? 'N/A' : currencyFormatter.format(listing.price),
  },
  {
    key: 'listedDate',
    label: 'Listed date',
    render: ({ listing }) => listing.listedDate === null
      ? '—'
      : LISTING_DATE_FORMATTER.format(new Date(`${listing.listedDate}T00:00:00Z`)),
  },
  {
    key: 'bedrooms',
    label: 'Bedrooms',
    render: ({ listing }) => listing.bedrooms ?? '—',
  },
  {
    key: 'bathrooms',
    label: 'Bathrooms',
    render: ({ listing }) => listing.bathrooms ?? '—',
  },
  {
    key: 'sqft',
    label: 'Sq Ft',
    render: ({ listing }) => listing.sqft?.toLocaleString() ?? '—',
  },
  {
    key: 'description',
    label: 'Description',
    render: ({ listing }) => listing.description || '—',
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
    render: ({ relevanceScore }) => (
      <Box className="relevance-indicator">
        <LinearProgress
          className="relevance-meter"
          variant="determinate"
          value={ relevanceScore }
          aria-label={ `Relevance ${relevanceScore.toFixed(1)} percent` }
        />
        <Typography variant="body2">{ relevanceScore.toFixed(1) }%</Typography>
      </Box>
    ),
  },
];

const ListingTable = ({ data, sortBy, sortDirection, onPageChange, onSortChange }: ListingTableProps) => {
  const handleSort = (field: ListingSortField) => {
    let direction = INITIAL_SORT_DIRECTION[field];
    if (sortBy === field) {
      direction = sortDirection === 'asc' ? 'desc' : 'asc';
    }
    onSortChange(field, direction);
  };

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
                  sortDirection={ key !== 'map' && sortBy === key ? sortDirection : false }
                >
                  { key === 'map' ? label : (
                    <TableSortLabel
                      active={ sortBy === key }
                      direction={ sortBy === key ? sortDirection : INITIAL_SORT_DIRECTION[key] }
                      onClick={ () => handleSort(key) }
                    >
                      { label }
                    </TableSortLabel>
                  ) }
                </TableCell>
              )) }
            </TableRow>
          </TableHead>
          <TableBody>
            { data.results.map((result) => (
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
