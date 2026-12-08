import { useEffect } from 'react';

// Success / error banner. Success messages hide themselves after 6 seconds.
export default function Notice({ notice, onClose }) {
  useEffect(() => {
    if (notice?.type === 'success') {
      const timer = setTimeout(onClose, 6000);
      return () => clearTimeout(timer);
    }
    return undefined;
  }, [notice, onClose]);

  if (!notice) return null;

  return (
    <div className={`notice notice-${notice.type}`} role={notice.type === 'error' ? 'alert' : 'status'}>
      <span>{notice.text}</span>
      <button type="button" className="notice-close" onClick={onClose} aria-label="Dismiss message">
        ×
      </button>
    </div>
  );
}
