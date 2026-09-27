import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import ErrorBoundary from '../components/shared/ErrorBoundary';

const BrokenComponent = () => {
  throw new Error('render failure');
};

describe('ErrorBoundary', () => {
  it('renders children when no error occurs', () => {
    render(
      <ErrorBoundary>
        <span>Working content</span>
      </ErrorBoundary>,
    );

    expect(screen.getByText('Working content')).toBeInTheDocument();
  });

  it('renders a fallback when a child throws', () => {
    const consoleError = vi.spyOn(globalThis.console, 'error').mockImplementation(() => undefined);

    render(
      <ErrorBoundary>
        <BrokenComponent />
      </ErrorBoundary>,
    );

    expect(screen.getByText('Something went wrong')).toBeInTheDocument();
    expect(screen.getByText('The application could not render this page.')).toBeInTheDocument();
    consoleError.mockRestore();
  });
});
