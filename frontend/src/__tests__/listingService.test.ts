import { describe, expect, it, vi } from 'vitest';
import { getListingFilterOptions, searchListings } from '../services/listingService';
import type { ListingSearchFilters } from '../types/listing';

const FILTERS: ListingSearchFilters = {
  minPrice: '400000',
  maxPrice: '600000',
  minBedrooms: '3',
  city: 'Springfield',
  keyword: 'yard',
  targetBudget: '500000',
  pageSize: 10,
};

const RESULT = {
  results: [],
  page: 1,
  pageSize: 10,
  totalResults: 0,
  totalPages: 0,
};

describe('searchListings', () => {
  it('serializes required and optional filters and returns the validated page', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify(RESULT), { status: 200 }));
    vi.stubGlobal('fetch', fetchMock);

    await expect(searchListings(FILTERS, 2, 'relevance', 'desc')).resolves.toEqual(RESULT);

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/listings?targetBudget=500000&page=2&pageSize=10&sortBy=RELEVANCE&sortDirection=DESC&'
        + 'minPrice=400000&maxPrice=600000&'
        + 'minBedrooms=3&city=Springfield&keyword=yard',
    );
  });

  it('omits empty optional filters', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify(RESULT), { status: 200 }));
    vi.stubGlobal('fetch', fetchMock);
    const filters = { ...FILTERS, minPrice: '', maxPrice: '', minBedrooms: '', city: '', keyword: '' };

    await expect(searchListings(filters, 1, 'relevance', 'desc')).resolves.toEqual(RESULT);
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/listings?targetBudget=500000&page=1&pageSize=10&sortBy=RELEVANCE&sortDirection=DESC',
    );
  });

  it('uses the API problem detail for an HTTP error', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue(new Response(JSON.stringify({ detail: 'Invalid budget.' }), { status: 400 })),
    );

    await expect(searchListings(FILTERS, 1, 'relevance', 'desc')).rejects.toThrow('Invalid budget.');
  });

  it('uses the fallback message when an HTTP error has no JSON detail', async () => {
    const response = { ok: false, json: vi.fn().mockRejectedValue(new Error('Invalid JSON')) };
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(response));

    await expect(searchListings(FILTERS, 1, 'relevance', 'desc')).rejects.toThrow(
      'Unable to load listings.',
    );
  });
});

describe('getListingFilterOptions', () => {
  it('loads and validates current database filter options', async () => {
    const options = {
      cities: ['Fairfax', 'Vienna'],
      bedrooms: [2, 3, 4],
      minPrice: 320000,
      maxPrice: 780000,
    };
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify(options), { status: 200 }));
    vi.stubGlobal('fetch', fetchMock);

    await expect(getListingFilterOptions()).resolves.toEqual(options);
    expect(fetchMock).toHaveBeenCalledWith('/api/listings/filter-options');
  });

  it('fails when database filter options cannot be loaded', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(null, { status: 500 })));

    await expect(getListingFilterOptions()).rejects.toThrow('Unable to load listing filter options.');
  });
});
