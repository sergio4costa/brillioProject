import sliderRangeValues from './sliderRangeValues';
import nonNegativeValue from './nonNegativeValue';

const normalizePriceBound = (
  value: string,
  minimum: number,
  maximum: number,
  targetBudget: number,
  isMinimum: boolean,
): string => {
  const nextValue = nonNegativeValue(value);
  if (nextValue === '') return '';
  const amount = Number(nextValue);
  if (isMinimum) {
    if (amount <= minimum) return '';
    return String(Math.min(amount, targetBudget));
  }
  if (amount >= maximum) return '';
  return String(Math.max(amount, targetBudget));
};

const priceRangeFilterValues = (
  values: number | number[],
  minimum: number,
  maximum: number,
  targetBudget: number,
): readonly [string, string] => {
  const [selectedMinimum, selectedMaximum] = sliderRangeValues(values);
  const budgetBoundedMinimum = Math.min(selectedMinimum, targetBudget);
  const budgetBoundedMaximum = Math.max(selectedMaximum, targetBudget);
  return [
    budgetBoundedMinimum <= minimum ? '' : String(budgetBoundedMinimum),
    budgetBoundedMaximum >= maximum ? '' : String(budgetBoundedMaximum),
  ];
};

export default priceRangeFilterValues;
export { normalizePriceBound };