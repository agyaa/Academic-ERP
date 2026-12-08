package com.esd.academicerp.exception;

public class CourseNotFoundException extends ResourceNotFoundException {

    public CourseNotFoundException(Long courseId) {
        super("Course not found (id " + courseId + ").");
    }
}
