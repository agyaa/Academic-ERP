import Spinner from './Spinner';
import EmptyState from './EmptyState';

// Search box + scrollable list; the faculty member clicks one student to select.
export default function StudentPicker({
  query,
  onQueryChange,
  students,
  loading,
  error,
  selectedId,
  onSelect,
}) {
  return (
    <div className="field">
      <label htmlFor="student-search">Student</label>
      <input
        id="student-search"
        type="search"
        placeholder="Search by roll number, name or email…"
        value={query}
        onChange={(event) => onQueryChange(event.target.value)}
        autoComplete="off"
      />

      <div className="student-list" role="listbox" aria-label="Students">
        {loading && <Spinner label="Loading students…" />}
        {!loading && error && <p className="inline-error">{error}</p>}
        {!loading && !error && students.length === 0 && (
          <EmptyState title="No students found">Try a different roll number, name or email.</EmptyState>
        )}
        {!loading &&
          !error &&
          students.map((student) => {
            const isSelected = student.id === selectedId;
            return (
              <button
                type="button"
                key={student.id}
                role="option"
                aria-selected={isSelected}
                className={`student-item${isSelected ? ' selected' : ''}`}
                onClick={() => onSelect(student)}
              >
                <span className="student-main">
                  <strong>{student.fullName}</strong>
                  <span className="student-roll">{student.rollNumber}</span>
                </span>
                <span className="student-sub">
                  {student.domain} · {student.email}
                </span>
              </button>
            );
          })}
      </div>
      {!loading && students.length === 50 && (
        <p className="hint">Showing the first 50 matches – type to narrow the list.</p>
      )}
    </div>
  );
}
