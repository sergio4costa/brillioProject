const nonNegativeValue = (value: string): string => {
  if (value === '') return value;

  const numberValue = Number(value);
  return Number.isNaN(numberValue) ? '' : String(Math.max(0, numberValue));
};

export default nonNegativeValue;
