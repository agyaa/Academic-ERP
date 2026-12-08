package com.esd.academicerp.controller;

import com.esd.academicerp.dto.CourseResponse;
import com.esd.academicerp.dto.StudentResponse;
import com.esd.academicerp.dto.TaAllocationResponse;
import com.esd.academicerp.dto.TaRegistrationRequest;
import com.esd.academicerp.service.TaRegistrationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP layer for faculty. Only ROLE_USER may call /api/faculty/** (see SecurityConfig).
 * The controller only: reads the request -> calls the service -> returns the response.
 * No business rules here.
 */
@RestController
@RequestMapping("/api/faculty")
public class FacultyTaController {

    private final TaRegistrationService taService;

    public FacultyTaController(TaRegistrationService taService) {
        this.taService = taService;
    }

    /** Course dropdown: the courses taught by the logged-in faculty member. */
    @GetMapping("/courses")
    public List<CourseResponse> myCourses(@AuthenticationPrincipal OidcUser principal) {
        return taService.getCoursesTaughtBy(principal.getEmail());
    }

    /** Student selection list. Optional ?q=text filters by roll number / name / email. */
    @GetMapping("/students")
    public List<StudentResponse> students(@RequestParam(name = "q", required = false) String q) {
        return taService.searchStudents(q);
    }

    /** TA allocations for the courses of the logged-in faculty member. */
    @GetMapping("/ta-registrations")
    public List<TaAllocationResponse> myAllocations(@AuthenticationPrincipal OidcUser principal) {
        return taService.getAllocationsForFaculty(principal.getEmail());
    }

    /**
     * Register a student as TA for a course.
     * @Valid makes Spring check the annotations on TaRegistrationRequest
     * (a failure becomes a 400 via GlobalExceptionHandler).
     */
    @PostMapping("/ta-registrations")
    public ResponseEntity<TaAllocationResponse> register(@AuthenticationPrincipal OidcUser principal,
                                                         @Valid @RequestBody TaRegistrationRequest request) {
        TaAllocationResponse created = taService.registerTa(principal.getEmail(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
