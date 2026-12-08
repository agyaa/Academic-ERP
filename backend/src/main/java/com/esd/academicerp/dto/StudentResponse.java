package com.esd.academicerp.dto;

import com.esd.academicerp.entity.Student;

/** A student as sent to the frontend (only fields needed for selection). */
public record StudentResponse(
        Long id,
        String rollNumber,
        String fullName,
        String email,
        String domain) {

    public static StudentResponse from(Student student) {
        String domain = student.getDomain().getProgram() + " (" + student.getDomain().getBatch() + ")";
        return new StudentResponse(
                student.getId(),
                student.getRollNumber(),
                student.getFullName(),
                student.getEmail(),
                domain);
    }
}
