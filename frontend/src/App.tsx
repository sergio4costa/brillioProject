import { lazy, Suspense } from 'react';
import {
  BrowserRouter,
  Route,
  Routes,
} from 'react-router-dom';
import { Box, CircularProgress } from '@mui/material';
import ErrorBoundary from './components/shared/ErrorBoundary';

const ListingSearch = lazy(() => import('./views/listingSearch'));
const NotFound = lazy(() => import('./views/notFound'));

const LoadingFallback = () => (
  <Box className="loading-fallback">
    <CircularProgress aria-label="Loading page" />
  </Box>
);

const App = () => (
  <ErrorBoundary>
    <Suspense fallback={ <LoadingFallback /> }>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={ <ListingSearch /> } />
          <Route path="*" element={ <NotFound /> } />
        </Routes>
      </BrowserRouter>
    </Suspense>
  </ErrorBoundary>
);

export default App;
