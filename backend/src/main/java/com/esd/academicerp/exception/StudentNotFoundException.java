package com.esd.academicerp.exception;

public class StudentNotFoundException extends ResourceNotFoundException {

    public StudentNotFoundException(Long studentId) {
        super("Student not found (id " + studentId + ").");
    }
}
