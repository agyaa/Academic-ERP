package com.esd.academicerp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** UML class "Domains" - a programme such as "M.Tech CSE" for a given batch year. */
@Entity
@Table(name = "domains")
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Long id;

    @Column(name = "program", nullable = false)
    private String program;

    @Column(name = "batch", nullable = false)
    private Integer batch;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification")
    private String qualification;

    protected Domain() {
    }

    public Long getId() { return id; }
    public String getProgram() { return program; }
    public Integer getBatch() { return batch; }
    public Integer getCapacity() { return capacity; }
    public String getQualification() { return qualification; }
}
