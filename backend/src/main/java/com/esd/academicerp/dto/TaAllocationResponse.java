package com.esd.academicerp.dto;

import com.esd.academicerp.entity.CourseTa;

/** One "student X is TA for course Y" row as sent to the frontend. */
public record TaAllocationResponse(
        Long id,
        Long courseId,
        String courseCode,
        String courseName,
        Long studentId,
        String rollNumber,
        String studentName,
        String studentEmail) {

    public static TaAllocationResponse from(CourseTa ta) {
        return new TaAllocationResponse(
                ta.getId(),
                ta.getCourse().getId(),
                ta.getCourse().getCourseCode(),
                ta.getCourse().getName(),
                ta.getStudent().getId(),
                ta.getStudent().getRollNumber(),
                ta.getStudent().getFullName(),
                ta.getStudent().getEmail());
    }
}
