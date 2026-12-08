package com.esd.academicerp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. @SpringBootApplication turns on component scanning for this
 * package and every sub-package (entity, repository, service, controller ...).
 */
@SpringBootApplication
public class AcademicErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcademicErpApplication.class, args);
    }
}
