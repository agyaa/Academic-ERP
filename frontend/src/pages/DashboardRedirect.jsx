import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Spinner from '../components/Spinner';

// /dashboard sends each user to the right home page for their role.
// (The backend redirects here after a successful Google login.)
export default function DashboardRedirect() {
  const { user, loading } = useAuth();

  if (loading) return <Spinner label="Signing you in…" />;
  if (!user) return <Navigate to="/login" replace />;
  return <Navigate to={user.role === 'ADMIN' ? '/admin' : '/faculty'} replace />;
}
