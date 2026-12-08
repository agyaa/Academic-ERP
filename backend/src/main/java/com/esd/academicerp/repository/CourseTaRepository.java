package com.esd.academicerp.repository;

import com.esd.academicerp.entity.CourseTa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseTaRepository extends JpaRepository<CourseTa, Long> {

    /** Duplicate check: is this student already a TA for this course? */
    boolean existsByCourse_IdAndStudent_Id(Long courseId, Long studentId);

    /** All TA allocations for the courses taught by one faculty member. */
    @Query("""
            select t from CourseTa t
            join fetch t.course c
            join fetch t.student s
            where c.id in (select fc.course.id from FacultyCourse fc
                           where fc.faculty.id = :facultyId)
            order by c.courseCode, s.rollNumber
            """)
    List<CourseTa> findAllForFaculty(@Param("facultyId") Long facultyId);

    /** Every TA allocation (used by the admin overview). */
    @Query("""
            select t from CourseTa t
            join fetch t.course c
            join fetch t.student s
            order by c.courseCode, s.rollNumber
            """)
    List<CourseTa> findAllWithDetails();
}
