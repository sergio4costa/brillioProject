import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import type { ReactNode } from 'react';
import { describe, expect, it, vi } from 'vitest';
import ListingSearch from '../views/listingSearch';

const { searchListingsMock } = vi.hoisted(() => ({ searchListingsMock: vi.fn() }));
vi.mock('../services/listingService', () => ({ searchListings: searchListingsMock }));

const createWrapper = () => {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return ({ children }: { children: ReactNode }) => (
    <QueryClientProvider client={ queryClient }>{ children }</QueryClientProvider>
  );
};

const RESULT = {
  results: [],
  page: 1,
  pageSize: 10,
  totalResults: 0,
  totalPages: 0,
};

describe('ListingSearch', () => {
  it('shows the initial search prompt', () => {
    render(<ListingSearch />, { wrapper: createWrapper() });

    expect(screen.getByText('Enter a target budget to start searching.')).toBeInTheDocument();
  });

  it('shows empty results after a successful search', async () => {
    searchListingsMock.mockResolvedValue(RESULT);
    render(<ListingSearch />, { wrapper: createWrapper() });
    const budget = screen.getByLabelText('Target budget *');

    fireEvent.change(budget, { target: { value: '500000' } });
    fireEvent.click(screen.getByRole('button', { name: 'Search listings' }));

    await waitFor(() => expect(searchListingsMock).toHaveBeenCalled());
    expect(await screen.findByText('No listings match these criteria.')).toBeInTheDocument();
  });

  it('shows the results table when listings are returned', async () => {
    searchListingsMock.mockResolvedValue({
      ...RESULT,
      totalResults: 1,
      results: [{
        listing: {
          id: 'A1', source: 'MLS_A', address: '123 Main St', city: 'Springfield', state: 'VA', zip: '22150',
          price: 450000, bedrooms: 2, bathrooms: 1.5, sqft: 980,
          listedDate: null, status: 'active', description: 'Condo.',
        },
        relevanceScore: 90,
      }],
    });
    render(<ListingSearch />, { wrapper: createWrapper() });

    fireEvent.change(screen.getByLabelText('Target budget *'), { target: { value: '500000' } });
    fireEvent.click(screen.getByRole('button', { name: 'Search listings' }));

    expect(await screen.findByText('123 Main St')).toBeInTheDocument();
  });

  it('shows the API error after a failed search', async () => {
    searchListingsMock.mockRejectedValue(new Error('Search unavailable.'));
    render(<ListingSearch />, { wrapper: createWrapper() });
    fireEvent.change(screen.getByLabelText('Target budget *'), { target: { value: '500000' } });
    fireEvent.click(screen.getByRole('button', { name: 'Search listings' }));

    expect(await screen.findByText('Search unavailable.')).toBeInTheDocument();
  });
});
