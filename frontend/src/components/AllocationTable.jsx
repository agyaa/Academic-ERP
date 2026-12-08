import Spinner from './Spinner';
import EmptyState from './EmptyState';

// Table of "student X is TA for course Y" rows (used by faculty and admin).
export default function AllocationTable({ allocations, loading, emptyTitle, emptyText }) {
  if (loading) return <Spinner label="Loading TA allocations…" />;

  if (allocations.length === 0) {
    return <EmptyState title={emptyTitle}>{emptyText}</EmptyState>;
  }

  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead>
          <tr>
            <th>Course</th>
            <th>Teaching assistant</th>
            <th>Roll number</th>
            <th>Email</th>
          </tr>
        </thead>
        <tbody>
          {allocations.map((row) => (
            <tr key={row.id}>
              <td>
                <strong>{row.courseCode}</strong>
                <span className="muted"> {row.courseName}</span>
              </td>
              <td>{row.studentName}</td>
              <td>{row.rollNumber}</td>
              <td>{row.studentEmail}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
