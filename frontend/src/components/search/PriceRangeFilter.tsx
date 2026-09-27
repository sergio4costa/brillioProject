import { Box, Slider, Typography } from '@mui/material';
import FILTER_SLIDER_DIVISIONS from '../../constants/filterControls';
import currencyFormatter from '../../constants/currencyFormatter';
import priceRangeFilterValues from '../../utils/priceRangeFilterValues';
import PriceRangeInputs from './PriceRangeInputs';

interface PriceRangeFilterProps {
  readonly minimumPrice: number | null
  readonly maximumPrice: number | null
  readonly minimumValue: string
  readonly maximumValue: string
  readonly targetBudget: string
  readonly disabled: boolean
  readonly onChange: (field: 'minPrice' | 'maxPrice', value: string) => void
}

const PriceRangeFilter = ({
  minimumPrice,
  maximumPrice,
  minimumValue,
  maximumValue,
  targetBudget,
  disabled,
  onChange,
}: PriceRangeFilterProps) => {
  const hasBounds = minimumPrice !== null && maximumPrice !== null;
  const minimum = minimumPrice ?? 0;
  const maximum = maximumPrice ?? minimum;
  const budget = Number(targetBudget);
  const hasValidBudget = targetBudget !== '' && Number.isFinite(budget) && budget > 0;
  const sliderMinimum = hasValidBudget ? Math.min(minimum, budget) : minimum;
  const sliderMaximum = hasValidBudget ? Math.max(maximum, budget) : maximum;
  const selectedMinimum = minimumValue === '' ? sliderMinimum : Number(minimumValue);
  const selectedMaximum = maximumValue === '' ? sliderMaximum : Number(maximumValue);
  const sliderValue = [
    hasValidBudget
      ? Math.min(Math.max(selectedMinimum, sliderMinimum), budget)
      : Math.min(Math.max(selectedMinimum, minimum), maximum),
    hasValidBudget
      ? Math.max(Math.min(selectedMaximum, sliderMaximum), budget)
      : Math.min(Math.max(selectedMaximum, minimum), maximum),
  ];
  const step = sliderMaximum > sliderMinimum
    ? (sliderMaximum - sliderMinimum) / FILTER_SLIDER_DIVISIONS
    : 1;

  return (
    <Box className="filter-control filter-control-wide price-control range-control">
      <Box className="price-control-heading">
        <Typography variant="subtitle2">Price range</Typography>
        <PriceRangeInputs
          minimum={ sliderMinimum }
          maximum={ sliderMaximum }
          targetBudget={ budget }
          minimumValue={ minimumValue }
          maximumValue={ maximumValue }
          disabled={ disabled || !hasBounds || !hasValidBudget }
          onChange={ onChange }
        />
      </Box>
      <Box className="price-range-layout">
        <Slider
          getAriaLabel={ (index) => index === 0 ? 'Minimum price' : 'Maximum price' }
          value={ sliderValue }
          min={ sliderMinimum }
          max={ sliderMaximum }
          step={ step }
          valueLabelDisplay="auto"
          valueLabelFormat={ currencyFormatter.format }
          disabled={ disabled || !hasBounds || !hasValidBudget }
          onChange={ (_, nextValue) => {
            const [minPrice, maxPrice] = priceRangeFilterValues(nextValue, minimum, maximum, budget);
            onChange('minPrice', minPrice);
            onChange('maxPrice', maxPrice);
          } }
        />
      </Box>
      <Box className="price-control-limits">
        <Typography variant="caption" color="text.secondary">
          { hasBounds ? currencyFormatter.format(sliderMinimum) : '—' }
        </Typography>
        <Typography variant="caption" color="text.secondary">
          { hasBounds ? currencyFormatter.format(sliderMaximum) : '—' }
        </Typography>
      </Box>
    </Box>
  );
};

export default PriceRangeFilter;