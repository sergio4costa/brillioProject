import {
  Box,
  FormControl,
  InputAdornment,
  InputLabel,
  MenuItem,
  Select,
  TextField,
} from '@mui/material';
import type { ListingSearchFilters } from '../../types/listing';
import nonNegativeValue from '../../utils/nonNegativeValue';

type TextFilterField = {
  readonly key: Exclude<keyof ListingSearchFilters, 'pageSize'>
  readonly label: string
  readonly type: 'text'
  readonly isMoney: false
}

type NumberFilterField = {
  readonly key: Exclude<keyof ListingSearchFilters, 'pageSize'>
  readonly label: string
  readonly type: 'number'
  readonly isMoney: boolean
  readonly step: number
  readonly inputMode: 'decimal' | 'numeric'
}

type FilterFieldConfig = TextFilterField | NumberFilterField

interface FilterFieldsProps {
  readonly filters: ListingSearchFilters
  readonly onChange: (field: keyof ListingSearchFilters, value: string | number) => void
}

const FILTER_FIELDS: readonly FilterFieldConfig[] = [
  { key: 'targetBudget', label: 'Target budget *', type: 'number', isMoney: true, step: 0.01, inputMode: 'decimal' },
  { key: 'minPrice', label: 'Minimum price', type: 'number', isMoney: true, step: 0.01, inputMode: 'decimal' },
  { key: 'maxPrice', label: 'Maximum price', type: 'number', isMoney: true, step: 0.01, inputMode: 'decimal' },
  { key: 'minBedrooms', label: 'Minimum bedrooms', type: 'number', isMoney: false, step: 1, inputMode: 'numeric' },
  { key: 'city', label: 'City', type: 'text', isMoney: false },
  { key: 'keyword', label: 'Keyword', type: 'text', isMoney: false },
];

const FilterFields = ({ filters, onChange }: FilterFieldsProps) => (
  <Box className="filter-grid">
    { FILTER_FIELDS.map((field) => {
      const value = filters[field.key];
      const slotProps = field.type === 'number'
        ? {
            input: field.isMoney
              ? { startAdornment: <InputAdornment position="start">$</InputAdornment> }
              : undefined,
            htmlInput: { min: 0, step: field.step, inputMode: field.inputMode },
          }
        : undefined;

      return (
        <TextField
          key={ field.key }
          label={ field.label }
          type={ field.type }
          value={ value }
          onChange={ (event) => onChange(
            field.key,
            field.type === 'number' ? nonNegativeValue(event.target.value) : event.target.value,
          ) }
          slotProps={ slotProps }
        />
      );
    }) }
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

export default FilterFields;
