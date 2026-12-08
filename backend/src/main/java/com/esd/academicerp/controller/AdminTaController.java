package com.esd.academicerp.controller;

import com.esd.academicerp.dto.TaAllocationResponse;
import com.esd.academicerp.service.TaRegistrationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin (read-only) overview of all TA allocations. Only ROLE_ADMIN may call
 * /api/admin/** (see SecurityConfig). Admins cannot register TAs: that is the
 * faculty's job in this use case.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminTaController {

    private final TaRegistrationService taService;

    public AdminTaController(TaRegistrationService taService) {
        this.taService = taService;
    }

    @GetMapping("/ta-registrations")
    public List<TaAllocationResponse> allAllocations() {
        return taService.getAllAllocations();
    }
}
