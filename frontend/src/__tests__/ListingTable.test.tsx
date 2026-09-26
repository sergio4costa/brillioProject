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

  it('does not render pagination for one page', () => {
    render(<ListingTable data={ { ...DATA, totalPages: 1 } } onPageChange={ vi.fn() } />);

    expect(screen.queryByTitle('Go to next page')).not.toBeInTheDocument();
  });
});
