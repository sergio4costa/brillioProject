import { fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useState } from 'react';
import { describe, expect, it, vi } from 'vitest';
import FilterPanel from '../components/search/FilterPanel';
import type { ListingFilterOptions, ListingSearchFilters } from '../types/listing';
import nonNegativeValue from '../utils/nonNegativeValue';
import priceRangeFilterValues, { normalizePriceBound } from '../utils/priceRangeFilterValues';
import sliderRangeValues from '../utils/sliderRangeValues';

const FILTERS: ListingSearchFilters = {
  minPrice: '',
  maxPrice: '',
  minBedrooms: '',
  city: '',
  keyword: '',
  targetBudget: '',
  pageSize: 10,
};

const FILTER_OPTIONS: ListingFilterOptions = {
  cities: ['Springfield', 'Fairfax'],
  bedrooms: [2, 3],
  minPrice: 300000,
  maxPrice: 800000,
};

describe('Filter value helpers', () => {
  it('normalizes invalid numbers and scalar/range sliders', () => {
    expect(nonNegativeValue('invalid')).toBe('');
    expect(sliderRangeValues(500000)).toEqual([500000, 500000]);
    expect(sliderRangeValues([400000, 700000])).toEqual([400000, 700000]);
  });

  it('omits full-range bounds and serializes selected prices', () => {
    expect(priceRangeFilterValues([300000, 800000], 300000, 800000, 500000)).toEqual(['', '']);
    expect(priceRangeFilterValues([400000, 700000], 300000, 800000, 500000)).toEqual(['400000', '700000']);
    expect(priceRangeFilterValues([600000, 650000], 300000, 800000, 700000))
      .toEqual(['600000', '700000']);
    expect(priceRangeFilterValues([750000, 780000], 300000, 800000, 700000))
      .toEqual(['700000', '780000']);
  });

  it('normalizes manual bounds around the target budget', () => {
    expect(normalizePriceBound('', 300000, 800000, 500000, true)).toBe('');
    expect(normalizePriceBound('300000', 300000, 800000, 500000, true)).toBe('');
    expect(normalizePriceBound('600000', 300000, 800000, 500000, true)).toBe('500000');
    expect(normalizePriceBound('450000', 300000, 800000, 500000, true)).toBe('450000');
    expect(normalizePriceBound('800000', 300000, 800000, 500000, false)).toBe('');
    expect(normalizePriceBound('400000', 300000, 800000, 500000, false)).toBe('500000');
    expect(normalizePriceBound('600000', 300000, 800000, 500000, false)).toBe('600000');
  });
});

describe('FilterPanel search', () => {
  it('updates filters from controls and submits', async () => {
    const onChange = vi.fn();
    const onSubmit = vi.fn();
    const user = userEvent.setup();
    render(<FilterPanel
      filters={ { ...FILTERS, targetBudget: '500000' } }
      onChange={ onChange }
      onSubmit={ onSubmit }
      onClear={ vi.fn() }
      isLoading={ false }
      filterOptions={ FILTER_OPTIONS }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    fireEvent.change(screen.getByLabelText('Exact amount'), { target: { value: '-5' } });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Minimum price' }), {
      target: { value: '400000' },
    });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Maximum price' }), {
      target: { value: '700000' },
    });
    fireEvent.change(screen.getByRole('slider', { name: 'Target budget slider' }), {
      target: { value: '520000' },
    });
    fireEvent.change(screen.getByRole('slider', { name: 'Minimum price' }), {
      target: { value: '450000' },
    });
    fireEvent.change(screen.getByLabelText('Keyword'), { target: { value: 'yard' } });
    fireEvent.mouseDown(screen.getByRole('combobox', { name: 'Minimum bedrooms' }));
    fireEvent.click(screen.getByRole('option', { name: '3+' }));
    const cityInput = screen.getByRole('combobox', { name: 'City' });
    await user.type(cityInput, 'Spr');
    expect(screen.getByRole('option', { name: 'Springfield' })).toBeInTheDocument();
    expect(screen.queryByRole('option', { name: 'Fairfax' })).not.toBeInTheDocument();
    fireEvent.click(screen.getByRole('option', { name: 'Springfield' }));
    fireEvent.mouseDown(screen.getByRole('combobox', { name: 'Results per page' }));
    fireEvent.click(screen.getByRole('option', { name: '25' }));
    fireEvent.click(screen.getByRole('button', { name: 'Search listings' }));

    expect(onChange).toHaveBeenNthCalledWith(1, 'targetBudget', '0');
    expect(onChange).toHaveBeenCalledWith('minPrice', '400000');
    expect(onChange).toHaveBeenCalledWith('maxPrice', '700000');
    expect(onChange).toHaveBeenCalledWith('targetBudget', '520000');
    expect(onChange).toHaveBeenCalledWith('minPrice', '450000');
    expect(onChange).toHaveBeenCalledWith('minBedrooms', '3');
    expect(onChange).toHaveBeenCalledWith('city', 'Springfield');
    expect(onChange).toHaveBeenCalledWith('keyword', 'yard');
    expect(onChange).toHaveBeenCalledWith('pageSize', 25);
    expect(onSubmit).toHaveBeenCalledOnce();
  });
});

describe('FilterPanel city clearing', () => {
  it('sends an empty city when the selection is cleared with Escape', async () => {
    const user = userEvent.setup();
    const onCityChange = vi.fn();
    const StatefulPanel = () => {
      const [filters, setFilters] = useState<ListingSearchFilters>(FILTERS);
      return <FilterPanel
        filters={ filters }
        onChange={ (field, value) => {
          if (field === 'city' && typeof value === 'string') {
            onCityChange(field, value);
            setFilters((current) => ({ ...current, city: value }));
          }
        } }
        onSubmit={ vi.fn() }
        onClear={ vi.fn() }
        isLoading={ false }
        filterOptions={ FILTER_OPTIONS }
        isFilterOptionsLoading={ false }
        hasFilterOptionsError={ false }
      />;
    };
    render(<StatefulPanel />);
    const cityInput = screen.getByRole('combobox', { name: 'City' });

    await user.type(cityInput, 'Spr');
    await user.click(screen.getByRole('option', { name: 'Springfield' }));
    await user.keyboard('{Escape}');

    expect(onCityChange).toHaveBeenLastCalledWith('city', '');
    expect(cityInput).toHaveValue('');
  });
});

describe('FilterPanel reset', () => {
  it('keeps empty values and clears the form', () => {
    const onChange = vi.fn();
    const onClear = vi.fn();
    render(<FilterPanel
      filters={ { ...FILTERS, targetBudget: '500000' } }
      onChange={ onChange }
      onSubmit={ vi.fn() }
      onClear={ onClear }
      isLoading={ false }
      filterOptions={ FILTER_OPTIONS }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    fireEvent.change(screen.getByLabelText('Exact amount'), { target: { value: '' } });
    fireEvent.click(screen.getByRole('button', { name: 'Clear' }));

    expect(onChange).toHaveBeenCalledWith('targetBudget', '');
    expect(onClear).toHaveBeenCalledOnce();
  });
});

describe('FilterPanel loading', () => {
  it('shows a spinner and disables search while loading', () => {
    render(<FilterPanel
      filters={ { ...FILTERS, targetBudget: '500000' } }
      onChange={ vi.fn() }
      onSubmit={ vi.fn() }
      onClear={ vi.fn() }
      isLoading={ true }
      filterOptions={ FILTER_OPTIONS }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    expect(screen.getByRole('button', { name: 'Searching...' })).toBeDisabled();
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });
});

describe('FilterPanel price bounds', () => {
  it('disables price controls when bounds are absent and shows the options error', () => {
    render(<FilterPanel
      filters={ FILTERS }
      onChange={ vi.fn() }
      onSubmit={ vi.fn() }
      onClear={ vi.fn() }
      isLoading={ false }
      filterOptions={ { cities: [], bedrooms: [], minPrice: null, maxPrice: null } }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ true }
    />);

    expect(screen.getByRole('alert')).toHaveTextContent('Unable to load available filters.');
    expect(screen.getByLabelText('Exact amount')).toBeDisabled();
    expect(screen.getByRole('spinbutton', { name: 'Minimum price' })).toBeDisabled();
    expect(screen.getByRole('spinbutton', { name: 'Maximum price' })).toBeDisabled();
    expect(screen.getByRole('slider', { name: 'Target budget slider' })).toBeDisabled();
    expect(screen.getByRole('slider', { name: 'Minimum price' })).toBeDisabled();
  });

  it('supports data with a single available price', () => {
    render(<FilterPanel
      filters={ FILTERS }
      onChange={ vi.fn() }
      onSubmit={ vi.fn() }
      onClear={ vi.fn() }
      isLoading={ false }
      filterOptions={ { ...FILTER_OPTIONS, minPrice: 500000, maxPrice: 500000 } }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    expect(screen.getByRole('slider', { name: 'Target budget slider' }))
      .toHaveAttribute('aria-valuemin', '500000');
    expect(screen.getByRole('slider', { name: 'Target budget slider' }))
      .toHaveAttribute('aria-valuemax', '500000');
  });
});

describe('FilterPanel manual price limits', () => {
  it('clears limits at the data edges and normalizes interior values', () => {
    const onChange = vi.fn();
    render(<FilterPanel
      filters={ { ...FILTERS, targetBudget: '500000', minPrice: '400000', maxPrice: '700000' } }
      onChange={ onChange }
      onSubmit={ vi.fn() }
      onClear={ vi.fn() }
      isLoading={ false }
      filterOptions={ FILTER_OPTIONS }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    fireEvent.change(screen.getByRole('spinbutton', { name: 'Minimum price' }), {
      target: { value: '300000' },
    });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Minimum price' }), {
      target: { value: '410000' },
    });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Minimum price' }), {
      target: { value: '' },
    });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Maximum price' }), {
      target: { value: '800000' },
    });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Maximum price' }), {
      target: { value: '750000' },
    });
    fireEvent.change(screen.getByRole('spinbutton', { name: 'Maximum price' }), {
      target: { value: '' },
    });

    expect(onChange).toHaveBeenCalledWith('minPrice', '');
    expect(onChange).toHaveBeenCalledWith('minPrice', '410000');
    expect(onChange).toHaveBeenCalledWith('maxPrice', '');
    expect(onChange).toHaveBeenCalledWith('maxPrice', '750000');
  });

  it('clears the maximum bound if a new budget would exceed it', () => {
    const onChange = vi.fn();
    render(<FilterPanel
      filters={ { ...FILTERS, targetBudget: '500000', minPrice: '450000', maxPrice: '550000' } }
      onChange={ onChange }
      onSubmit={ vi.fn() }
      onClear={ vi.fn() }
      isLoading={ false }
      filterOptions={ FILTER_OPTIONS }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    fireEvent.change(screen.getByRole('spinbutton', { name: 'Exact amount' }), {
      target: { value: '600000' },
    });

    expect(onChange).toHaveBeenCalledWith('targetBudget', '600000');
    expect(onChange).toHaveBeenCalledWith('maxPrice', '');
    expect(onChange).not.toHaveBeenCalledWith('minPrice', '');
  });

  it('clears the minimum bound if a new budget falls below it', () => {
    const onChange = vi.fn();
    render(<FilterPanel
      filters={ { ...FILTERS, targetBudget: '500000', minPrice: '450000', maxPrice: '550000' } }
      onChange={ onChange }
      onSubmit={ vi.fn() }
      onClear={ vi.fn() }
      isLoading={ false }
      filterOptions={ FILTER_OPTIONS }
      isFilterOptionsLoading={ false }
      hasFilterOptionsError={ false }
    />);

    fireEvent.change(screen.getByRole('spinbutton', { name: 'Exact amount' }), {
      target: { value: '400000' },
    });

    expect(onChange).toHaveBeenCalledWith('targetBudget', '400000');
    expect(onChange).toHaveBeenCalledWith('minPrice', '');
    expect(onChange).not.toHaveBeenCalledWith('maxPrice', '');
  });
});
