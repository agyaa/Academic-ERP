import { Link } from 'react-router-dom';
import Header from '../components/Header';

// Shown when a logged-in user opens a page their role is not allowed to see.
export default function AccessDeniedPage() {
  return (
    <>
      <Header />
      <main className="page page-narrow">
        <div className="card center">
          <h1>Access denied</h1>
          <p>Your account does not have permission to open this page.</p>
          <Link className="btn btn-primary" to="/dashboard">
            Go to my dashboard
          </Link>
        </div>
      </main>
    </>
  );
}
