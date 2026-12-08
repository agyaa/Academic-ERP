import api from './client';

// Courses taught by the logged-in faculty member (for the dropdown).
export async function fetchMyCourses() {
  const response = await api.get('/faculty/courses');
  return response.data;
}

// Students, optionally filtered by text (roll number / name / email).
export async function searchStudents(query) {
  const response = await api.get('/faculty/students', { params: { q: query || undefined } });
  return response.data;
}

// TA allocations for the faculty member's courses.
export async function fetchMyAllocations() {
  const response = await api.get('/faculty/ta-registrations');
  return response.data;
}

// Register a student as TA for a course. payload = { studentId, courseId }
export async function registerTa(payload) {
  const response = await api.post('/faculty/ta-registrations', payload);
  return response.data;
}
