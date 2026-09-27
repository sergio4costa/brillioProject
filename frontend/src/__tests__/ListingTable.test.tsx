import { fireEvent, render, screen, within } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import ListingTable from '../components/search/ListingTable';
import type { ListingSearchPage } from '../types/listing';

const DATA: ListingSearchPage = {
  results: [
    {
      listing: {
        id: 'A1', source: 'MLS_A', address: '123 Main St', city: 'Springfield', state: 'VA', zip: '22150',
        price: 450000, bedrooms: 2, bathrooms: 1.5, sqft: 980,
        listedDate: '2026-08-29', status: 'active', description: 'Bright condo.',
      },
      relevanceScore: 92.34,
    },
    {
      listing: {
        id: 'B2', source: 'MLS_B', address: '456 Oak Ave', city: 'Fairfax', state: 'VA', zip: '22030',
        price: null, bedrooms: null, bathrooms: null, sqft: null,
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

describe('ListingTable', () => {
  it('renders listing values and changes page', () => {
    const onPageChange = vi.fn();
    render(<ListingTable data={ DATA } onPageChange={ onPageChange } />);

    expect(screen.getByRole('columnheader', { name: 'IDs' })).toBeInTheDocument();
    expect(screen.getByText('MLS_A')).toBeInTheDocument();
    expect(screen.getByText('123 Main St')).toBeInTheDocument();
    expect(screen.getByText('$450,000')).toBeInTheDocument();
    expect(screen.getByText('N/A')).toBeInTheDocument();
    expect(screen.getByRole('cell', { name: /2\s+bd.*1\.5\s+ba.*980\s+sqft/ })).toBeInTheDocument();
    expect(screen.getByRole('cell', { name: /—\s+bd.*—\s+ba.*—\s+sqft/ })).toBeInTheDocument();
    expect(screen.getByText('92.3%')).toBeInTheDocument();
    expect(screen.getByText('0.0%')).toBeInTheDocument();

    fireEvent.click(screen.getByTitle('Go to next page'));
    expect(onPageChange).toHaveBeenCalledWith(2);
  });

  it('sorts each column and keeps missing numeric values last', () => {
    const highPriceResult = {
      ...DATA.results[0],
      listing: {
        ...DATA.results[0].listing,
        id: 'C3',
        source: 'MLS_C',
        address: '789 Pine St',
        city: 'Richmond',
        price: 800000,
        bedrooms: 4,
        bathrooms: 3,
        sqft: 2000,
        status: 'pending',
      },
      relevanceScore: 50,
    };
    const data = {
      ...DATA,
      pageSize: 3,
      totalResults: 3,
      totalPages: 1,
      results: [DATA.results[0], highPriceResult, DATA.results[1]],
    };
    render(<ListingTable data={ data } onPageChange={ vi.fn() } />);

    const expectedIdsByColumn = [
      { column: 'IDs', ids: ['A1', 'B2', 'C3'] },
      { column: 'Address', ids: ['A1', 'B2', 'C3'] },
      { column: 'Location', ids: ['B2', 'C3', 'A1'] },
      { column: 'Price', ids: ['C3', 'A1', 'B2'] },
      { column: 'Details', ids: ['C3', 'A1', 'B2'] },
      { column: 'Status', ids: ['A1', 'C3', 'B2'] },
      { column: 'Relevance', ids: ['A1', 'C3', 'B2'] },
    ];

    expectedIdsByColumn.forEach(({ column, ids }) => {
      fireEvent.click(screen.getByRole('button', { name: column }));
      const displayedIds = screen.getAllByRole('row').slice(1).map((row) => (
        within(within(row).getAllByRole('cell')[0]).getByText(/^(A1|B2|C3)$/).textContent
      ));
      expect(displayedIds).toEqual(ids);
    });

    fireEvent.click(screen.getByRole('button', { name: 'Price' }));
    fireEvent.click(screen.getByRole('button', { name: 'Price' }));
    const ascendingPriceIds = screen.getAllByRole('row').slice(1).map((row) => (
      within(within(row).getAllByRole('cell')[0]).getByText(/^(A1|B2|C3)$/).textContent
    ));
    expect(ascendingPriceIds).toEqual(['A1', 'C3', 'B2']);
  });

  it('does not render pagination for one page', () => {
    render(<ListingTable data={ { ...DATA, totalPages: 1 } } onPageChange={ vi.fn() } />);

    expect(screen.queryByTitle('Go to next page')).not.toBeInTheDocument();
  });
});
