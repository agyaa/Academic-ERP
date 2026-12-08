package com.esd.academicerp.repository;

import com.esd.academicerp.entity.Course;
import com.esd.academicerp.entity.FacultyCourse;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Long> {

    /** The ownership check: does this faculty member teach this course? */
    boolean existsByFaculty_IdAndCourse_Id(Long facultyId, Long courseId);

    /** The courses shown in the dropdown: only the courses this faculty teaches. */
    @Query("""
            select c from FacultyCourse fc
            join fc.course c
            where fc.faculty.id = :facultyId
            order by c.courseCode
            """)
    List<Course> findCoursesTaughtBy(@Param("facultyId") Long facultyId);
}
