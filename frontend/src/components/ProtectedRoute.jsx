import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Spinner from './Spinner';
import AccessDeniedPage from '../pages/AccessDeniedPage';

// Guards a page:
//   not logged in      -> redirect to /login
//   wrong role         -> "Access denied" page
//   correct role       -> show the page
// (This only improves the user experience. The REAL protection is on the
// backend, which refuses the API calls anyway.)
export default function ProtectedRoute({ role, children }) {
  const { user, loading } = useAuth();

  if (loading) return <Spinner label="Checking your session…" />;
  if (!user) return <Navigate to="/login" replace />;
  if (user.role !== role) return <AccessDeniedPage />;
  return children;
}
