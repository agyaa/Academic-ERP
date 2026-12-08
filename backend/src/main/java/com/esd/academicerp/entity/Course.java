package com.esd.academicerp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** UML class "Courses". */
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long id;

    @Column(name = "course_code", nullable = false)
    private String courseCode;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    // Java field is "academicYear"; the column keeps the UML name "year".
    @Column(name = "year", nullable = false)
    private Integer academicYear;

    @Column(name = "term", nullable = false)
    private String term;

    @Column(name = "credits", nullable = false)
    private Integer credits;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    protected Course() {
    }

    public Long getId() { return id; }
    public String getCourseCode() { return courseCode; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Integer getAcademicYear() { return academicYear; }
    public String getTerm() { return term; }
    public Integer getCredits() { return credits; }
    public Integer getCapacity() { return capacity; }
}
