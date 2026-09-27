import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import ListingTable from '../components/search/ListingTable';
import type { ListingSearchPage } from '../types/listing';

const DATA: ListingSearchPage = {
  results: [
    {
      listing: {
        id: 'A1', source: 'MLS_A', address: '123 Main St', city: 'Springfield', state: 'VA', zip: '22150',
        price: 450000, bedrooms: 2, bathrooms: 1.5, sqft: 980,
        latitude: 38.9, longitude: -77.2,
        listedDate: '2026-08-29', status: 'active', description: 'Bright condo.',
      },
      relevanceScore: 92.34,
    },
    {
      listing: {
        id: 'B2', source: 'MLS_B', address: '456 Oak Ave', city: 'Fairfax', state: 'VA', zip: '22030',
        price: null, bedrooms: null, bathrooms: null, sqft: null,
        latitude: null, longitude: null,
        listedDate: null, status: 'sold', description: 'House.',
      },
      relevanceScore: 0,
    },
  ],
  page: 1,
  pageSize: 1,
  totalResults: 2,
  totalPages: 2,
};

describe('ListingTable rendering', () => {
  it('renders listing values, maps, scores, and pagination', () => {
    const onPageChange = vi.fn();
    render(<ListingTable
      data={ DATA }
      sortBy="relevance"
      sortDirection="desc"
      onPageChange={ onPageChange }
      onSortChange={ vi.fn() }
    />);

    expect(screen.getByRole('columnheader', { name: 'IDs' })).toBeInTheDocument();
    expect(screen.getByText('MLS_A')).toBeInTheDocument();
    expect(screen.getByText('123 Main St')).toBeInTheDocument();
    expect(screen.getByText('$450,000')).toBeInTheDocument();
    expect(screen.getByText('N/A')).toBeInTheDocument();
    expect(screen.getByRole('cell', { name: '2' })).toBeInTheDocument();
    expect(screen.getByRole('cell', { name: '1.5' })).toBeInTheDocument();
    expect(screen.getByRole('cell', { name: '980' })).toBeInTheDocument();
    expect(screen.getByRole('cell', { name: 'Aug 29, 2026' })).toBeInTheDocument();
    expect(screen.getByRole('columnheader', { name: 'Listed date' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Open 123 Main St in Google Maps' }))
      .toHaveAttribute('href', 'https://www.google.com/maps/search/?api=1&query=38.9%2C-77.2');
    expect(screen.queryByRole('link', { name: 'Open 456 Oak Ave in Google Maps' })).not.toBeInTheDocument();
    expect(screen.getByText('Bright condo.')).toBeInTheDocument();
    expect(screen.getByText('House.')).toBeInTheDocument();
    expect(screen.getByText('92.3%')).toBeInTheDocument();
    expect(screen.getByText('0.0%')).toBeInTheDocument();
    expect(screen.getByRole('progressbar', { name: 'Relevance 92.3 percent' }))
      .toHaveAttribute('aria-valuenow', '92.34');

    fireEvent.click(screen.getByTitle('Go to next page'));
    expect(onPageChange).toHaveBeenCalledWith(2);
  });

  it('omits pagination when there is only one page', () => {
    render(<ListingTable
      data={ { ...DATA, totalPages: 1 } }
      sortBy="relevance"
      sortDirection="desc"
      onPageChange={ vi.fn() }
      onSortChange={ vi.fn() }
    />);

    expect(screen.queryByTitle('Go to next page')).not.toBeInTheDocument();
  });
});

describe('ListingTable sorting', () => {
  it('requests server sorting for every sortable column', () => {
    const onSortChange = vi.fn();
    render(<ListingTable
      data={ DATA }
      sortBy="relevance"
      sortDirection="desc"
      onPageChange={ vi.fn() }
      onSortChange={ onSortChange }
    />);

    const expectedSorts = [
      ['IDs', 'ids', 'asc'], ['Address', 'address', 'asc'], ['Location', 'location', 'asc'],
      ['Price', 'price', 'desc'], ['Listed date', 'listedDate', 'desc'],
      ['Bedrooms', 'bedrooms', 'desc'], ['Bathrooms', 'bathrooms', 'desc'],
      ['Sq Ft', 'sqft', 'desc'], ['Description', 'description', 'asc'],
      ['Status', 'status', 'asc'], ['Relevance', 'relevance', 'asc'],
    ] as const;
    expectedSorts.forEach(([label, field, direction]) => {
      fireEvent.click(screen.getByRole('button', { name: label }));
      expect(onSortChange).toHaveBeenLastCalledWith(field, direction);
    });
  });

  it('toggles a descending selection to ascending', () => {
    const onSortChange = vi.fn();
    render(<ListingTable
      data={ DATA }
      sortBy="price"
      sortDirection="desc"
      onPageChange={ vi.fn() }
      onSortChange={ onSortChange }
    />);
    fireEvent.click(screen.getByRole('button', { name: 'Price' }));
    expect(onSortChange).toHaveBeenCalledWith('price', 'asc');
  });

  it('toggles an ascending selection to descending', () => {
    const onSortChange = vi.fn();
    render(<ListingTable
      data={ DATA }
      sortBy="price"
      sortDirection="asc"
      onPageChange={ vi.fn() }
      onSortChange={ onSortChange }
    />);
    fireEvent.click(screen.getByRole('button', { name: 'Price' }));
    expect(onSortChange).toHaveBeenCalledWith('price', 'desc');
  });
});

describe('ListingTable optional values', () => {
  it('hides map links if either coordinate is missing', () => {
    const results = [
      { ...DATA.results[0], listing: { ...DATA.results[0].listing, latitude: null } },
      { ...DATA.results[1], listing: { ...DATA.results[1].listing, latitude: 38.9, longitude: null } },
    ];
    render(<ListingTable
      data={ { ...DATA, results, totalResults: 2, totalPages: 1 } }
      sortBy="relevance"
      sortDirection="desc"
      onPageChange={ vi.fn() }
      onSortChange={ vi.fn() }
    />);

    expect(screen.queryByRole('link', { name: 'Open 123 Main St in Google Maps' })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Open 456 Oak Ave in Google Maps' })).not.toBeInTheDocument();
  });

  it('shows a placeholder when description is empty', () => {
    const results = [{ ...DATA.results[0], listing: { ...DATA.results[0].listing, description: '' } }];
    render(<ListingTable
      data={ { ...DATA, results, totalResults: 1, totalPages: 1 } }
      sortBy="relevance"
      sortDirection="desc"
      onPageChange={ vi.fn() }
      onSortChange={ vi.fn() }
    />);

    expect(screen.getByText('—')).toBeInTheDocument();
  });
});
