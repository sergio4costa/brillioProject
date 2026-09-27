import type { ListingSearchResult, ListingSortField, SortDirection } from '../types/listing';

const compareText = (first: string, second: string, direction: SortDirection): number => (
  direction === 'asc' ? first.localeCompare(second) : second.localeCompare(first)
);

const compareNullableNumbers = (
  first: number | null,
  second: number | null,
  direction: SortDirection,
): number => {
  if (first === null) return second === null ? 0 : 1;
  if (second === null) return -1;
  return direction === 'asc' ? first - second : second - first;
};

const compareResults = (
  first: ListingSearchResult,
  second: ListingSearchResult,
  field: ListingSortField,
  direction: SortDirection,
): number => {
  
  switch (field) {
    case 'ids':
      return compareText(first.listing.source, second.listing.source, direction)
        || compareText(first.listing.id, second.listing.id, direction);
    case 'address':
      return compareText(first.listing.address, second.listing.address, direction);
    case 'location':
      return compareText(first.listing.city, second.listing.city, direction)
        || compareText(first.listing.state, second.listing.state, direction)
        || compareText(first.listing.zip, second.listing.zip, direction);
    case 'price':
      return compareNullableNumbers(first.listing.price, second.listing.price, direction);
    case 'details':
      return compareNullableNumbers(first.listing.bedrooms, second.listing.bedrooms, direction)
        || compareNullableNumbers(first.listing.bathrooms, second.listing.bathrooms, direction)
        || compareNullableNumbers(first.listing.sqft, second.listing.sqft, direction);
    case 'status':
      return compareText(first.listing.status, second.listing.status, direction);
    case 'relevance':
      return direction === 'asc'
        ? first.relevanceScore - second.relevanceScore
        : second.relevanceScore - first.relevanceScore;
    default:
      return 0;
  }
};

const sortListingResults = (
  results: readonly ListingSearchResult[],
  field: ListingSortField,
  direction: SortDirection,
): ListingSearchResult[] => [...results].sort((first, second) => (
  compareResults(first, second, field, direction)
));

export default sortListingResults;