import { Navigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { BACKEND_URL } from '../api/client';
import Spinner from '../components/Spinner';

// Messages for the ?error=... / ?info=... values the backend or the app puts in the URL.
const MESSAGES = {
  not_registered: {
    type: 'error',
    text: 'This Google account has not been registered in the Academic ERP. Please sign in with a registered account or contact the administrator.',
  },
  email_unverified: {
    type: 'error',
    text: 'Your Google account email is not verified, so it cannot be used to sign in.',
  },
  access_denied: { type: 'error', text: 'Google sign-in was cancelled.' },
  session_expired: { type: 'error', text: 'Your session has expired. Please sign in again.' },
  login_failed: { type: 'error', text: 'Sign-in failed. Please try again.' },
  signed_out: { type: 'success', text: 'You have been signed out.' },
};

export default function LoginPage() {
  const { user, loading } = useAuth();
  const [params] = useSearchParams();

  if (loading) return <Spinner label="Checking your session…" />;
  if (user) return <Navigate to="/dashboard" replace />; // already logged in

  const code = params.get('error') || params.get('info');
  const message = code ? MESSAGES[code] || MESSAGES.login_failed : null;

  return (
    <main className="login-page">
      <section className="login-card">
        <div className="brand brand-large">
          <span className="brand-mark">ERP</span>
          <span className="brand-name">Academic ERP</span>
        </div>
        <h1>Course TA Registration</h1>
        <p className="login-lead">
          Faculty can register students as Teaching Assistants for the courses they teach.
        </p>

        {message && (
          <div className={`notice notice-${message.type}`} role={message.type === 'error' ? 'alert' : 'status'}>
            <span>{message.text}</span>
          </div>
        )}

        {/* A normal link (not an API call): the browser leaves the app and goes to Google. */}
        <a className="google-btn" href={`${BACKEND_URL}/oauth2/authorization/google`}>
          <svg viewBox="0 0 48 48" width="20" height="20" aria-hidden="true">
            <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z" />
            <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z" />
            <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z" />
            <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z" />
          </svg>
          Sign in with Google
        </a>
        <p className="login-footnote">Only accounts registered by the administrator can sign in.</p>
      </section>
    </main>
  );
}
