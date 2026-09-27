import { Box, InputAdornment, Slider, TextField, Typography } from '@mui/material';
import FILTER_SLIDER_DIVISIONS from '../../constants/filterControls';
import currencyFormatter from '../../constants/currencyFormatter';
import nonNegativeValue from '../../utils/nonNegativeValue';
import priceRangeFilterValues from '../../utils/priceRangeFilterValues';

interface PriceRangeFilterProps {
  readonly minimumPrice: number | null
  readonly maximumPrice: number | null
  readonly minimumValue: string
  readonly maximumValue: string
  readonly disabled: boolean
  readonly onChange: (field: 'minPrice' | 'maxPrice', value: string) => void
}

const normalizePriceBound = (value: string, boundary: number, isMinimum: boolean): string => {
  const nextValue = nonNegativeValue(value);
  if (nextValue === '') return '';
  const amount = Number(nextValue);
  if (isMinimum) return amount <= boundary ? '' : nextValue;
  return amount >= boundary ? '' : nextValue;
};

const PriceRangeFilter = ({
  minimumPrice,
  maximumPrice,
  minimumValue,
  maximumValue,
  disabled,
  onChange,
}: PriceRangeFilterProps) => {
  const hasBounds = minimumPrice !== null && maximumPrice !== null;
  const minimum = minimumPrice ?? 0;
  const maximum = maximumPrice ?? minimum;
  const selectedMinimum = minimumValue === '' ? minimum : Number(minimumValue);
  const selectedMaximum = maximumValue === '' ? maximum : Number(maximumValue);
  const sliderValue = [
    Math.min(Math.max(selectedMinimum, minimum), maximum),
    Math.min(Math.max(selectedMaximum, minimum), maximum),
  ];
  const step = maximum > minimum ? (maximum - minimum) / FILTER_SLIDER_DIVISIONS : 1;

  return (
    <Box className="filter-control filter-control-wide price-control range-control">
      <Box className="price-control-heading">
        <Typography variant="subtitle2">Price range</Typography>
        <Box className="price-range-inputs">
          <TextField
            label="Minimum price"
            type="number"
            size="small"
            value={ minimumValue === '' ? minimum : minimumValue }
            disabled={ disabled || !hasBounds }
            onChange={ (event) => onChange('minPrice', normalizePriceBound(event.target.value, minimum, true)) }
            slotProps={ {
              input: { startAdornment: <InputAdornment position="start">$</InputAdornment> },
              htmlInput: { min: minimum, max: maximum, step: 'any', inputMode: 'decimal' },
            } }
          />
          <TextField
            label="Maximum price"
            type="number"
            size="small"
            value={ maximumValue === '' ? maximum : maximumValue }
            disabled={ disabled || !hasBounds }
            onChange={ (event) => onChange('maxPrice', normalizePriceBound(event.target.value, maximum, false)) }
            slotProps={ {
              input: { startAdornment: <InputAdornment position="start">$</InputAdornment> },
              htmlInput: { min: minimum, max: maximum, step: 'any', inputMode: 'decimal' },
            } }
          />
        </Box>
      </Box>
      <Box className="price-range-layout">
        <Slider
          getAriaLabel={ (index) => index === 0 ? 'Minimum price' : 'Maximum price' }
          value={ sliderValue }
          min={ minimum }
          max={ maximum }
          step={ step }
          valueLabelDisplay="auto"
          valueLabelFormat={ currencyFormatter.format }
          disabled={ disabled || !hasBounds }
          onChange={ (_, nextValue) => {
            const [minPrice, maxPrice] = priceRangeFilterValues(nextValue, minimum, maximum);
            onChange('minPrice', minPrice);
            onChange('maxPrice', maxPrice);
          } }
        />
      </Box>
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

export default PriceRangeFilter;