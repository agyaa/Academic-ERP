import api from './client';

// Every TA allocation in the system (admin, read-only).
export async function fetchAllAllocations() {
  const response = await api.get('/admin/ta-registrations');
  return response.data;
}
