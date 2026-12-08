package com.esd.academicerp.exception;

/** The student is already a TA for that course -> HTTP 409 Conflict. */
public class DuplicateTaRegistrationException extends RuntimeException {

    public DuplicateTaRegistrationException() {
        super("This student is already registered as a TA for this course.");
    }
}
