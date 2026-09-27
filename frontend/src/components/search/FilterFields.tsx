import {
  Autocomplete,
  Box,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  TextField,
} from '@mui/material';
import type { ListingFilterOptions, ListingSearchFilters } from '../../types/listing';
import BudgetFilter from './BudgetFilter';
import PriceRangeFilter from './PriceRangeFilter';

interface FilterFieldsProps {
  readonly filters: ListingSearchFilters
  readonly filterOptions?: ListingFilterOptions
  readonly isFilterOptionsLoading: boolean
  readonly onChange: (field: keyof ListingSearchFilters, value: string | number) => void
}

const FilterFields = ({ filters, filterOptions, isFilterOptionsLoading, onChange }: FilterFieldsProps) => {
  const filterControlsDisabled = isFilterOptionsLoading || !filterOptions;
  const handleBudgetChange = (value: string) => {
    onChange('targetBudget', value);
    if (value === '' || !Number.isFinite(Number(value))) return;

    const targetBudget = Number(value);
    if (filters.minPrice !== '' && Number(filters.minPrice) > targetBudget) {
      onChange('minPrice', '');
    }
    if (filters.maxPrice !== '' && Number(filters.maxPrice) < targetBudget) {
      onChange('maxPrice', '');
    }
  };

  return (
    <Box className="filter-grid">
      <BudgetFilter
        value={ filters.targetBudget }
        minimumPrice={ filterOptions?.minPrice ?? null }
        maximumPrice={ filterOptions?.maxPrice ?? null }
        disabled={ filterControlsDisabled }
        onChange={ handleBudgetChange }
      />
      <PriceRangeFilter
        minimumPrice={ filterOptions?.minPrice ?? null }
        maximumPrice={ filterOptions?.maxPrice ?? null }
        minimumValue={ filters.minPrice }
        maximumValue={ filters.maxPrice }
        targetBudget={ filters.targetBudget }
        disabled={ filterControlsDisabled }
        onChange={ onChange }
      />

      <Autocomplete
        options={ filterOptions?.cities ?? [] }
        value={ filterOptions?.cities.find((city) => city === filters.city) ?? null }
        onChange={ (_, city) => onChange('city', city ?? '') }
        clearOnEscape
        disabled={ filterControlsDisabled || !filterOptions?.cities.length }
        renderInput={ (params) => <TextField { ...params } label="City" /> }
      />

      <FormControl disabled={ filterControlsDisabled || !filterOptions?.bedrooms.length }>
        <InputLabel id="bedrooms-filter-label">Minimum bedrooms</InputLabel>
        <Select
          labelId="bedrooms-filter-label"
          label="Minimum bedrooms"
          value={ filters.minBedrooms }
          onChange={ (event) => onChange('minBedrooms', event.target.value) }
        >
          <MenuItem value="">Any</MenuItem>
          { filterOptions?.bedrooms.map((bedrooms) => (
            <MenuItem key={ bedrooms } value={ String(bedrooms) }>{ bedrooms }+</MenuItem>
          )) }
        </Select>
      </FormControl>

      <TextField
        label="Keyword"
        value={ filters.keyword }
        onChange={ (event) => onChange('keyword', event.target.value) }
      />

      <FormControl>
        <InputLabel id="page-size-label">Results per page</InputLabel>
        <Select
          labelId="page-size-label"
          label="Results per page"
          value={ filters.pageSize }
          onChange={ (event) => onChange('pageSize', Number(event.target.value)) }
        >
          { [10, 25, 50].map((size) => <MenuItem key={ size } value={ size }>{ size }</MenuItem>) }
        </Select>
      </FormControl>
    </Box>
  );
};

export default FilterFields;
