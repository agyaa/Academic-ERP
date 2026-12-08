package com.esd.academicerp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * UML class "Course_TA": "this student is a TA for this course".
 * One row is created when a faculty member registers a student as TA.
 * The database also enforces UNIQUE (course_id, student_id).
 */
@Entity
@Table(name = "course_ta")
public class CourseTa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    protected CourseTa() {
        // required by JPA
    }

    public CourseTa(Course course, Student student) {
        this.course = course;
        this.student = student;
    }

    public Long getId() { return id; }
    public Course getCourse() { return course; }
    public Student getStudent() { return student; }
}
