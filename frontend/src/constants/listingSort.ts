import type { ListingSortField, SortDirection } from '../types/listing';

const INITIAL_SORT_DIRECTION: Readonly<Record<ListingSortField, SortDirection>> = {
  ids: 'asc',
  address: 'asc',
  location: 'asc',
  price: 'desc',
  listedDate: 'desc',
  bedrooms: 'desc',
  bathrooms: 'desc',
  sqft: 'desc',
  description: 'asc',
  status: 'asc',
  relevance: 'desc',
};

export default INITIAL_SORT_DIRECTION;