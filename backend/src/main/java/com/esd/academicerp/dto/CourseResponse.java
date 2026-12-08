package com.esd.academicerp.dto;

import com.esd.academicerp.entity.Course;

/** A course as sent to the frontend (the JPA entity itself is never sent). */
public record CourseResponse(
        Long id,
        String courseCode,
        String name,
        Integer credits,
        Integer year,
        String term) {

    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getName(),
                course.getCredits(),
                course.getAcademicYear(),
                course.getTerm());
    }
}
