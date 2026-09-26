import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from '../App';

const renderApp = () => {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={ queryClient }>
      <App />
    </QueryClientProvider>,
  );
};

describe('App routing', () => {
  it('renders listing search at the root route', () => {
    window.history.pushState({}, '', '/');
    renderApp();

    expect(screen.getByText('Listing Search Service')).toBeInTheDocument();
  });

  it('renders the not found page for an unknown route and returns home', () => {
    window.history.pushState({}, '', '/unknown');
    renderApp();

    expect(screen.getByText('Page not found')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('link', { name: 'Back to listing search' }));
    expect(screen.getByText('Listing Search Service')).toBeInTheDocument();
  });
});
