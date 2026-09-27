import { Box, InputAdornment, TextField } from '@mui/material';
import { normalizePriceBound } from '../../utils/priceRangeFilterValues';

interface PriceRangeInputsProps {
  readonly minimum: number
  readonly maximum: number
  readonly targetBudget: number
  readonly minimumValue: string
  readonly maximumValue: string
  readonly disabled: boolean
  readonly onChange: (field: 'minPrice' | 'maxPrice', value: string) => void
}

const PriceRangeInputs = ({
  minimum,
  maximum,
  targetBudget,
  minimumValue,
  maximumValue,
  disabled,
  onChange,
}: PriceRangeInputsProps) => (
  <Box className="price-range-inputs">
    <TextField
      label="Minimum price"
      type="number"
      size="small"
      value={ minimumValue === '' ? minimum : String(Math.min(Number(minimumValue), targetBudget)) }
      disabled={ disabled }
      onChange={ (event) => onChange('minPrice', normalizePriceBound(
        event.target.value, minimum, maximum, targetBudget, true,
      )) }
      slotProps={ {
        input: { startAdornment: <InputAdornment position="start">$</InputAdornment> },
        htmlInput: { min: minimum, max: targetBudget, step: 'any', inputMode: 'decimal' },
      } }
    />
    <TextField
      label="Maximum price"
      type="number"
      size="small"
      value={ maximumValue === '' ? maximum : String(Math.max(Number(maximumValue), targetBudget)) }
      disabled={ disabled }
      onChange={ (event) => onChange('maxPrice', normalizePriceBound(
        event.target.value, minimum, maximum, targetBudget, false,
      )) }
      slotProps={ {
        input: { startAdornment: <InputAdornment position="start">$</InputAdornment> },
        htmlInput: { min: targetBudget, max: maximum, step: 'any', inputMode: 'decimal' },
      } }
    />
  </Box>
);

export default PriceRangeInputs;