package com.esd.academicerp.service;

import com.esd.academicerp.dto.CourseResponse;
import com.esd.academicerp.dto.StudentResponse;
import com.esd.academicerp.dto.TaAllocationResponse;
import com.esd.academicerp.dto.TaRegistrationRequest;
import com.esd.academicerp.entity.Course;
import com.esd.academicerp.entity.CourseTa;
import com.esd.academicerp.entity.Employee;
import com.esd.academicerp.entity.Student;
import com.esd.academicerp.exception.CourseNotFoundException;
import com.esd.academicerp.exception.CourseNotTaughtByFacultyException;
import com.esd.academicerp.exception.DuplicateTaRegistrationException;
import com.esd.academicerp.exception.FacultyNotFoundException;
import com.esd.academicerp.exception.StudentNotFoundException;
import com.esd.academicerp.repository.CourseRepository;
import com.esd.academicerp.repository.CourseTaRepository;
import com.esd.academicerp.repository.EmployeeRepository;
import com.esd.academicerp.repository.FacultyCourseRepository;
import com.esd.academicerp.repository.StudentRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * All business rules for Use Case 2.4 "Course TA Registration" live here
 * (not in the controller, not in the frontend).
 *
 * Rules enforced when registering a TA:
 *   1. The logged-in account must belong to a faculty member (Employee).
 *   2. The course must exist.
 *   3. The faculty member must teach that course (Faculty_Courses).
 *   4. The student must exist.
 *   5. The same student cannot be TA for the same course twice.
 * Nothing else is restricted, because the specification does not define
 * any other rule (for example, there is NO limit on the number of TAs).
 */
@Service
public class TaRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(TaRegistrationService.class);

    /** Student search returns at most this many rows (keeps responses small). */
    private static final int MAX_STUDENT_RESULTS = 50;

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final CourseTaRepository courseTaRepository;

    // Constructor injection: Spring passes in the repositories it has created.
    public TaRegistrationService(EmployeeRepository employeeRepository,
                                 CourseRepository courseRepository,
                                 StudentRepository studentRepository,
                                 FacultyCourseRepository facultyCourseRepository,
                                 CourseTaRepository courseTaRepository) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.courseTaRepository = courseTaRepository;
    }

    // ------------------------------------------------------------------
    // Reads (readOnly = true: no writes allowed, slightly faster)
    // ------------------------------------------------------------------

    /** Courses for the dropdown: only the courses THIS faculty member teaches. */
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesTaughtBy(String facultyEmail) {
        Employee faculty = findFaculty(facultyEmail);
        return facultyCourseRepository.findCoursesTaughtBy(faculty.getId())
                .stream()
                .map(CourseResponse::from)
                .toList();
    }

    /** Students for the selection list; optional text filter (roll number, name or email). */
    @Transactional(readOnly = true)
    public List<StudentResponse> searchStudents(String query) {
        String text = (query == null) ? "" : query.trim().toLowerCase();
        return studentRepository.search(text, PageRequest.of(0, MAX_STUDENT_RESULTS))
                .stream()
                .map(StudentResponse::from)
                .toList();
    }

    /** TA allocations for the courses this faculty member teaches. */
    @Transactional(readOnly = true)
    public List<TaAllocationResponse> getAllocationsForFaculty(String facultyEmail) {
        Employee faculty = findFaculty(facultyEmail);
        return courseTaRepository.findAllForFaculty(faculty.getId())
                .stream()
                .map(TaAllocationResponse::from)
                .toList();
    }

    /** Every TA allocation (admin overview, read-only). */
    @Transactional(readOnly = true)
    public List<TaAllocationResponse> getAllAllocations() {
        return courseTaRepository.findAllWithDetails()
                .stream()
                .map(TaAllocationResponse::from)
                .toList();
    }

    // ------------------------------------------------------------------
    // Write: register a student as TA and allocate to a course
    // ------------------------------------------------------------------

    /**
     * @Transactional: the checks and the INSERT happen in one database
     * transaction. If any exception is thrown, nothing is saved.
     */
    @Transactional
    public TaAllocationResponse registerTa(String facultyEmail, TaRegistrationRequest request) {
        // Rule 1: who is asking? Taken from the Google login, never from the request body.
        Employee faculty = findFaculty(facultyEmail);

        // Rule 2: does the course exist?
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new CourseNotFoundException(request.courseId()));

        // Rule 3: does this faculty member teach it? (the server-side ownership check)
        // Done BEFORE looking at the student, so we do not reveal anything
        // to someone who is not allowed to act on this course.
        if (!facultyCourseRepository.existsByFaculty_IdAndCourse_Id(faculty.getId(), course.getId())) {
            log.warn("Faculty {} tried to register a TA for course {} which they do not teach",
                    faculty.getEmail(), course.getCourseCode());
            throw new CourseNotTaughtByFacultyException(course.getCourseCode());
        }

        // Rule 4: does the student exist?
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new StudentNotFoundException(request.studentId()));

        // Rule 5: duplicate check (friendly message).
        if (courseTaRepository.existsByCourse_IdAndStudent_Id(course.getId(), student.getId())) {
            throw new DuplicateTaRegistrationException();
        }

        // Save. saveAndFlush sends the INSERT immediately so that the database's
        // UNIQUE (course_id, student_id) constraint is checked right here. This
        // covers the rare case where two requests pass the check above at the
        // same instant: the second one fails here and we report it as a duplicate.
        try {
            CourseTa saved = courseTaRepository.saveAndFlush(new CourseTa(course, student));
            log.info("Faculty {} registered student {} as TA for course {}",
                    faculty.getEmail(), student.getRollNumber(), course.getCourseCode());
            return TaAllocationResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTaRegistrationException();
        }
    }

    // ------------------------------------------------------------------

    private Employee findFaculty(String email) {
        return employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new FacultyNotFoundException(email));
    }
}
