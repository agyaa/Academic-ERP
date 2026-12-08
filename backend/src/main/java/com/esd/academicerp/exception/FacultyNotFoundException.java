package com.esd.academicerp.exception;

public class FacultyNotFoundException extends ResourceNotFoundException {

    public FacultyNotFoundException(String email) {
        super("No faculty profile exists for the signed-in account (" + email + "). "
                + "Please contact the administrator.");
    }
}
