const sliderRangeValues = (values: number | number[]): readonly [number, number] => (
  Array.isArray(values) ? [values[0], values[1]] : [values, values]
);

export default sliderRangeValues;