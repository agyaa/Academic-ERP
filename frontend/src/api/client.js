import axios from 'axios';

// Where the Spring Boot backend lives. "localhost" must be used consistently
// (not 127.0.0.1) so the browser shares the session cookie between ports 5173 and 8080.
export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

// One configured Axios instance used by every API function.
const api = axios.create({
  baseURL: `${BACKEND_URL}/api`,
  withCredentials: true, // send the session cookie (JSESSIONID) with each request
  headers: { Accept: 'application/json' },
});

// Read one cookie value from the browser (used for the CSRF token).
function readCookie(name) {
  const prefix = `${name}=`;
  const found = document.cookie.split('; ').find((entry) => entry.startsWith(prefix));
  return found ? decodeURIComponent(found.slice(prefix.length)) : null;
}

// CSRF protection: the backend puts a token in the XSRF-TOKEN cookie.
// For every request that changes data (POST etc.) we send it back in a header.
api.interceptors.request.use((config) => {
  const method = (config.method || 'get').toLowerCase();
  if (!['get', 'head', 'options'].includes(method)) {
    const token = readCookie('XSRF-TOKEN');
    if (token) {
      config.headers['X-XSRF-TOKEN'] = token;
    }
  }
  return config;
});

// Unauthorized handling: if the session has expired (401) on any call other than
// the initial "who am I?" check, send the user back to the login screen.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url || '';
    if (status === 401 && !url.endsWith('/auth/me')) {
      window.location.assign('/login?error=session_expired');
    }
    return Promise.reject(error);
  }
);

export default api;
