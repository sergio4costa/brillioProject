import { Box, Button, Container, Typography } from '@mui/material';
import { Link } from 'react-router-dom';
import '../styles/search.css';

const NotFound = () => (
  <Box className="not-found-page">
    <Container maxWidth="sm">
      <Typography variant="overline">BRILLIO</Typography>
      <Typography variant="h1">404</Typography>
      <Typography variant="h2">Page not found</Typography>
      <Typography color="text.secondary">
        The page you are looking for does not exist.
      </Typography>
      <Button component={ Link } to="/" variant="contained">
        Back to listing search
      </Button>
    </Container>
  </Box>
);

export default NotFound;
