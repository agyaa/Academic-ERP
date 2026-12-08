package com.esd.academicerp.repository;

import com.esd.academicerp.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

/** findById(...) from JpaRepository is all this use case needs. */
public interface CourseRepository extends JpaRepository<Course, Long> {
}
