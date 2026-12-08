package com.esd.academicerp.repository;

import com.esd.academicerp.entity.Student;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Search students by roll number, first name, last name or email.
     * The search text must already be lower-case (the service does that).
     * Passing an empty string matches every student.
     * "join fetch" loads the domain in the same SQL query (avoids one extra
     * query per student). Pageable limits how many rows come back.
     */
    @Query("""
            select s from Student s
            join fetch s.domain
            where lower(s.rollNumber) like concat('%', :q, '%')
               or lower(s.firstName)  like concat('%', :q, '%')
               or lower(s.lastName)   like concat('%', :q, '%')
               or lower(s.email)      like concat('%', :q, '%')
            order by s.rollNumber
            """)
    List<Student> search(@Param("q") String q, Pageable pageable);
}
