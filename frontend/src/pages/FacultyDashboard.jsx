import { useCallback, useEffect, useState } from 'react';
import Header from '../components/Header';
import Notice from '../components/Notice';
import Spinner from '../components/Spinner';
import TaRegistrationForm from '../components/TaRegistrationForm';
import AllocationTable from '../components/AllocationTable';
import { fetchMyCourses, fetchMyAllocations, registerTa } from '../api/facultyApi';
import { getErrorMessage } from '../api/errors';
import { useAuth } from '../context/AuthContext';

// Faculty home page: register a TA + see the TAs of my courses.
// This component only coordinates; the API calls are in api/facultyApi.js.
export default function FacultyDashboard() {
  const { user } = useAuth();
  const [courses, setCourses] = useState([]);
  const [loadingCourses, setLoadingCourses] = useState(true);
  const [allocations, setAllocations] = useState([]);
  const [loadingAllocations, setLoadingAllocations] = useState(true);
  const [notice, setNotice] = useState(null); // { type: 'success' | 'error', text }

  const closeNotice = useCallback(() => setNotice(null), []);

  const loadAllocations = useCallback(async () => {
    try {
      setAllocations(await fetchMyAllocations());
    } catch (error) {
      setNotice({ type: 'error', text: getErrorMessage(error) });
    } finally {
      setLoadingAllocations(false);
    }
  }, []);

  // Runs once when the page opens.
  useEffect(() => {
    fetchMyCourses()
      .then(setCourses)
      .catch((error) => setNotice({ type: 'error', text: getErrorMessage(error) }))
      .finally(() => setLoadingCourses(false));
    loadAllocations();
  }, [loadAllocations]);

  // Called by the form. Returns true on success so the form can reset itself.
  async function handleRegister(payload) {
    try {
      const created = await registerTa(payload);
      setNotice({
        type: 'success',
        text: `${created.studentName} (${created.rollNumber}) is now a TA for ${created.courseCode} – ${created.courseName}.`,
      });
      await loadAllocations(); // refresh the table
      return true;
    } catch (error) {
      setNotice({ type: 'error', text: getErrorMessage(error) });
      return false;
    }
  }

  return (
    <>
      <Header />
      <main className="page">
        <div className="page-title">
          <h1>Faculty dashboard</h1>
          <p>Welcome, {user?.name || user?.email}. Register students as Teaching Assistants for your courses.</p>
        </div>

        <Notice notice={notice} onClose={closeNotice} />

        <section className="card">
          <h2>Register a TA</h2>
          {loadingCourses ? (
            <Spinner label="Loading your courses…" />
          ) : (
            <TaRegistrationForm courses={courses} onRegister={handleRegister} />
          )}
        </section>

        <section className="card">
          <h2>TAs for my courses</h2>
          <AllocationTable
            allocations={allocations}
            loading={loadingAllocations}
            emptyTitle="No TAs registered yet"
            emptyText="Students you register as TAs will appear here."
          />
        </section>
      </main>
    </>
  );
}
