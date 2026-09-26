import {
  BrowserRouter,
  Route,
  Routes,
} from 'react-router-dom';
import NotFound from './views/notFound';
import ListingSearch from './views/listingSearch';

const App = () => (
  <BrowserRouter>
    <Routes>
      <Route path="/" element={ <ListingSearch /> } />
      <Route path="*" element={ <NotFound /> } />
    </Routes>
  </BrowserRouter>
);

export default App;
