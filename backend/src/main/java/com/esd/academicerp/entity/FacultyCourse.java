package com.esd.academicerp.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

/**
 * UML class "Faculty_Courses": "this faculty member teaches this course".
 * Together with Employee and Course it forms a many-to-many relationship.
 */
@Entity
@Table(name = "faculty_courses")
public class FacultyCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "faculty_id", nullable = false)
    private Employee faculty;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    protected FacultyCourse() {
    }

    public Long getId() { return id; }
    public Employee getFaculty() { return faculty; }
    public Course getCourse() { return course; }
}
