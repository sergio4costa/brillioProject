import type {
  ListingSearchFilters,
  ListingSearchPage,
  ListingFilterOptions,
  ListingSortField,
  SortDirection,
} from '../types/listing';
import { listingFilterOptionsSchema, listingSearchPageSchema } from '../schemas/listingSchemas';

const API_PATH = '/api/listings';

const getListingFilterOptions = async (): Promise<ListingFilterOptions> => {
  const response = await fetch(`${API_PATH}/filter-options`);
  if (!response.ok) {
    throw new Error('Unable to load listing filter options.');
  }
  return listingFilterOptionsSchema.parse(await response.json());
};

const searchListings = async (
  filters: ListingSearchFilters,
  page: number,
  sortBy: ListingSortField,
  sortDirection: SortDirection,
): Promise<ListingSearchPage> => {
  const params = new URLSearchParams({
    targetBudget: filters.targetBudget,
    page: String(page),
    pageSize: String(filters.pageSize),
    sortBy: sortBy.toUpperCase(),
    sortDirection: sortDirection.toUpperCase(),
  });
  const optionalFilters: Readonly<Record<string, string>> = {
    minPrice: filters.minPrice,
    maxPrice: filters.maxPrice,
    minBedrooms: filters.minBedrooms,
    city: filters.city,
    keyword: filters.keyword,
  };
  Object.entries(optionalFilters).forEach(([key, value]) => { if (value.trim()) params.set(key, value.trim()); });

  const response = await fetch(`${API_PATH}?${params.toString()}`);
  if (!response.ok) {
    const problem = (await response.json().catch(() => null)) as { detail?: string } | null;
    throw new Error(problem?.detail ?? 'Unable to load listings.');
  }
  return listingSearchPageSchema.parse(await response.json());
};

export { getListingFilterOptions, searchListings };