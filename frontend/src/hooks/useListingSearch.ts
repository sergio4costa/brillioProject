import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { getListingFilterOptions, searchListings } from '../services/listingService';
import type { ListingSearchFilters, ListingSortField, SortDirection } from '../types/listing';

const EMPTY_FILTERS: ListingSearchFilters = {
  minPrice: '', maxPrice: '', minBedrooms: '', city: '', keyword: '', targetBudget: '', pageSize: 10,
};

const useListingSearch = () => {
  const [draftFilters, setDraftFilters] = useState(EMPTY_FILTERS);
  const [filters, setFilters] = useState(EMPTY_FILTERS);
  const [page, setPage] = useState(1);
  const [sortBy, setSortBy] = useState<ListingSortField>('relevance');
  const [sortDirection, setSortDirection] = useState<SortDirection>('desc');

  const filterOptionsQuery = useQuery({
    queryKey: ['listing-filter-options'],
    queryFn: getListingFilterOptions,
  });
  
  const searchQuery = useQuery({
    queryKey: ['listings', filters, page, sortBy, sortDirection],
    queryFn: () => searchListings(filters, page, sortBy, sortDirection),
    enabled: Number(filters.targetBudget) > 0,
  });

  const updateFilter = (field: keyof ListingSearchFilters, value: string | number) => {
    setDraftFilters((current) => ({ ...current, [field]: value }));
  };
  const updateSort = (field: ListingSortField, direction: SortDirection) => {
    setPage(1);
    setSortBy(field);
    setSortDirection(direction);
  };
  const submitSearch = () => { setPage(1); setFilters({ ...draftFilters }); };
  const clearSearch = () => { setDraftFilters(EMPTY_FILTERS); setFilters(EMPTY_FILTERS); setPage(1); };

  return {
    draftFilters,
    filters,
    searchQuery,
    filterOptions: filterOptionsQuery.data,
    isFilterOptionsLoading: filterOptionsQuery.isLoading,
    filterOptionsError: filterOptionsQuery.isError,
    sortBy,
    sortDirection,
    updateSort,
    updateFilter,
    submitSearch,
    clearSearch,
    setPage,
  };
};

export default useListingSearch;