import { useEffect, useState } from 'react';
import CourseSelect from './CourseSelect';
import StudentPicker from './StudentPicker';
import EmptyState from './EmptyState';
import { searchStudents } from '../api/facultyApi';
import { getErrorMessage } from '../api/errors';

// The TA registration form: pick a course, pick a student, submit.
// "courses" comes from the page; "onRegister" does the actual API call and
// resolves to true when the registration succeeded.
export default function TaRegistrationForm({ courses, onRegister }) {
  const [courseId, setCourseId] = useState('');
  const [query, setQuery] = useState('');
  const [students, setStudents] = useState([]);
  const [loadingStudents, setLoadingStudents] = useState(true);
  const [studentError, setStudentError] = useState('');
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  // Load / re-load the student list whenever the search text changes.
  // Typing is "debounced": we wait 300 ms after the last keystroke so we do
  // not call the backend on every single letter.
  useEffect(() => {
    let cancelled = false;
    setLoadingStudents(true);
    const timer = setTimeout(
      async () => {
        try {
          const data = await searchStudents(query.trim());
          if (!cancelled) {
            setStudents(data);
            setStudentError('');
          }
        } catch (error) {
          if (!cancelled) setStudentError(getErrorMessage(error));
        } finally {
          if (!cancelled) setLoadingStudents(false);
        }
      },
      query ? 300 : 0
    );
    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, [query]);

  async function handleSubmit(event) {
    event.preventDefault();
    if (!courseId || !selectedStudent) return; // button is disabled anyway; real validation is on the server
    setSubmitting(true);
    const success = await onRegister({
      courseId: Number(courseId),
      studentId: selectedStudent.id,
    });
    setSubmitting(false);
    if (success) setSelectedStudent(null); // keep the course: faculty often add several TAs to one course
  }

  if (courses.length === 0) {
    return (
      <EmptyState title="You are not assigned to any course">
        TAs can only be registered for courses you teach. Please contact the administrator if this is a mistake.
      </EmptyState>
    );
  }

  const canSubmit = courseId !== '' && selectedStudent !== null && !submitting;

  return (
    <form className="ta-form" onSubmit={handleSubmit}>
      <CourseSelect courses={courses} value={courseId} onChange={setCourseId} disabled={submitting} />

      <StudentPicker
        query={query}
        onQueryChange={setQuery}
        students={students}
        loading={loadingStudents}
        error={studentError}
        selectedId={selectedStudent?.id}
        onSelect={setSelectedStudent}
      />

      <div className="form-footer">
        <p className="selection-summary">
          {selectedStudent ? (
            <>
              Selected: <strong>{selectedStudent.fullName}</strong> ({selectedStudent.rollNumber})
            </>
          ) : (
            'No student selected yet.'
          )}
        </p>
        <button type="submit" className="btn btn-primary" disabled={!canSubmit}>
          {submitting ? 'Registering…' : 'Register as TA'}
        </button>
      </div>
    </form>
  );
}
