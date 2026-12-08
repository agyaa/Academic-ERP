// Dropdown of the courses the logged-in faculty member teaches.
export default function CourseSelect({ courses, value, onChange, disabled }) {
  return (
    <div className="field">
      <label htmlFor="course-select">Course</label>
      <select
        id="course-select"
        value={value}
        onChange={(event) => onChange(event.target.value)}
        disabled={disabled}
        required
      >
        <option value="">Select a course…</option>
        {courses.map((course) => (
          <option key={course.id} value={course.id}>
            {course.courseCode} – {course.name} ({course.term} {course.year})
          </option>
        ))}
      </select>
    </div>
  );
}
