import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { renderHook, waitFor, act } from '@testing-library/react';
import type { ReactNode } from 'react';
import { describe, expect, it, vi } from 'vitest';
import useListingSearch from '../hooks/useListingSearch';

const { searchListingsMock, filterOptionsMock } = vi.hoisted(() => ({
  searchListingsMock: vi.fn(),
  filterOptionsMock: vi.fn().mockResolvedValue({
    cities: ['Springfield'], bedrooms: [2, 3], minPrice: 300000, maxPrice: 800000,
  }),
}));
vi.mock('../services/listingService', () => ({
  getListingFilterOptions: filterOptionsMock,
  searchListings: searchListingsMock,
}));

const createWrapper = () => {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return ({ children }: { children: ReactNode }) => (
    <QueryClientProvider client={ queryClient }>{ children }</QueryClientProvider>
  );
};

describe('useListingSearch', () => {
  it('updates, submits, fetches, paginates, and clears filters', async () => {
    searchListingsMock.mockResolvedValue({ results: [], page: 1, pageSize: 10, totalResults: 0, totalPages: 0 });
    const { result } = renderHook(() => useListingSearch(), { wrapper: createWrapper() });

    expect(result.current.filters.targetBudget).toBe('');
    act(() => result.current.updateFilter('targetBudget', '500000'));
    act(() => result.current.updateFilter('city', 'Springfield'));
    act(() => result.current.submitSearch());

    await waitFor(() => expect(searchListingsMock).toHaveBeenCalledWith(
      expect.objectContaining({ targetBudget: '500000', city: 'Springfield' }),
      1,
      'relevance',
      'desc',
    ));
    expect(result.current.filters.targetBudget).toBe('500000');

    act(() => result.current.updateSort('price', 'desc'));
    await waitFor(() => expect(searchListingsMock).toHaveBeenCalledWith(
      expect.objectContaining({ targetBudget: '500000' }),
      1,
      'price',
      'desc',
    ));

    act(() => result.current.setPage(2));
    expect(result.current.searchQuery.isFetching).toBe(true);
    await waitFor(() => expect(searchListingsMock).toHaveBeenCalledWith(
      expect.objectContaining({ targetBudget: '500000' }),
      2,
      'price',
      'desc',
    ));

    act(() => result.current.clearSearch());
    expect(result.current.draftFilters.targetBudget).toBe('');
    expect(result.current.filters.targetBudget).toBe('');
  });
});
