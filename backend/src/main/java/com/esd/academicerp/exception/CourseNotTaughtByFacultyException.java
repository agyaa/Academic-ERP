package com.esd.academicerp.exception;

/** A faculty member tried to allocate a TA to a course they do not teach -> HTTP 403. */
public class CourseNotTaughtByFacultyException extends RuntimeException {

    public CourseNotTaughtByFacultyException(String courseCode) {
        super("You can only register TAs for courses you teach. You are not assigned to course "
                + courseCode + ".");
    }
}
