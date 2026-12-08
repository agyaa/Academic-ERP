import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const ROLE_LABELS = { ADMIN: 'Administrator', USER: 'Faculty' };

// Top bar: app name, who is logged in, and the Logout button.
export default function Header() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await signOut();
    navigate('/login?info=signed_out', { replace: true });
  }

  return (
    <header className="app-header">
      <div className="app-header-inner">
        <div className="brand">
          <span className="brand-mark">ERP</span>
          <span className="brand-name">Academic ERP</span>
        </div>
        {user && (
          <div className="user-box">
            <div className="user-text">
              <span className="user-name">{user.name || user.email}</span>
              <span className="user-meta">
                {user.email} · {ROLE_LABELS[user.role] || user.role}
              </span>
            </div>
            <button type="button" className="btn btn-ghost" onClick={handleLogout}>
              Log out
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
