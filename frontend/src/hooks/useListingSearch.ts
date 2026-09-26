import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { searchListings } from '../services/listingService';
import type { ListingSearchFilters } from '../types/listing';

const EMPTY_FILTERS: ListingSearchFilters = {
  minPrice: '', maxPrice: '', minBedrooms: '', city: '', keyword: '', targetBudget: '', pageSize: 10,
};

const useListingSearch = () => {
  const [draftFilters, setDraftFilters] = useState(EMPTY_FILTERS);
  const [filters, setFilters] = useState(EMPTY_FILTERS);
  const [page, setPage] = useState(1);
  
  const searchQuery = useQuery({
    queryKey: ['listings', filters, page],
    queryFn: () => searchListings(filters, page),
    enabled: Number(filters.targetBudget) > 0,
  });

  const updateFilter = (field: keyof ListingSearchFilters, value: string | number) => {
    setDraftFilters((current) => ({ ...current, [field]: value }));
  };
  const submitSearch = () => { setPage(1); setFilters({ ...draftFilters }); };
  const clearSearch = () => { setDraftFilters(EMPTY_FILTERS); setFilters(EMPTY_FILTERS); setPage(1); };

  return {
    draftFilters,
    filters,
    searchQuery,
    updateFilter,
    submitSearch,
    clearSearch,
    setPage,
  };
};

export default useListingSearch;