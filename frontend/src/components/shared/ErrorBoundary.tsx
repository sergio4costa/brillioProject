import { Component, type ReactNode } from 'react';
import { Alert, Box, Container, Typography } from '@mui/material';

interface ErrorBoundaryProps {
  readonly children: ReactNode
}

interface ErrorBoundaryState {
  readonly hasError: boolean
}

class ErrorBoundary extends Component<ErrorBoundaryProps, ErrorBoundaryState> {
  public state: ErrorBoundaryState = { hasError: false };

  public static getDerivedStateFromError = (): ErrorBoundaryState => ({ hasError: true });

  public render(): ReactNode {
    if (this.state.hasError) {
      return (
        <Box className="error-boundary">
          <Container maxWidth="sm">
            <Typography variant="h1">Something went wrong</Typography>
            <Alert severity="error">The application could not render this page.</Alert>
          </Container>
        </Box>
      );
    }

    return this.props.children;
  }
}

export default ErrorBoundary;
