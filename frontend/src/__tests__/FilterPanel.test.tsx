import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import FilterPanel from '../components/search/FilterPanel';
import type { ListingSearchFilters } from '../types/listing';
import nonNegativeValue from '../utils/nonNegativeValue';

const FILTERS: ListingSearchFilters = {
  minPrice: '',
  maxPrice: '',
  minBedrooms: '',
  city: '',
  keyword: '',
  targetBudget: '',
  pageSize: 10,
};

describe('FilterPanel', () => {
  it('returns an empty value for invalid numeric input', () => {
    expect(nonNegativeValue('invalid')).toBe('');
  });

  it('updates every filter and submits the form', () => {
    const onChange = vi.fn();
    const onSubmit = vi.fn();
    const onClear = vi.fn();
    render(
      <FilterPanel
        filters={ { ...FILTERS, targetBudget: '500000' } }
        onChange={ onChange }
        onSubmit={ onSubmit }
        onClear={ onClear }
        isLoading={ false }
      />,
    );

    fireEvent.change(screen.getByLabelText('Target budget *'), { target: { value: '-5' } });
    fireEvent.change(screen.getByLabelText('Minimum price'), { target: { value: '400000' } });
    fireEvent.change(screen.getByLabelText('Maximum price'), { target: { value: '600000' } });
    fireEvent.change(screen.getByLabelText('Minimum bedrooms'), { target: { value: '3' } });
    fireEvent.change(screen.getByLabelText('City'), { target: { value: 'Springfield' } });
    fireEvent.change(screen.getByLabelText('Keyword'), { target: { value: 'yard' } });
    fireEvent.mouseDown(screen.getByRole('combobox'));
    fireEvent.click(screen.getByRole('option', { name: '25' }));
    fireEvent.click(screen.getByRole('button', { name: 'Search listings' }));

    expect(onChange).toHaveBeenNthCalledWith(1, 'targetBudget', '0');
    expect(onChange).toHaveBeenNthCalledWith(2, 'minPrice', '400000');
    expect(onChange).toHaveBeenNthCalledWith(3, 'maxPrice', '600000');
    expect(onChange).toHaveBeenNthCalledWith(4, 'minBedrooms', '3');
    expect(onChange).toHaveBeenNthCalledWith(5, 'city', 'Springfield');
    expect(onChange).toHaveBeenNthCalledWith(6, 'keyword', 'yard');
    expect(onChange).toHaveBeenNthCalledWith(7, 'pageSize', 25);
    expect(onSubmit).toHaveBeenCalledOnce();
  });

  it('keeps empty values and clears the form', () => {
    const onChange = vi.fn();
    const onClear = vi.fn();
    render(
      <FilterPanel
        filters={ { ...FILTERS, targetBudget: '500000' } }
        onChange={ onChange }
        onSubmit={ vi.fn() }
        onClear={ onClear }
        isLoading={ false }
      />,
    );

    fireEvent.change(screen.getByLabelText('Target budget *'), { target: { value: '' } });
    fireEvent.click(screen.getByRole('button', { name: 'Clear' }));

    expect(onChange).toHaveBeenCalledWith('targetBudget', '');
    expect(onClear).toHaveBeenCalledOnce();
  });

  it('shows a spinner and disables search while loading', () => {
    render(
      <FilterPanel
        filters={ { ...FILTERS, targetBudget: '500000' } }
        onChange={ vi.fn() }
        onSubmit={ vi.fn() }
        onClear={ vi.fn() }
        isLoading={ true }
      />,
    );

    expect(screen.getByRole('button', { name: 'Searching...' })).toBeDisabled();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });
});
