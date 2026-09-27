import type { FormEvent } from 'react';
import {
  Box,
  Button,
  CircularProgress,
  Alert,
  Paper,
  Typography,
} from '@mui/material';
import FilterFields from './FilterFields';
import type { ListingFilterOptions, ListingSearchFilters } from '../../types/listing';

interface FilterPanelProps {
  readonly filters: ListingSearchFilters
  readonly onChange: (field: keyof ListingSearchFilters, value: string | number) => void
  readonly onSubmit: () => void
  readonly onClear: () => void
  readonly isLoading: boolean
  readonly filterOptions?: ListingFilterOptions
  readonly isFilterOptionsLoading: boolean
  readonly hasFilterOptionsError: boolean
}

const FilterPanel = ({
  filters,
  onChange,
  onSubmit,
  onClear,
  isLoading,
  filterOptions,
  isFilterOptionsLoading,
  hasFilterOptionsError,
}: FilterPanelProps) => {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    <Paper className="filter-panel" component="form" onSubmit={ handleSubmit }>
      <Typography variant="h2">Search criteria</Typography>
      { hasFilterOptionsError && <Alert severity="error">Unable to load available filters.</Alert> }
      <FilterFields
        filters={ filters }
        filterOptions={ filterOptions }
        isFilterOptionsLoading={ isFilterOptionsLoading }
        onChange={ onChange }
      />
      <Box className="filter-actions">
        <Button type="button" color="inherit" onClick={ onClear }>Clear</Button>
        <Button
          type="submit"
          variant="contained"
          disabled={ !filters.targetBudget || isLoading }
          startIcon={ isLoading 
            ? <CircularProgress size={ 18 } color="inherit" /> 
            : undefined 
          }
        >
          { isLoading ? 'Searching...' : 'Search listings' }
        </Button>
      </Box>
    </Paper>
  );
};

export default FilterPanel;