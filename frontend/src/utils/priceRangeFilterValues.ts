import sliderRangeValues from './sliderRangeValues';

const priceRangeFilterValues = (
  values: number | number[],
  minimum: number,
  maximum: number,
): readonly [string, string] => {
  const [selectedMinimum, selectedMaximum] = sliderRangeValues(values);
  return [
    selectedMinimum <= minimum ? '' : String(selectedMinimum),
    selectedMaximum >= maximum ? '' : String(selectedMaximum),
  ];
};

export default priceRangeFilterValues;