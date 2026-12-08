import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <main className="page page-narrow">
      <div className="card center">
        <h1>Page not found</h1>
        <p>The page you are looking for does not exist.</p>
        <Link className="btn btn-primary" to="/dashboard">
          Back to the dashboard
        </Link>
      </div>
    </main>
  );
}
