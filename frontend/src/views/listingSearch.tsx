import {
  Alert,
  Box,
  CircularProgress,
  Container,
  Typography,
} from '@mui/material';
import FilterPanel from '../components/search/FilterPanel';
import ListingTable from '../components/search/ListingTable';
import useListingSearch from '../hooks/useListingSearch';
import '../styles/search.css';

const ListingSearch = () => {
  const {
    clearSearch,
    draftFilters,
    filters,
    filterOptions,
    filterOptionsError,
    isFilterOptionsLoading,
    searchQuery,
    setPage,
    sortBy,
    sortDirection,
    submitSearch,
    updateSort,
    updateFilter,
  } = useListingSearch();
  const pageData = searchQuery.data;

  return (
    <Box className="app-shell">
      <Container maxWidth="xl">
        <Box className="page-heading">
          <Typography variant="overline">BRILLIO</Typography>
          <Typography variant="h1">Listing Search Service</Typography>
          <Typography color="text.secondary">Search listings.</Typography>
        </Box>
        <FilterPanel
          filters={ draftFilters }
          onChange={ updateFilter }
          onSubmit={ submitSearch }
          onClear={ clearSearch }
          isLoading={ searchQuery.isFetching }
          filterOptions={ filterOptions }
          isFilterOptionsLoading={ isFilterOptionsLoading }
          hasFilterOptionsError={ filterOptionsError }
        />
        <Box className="results-header">
          <Box>
            <Typography variant="h2">Listings</Typography>
            { pageData && <Typography color="text.secondary">{ pageData.totalResults } matches found</Typography> }
          </Box>
          { searchQuery.isFetching && <CircularProgress size={ 24 } /> }
        </Box>
        { searchQuery.isError && <Alert severity="error">{ searchQuery.error.message }</Alert> }
        { !filters.targetBudget && <Alert severity="info">Enter a target budget to start searching.</Alert> }
        { pageData && pageData.results.length === 0 && (
          <Alert severity="info">No listings match these criteria.</Alert>
        ) }
        { pageData && pageData.results.length > 0 && (
          <ListingTable
            data={ pageData }
            sortBy={ sortBy }
            sortDirection={ sortDirection }
            onPageChange={ setPage }
            onSortChange={ updateSort }
          />
        ) }
      </Container>
    </Box>
  );
};

export default ListingSearch;
