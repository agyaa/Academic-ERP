import api from './client';

// GET /api/auth/me  -> { email, name, role }   (401 if not logged in)
export async function fetchCurrentUser() {
  const response = await api.get('/auth/me');
  return response.data;
}

// POST /api/auth/logout  (handled by Spring Security)
export async function logout() {
  await api.post('/auth/logout');
}
