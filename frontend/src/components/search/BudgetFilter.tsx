import {
  Box,
  InputAdornment,
  Slider,
  TextField,
  Typography,
} from '@mui/material';
import FILTER_SLIDER_DIVISIONS from '../../constants/filterControls';
import currencyFormatter from '../../constants/currencyFormatter';
import nonNegativeValue from '../../utils/nonNegativeValue';

interface BudgetFilterProps {
  readonly value: string
  readonly minimumPrice: number | null
  readonly maximumPrice: number | null
  readonly disabled: boolean
  readonly onChange: (value: string) => void
}

const BudgetFilter = ({ value, minimumPrice, maximumPrice, disabled, onChange }: BudgetFilterProps) => {
  const hasBounds = minimumPrice !== null && maximumPrice !== null;
  const minimum = minimumPrice ?? 0;
  const maximum = maximumPrice ?? minimum;
  const selectedValue = value === '' ? minimum : Number(value);
  const sliderValue = Math.min(Math.max(selectedValue, minimum), maximum);
  const step = maximum > minimum ? (maximum - minimum) / FILTER_SLIDER_DIVISIONS : 1;

  return (
    <Box className="filter-control filter-control-wide price-control budget-control">
      <Box className="price-control-heading">
        <Typography variant="subtitle2">Target budget *</Typography>
        <TextField
          className="budget-exact-input"
          label="Exact amount"
          type="number"
          size="small"
          value={ value }
          disabled={ disabled || !hasBounds }
          onChange={ (event) => onChange(nonNegativeValue(event.target.value)) }
          slotProps={ {
            input: { startAdornment: <InputAdornment position="start">$</InputAdornment> },
            htmlInput: { min: minimum, max: maximum, step: 'any', inputMode: 'decimal' },
          } }
        />
      </Box>
      <Slider
        aria-label="Target budget slider"
        value={ sliderValue }
        min={ minimum }
        max={ maximum }
        step={ step }
        valueLabelDisplay="auto"
        valueLabelFormat={ currencyFormatter.format }
        disabled={ disabled || !hasBounds }
        onChange={ (_, nextValue) => onChange(String(nextValue)) }
      />
      <Box className="price-control-limits">
        <Typography variant="caption" color="text.secondary">
          { hasBounds ? currencyFormatter.format(minimum) : '—' }
        </Typography>
        <Typography variant="caption" color="text.secondary">
          { hasBounds ? currencyFormatter.format(maximum) : '—' }
        </Typography>
      </Box>
    </Box>
  );
};

export default BudgetFilter;