package com.castcall.controller;

import com.castcall.dto.Dtos.AuditionResponse;
import com.castcall.dto.Dtos.StatusUpdateRequest;
import com.castcall.service.AuditionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auditions")
@SecurityRequirement(name = "bearerAuth")
public class AuditionController {

    private final AuditionService auditionService;

    public AuditionController(AuditionService auditionService) {
        this.auditionService = auditionService;
    }

    /** Actor: my submissions and their status. */
    @GetMapping("/me")
    public List<AuditionResponse> mine(Authentication auth) {
        return auditionService.myAuditions(auth.getName());
    }

    /** Director: SUBMITTED -> SHORTLISTED -> AUDITION_SCHEDULED -> SELECTED / REJECTED. */
    @PatchMapping("/{id}/status")
    public AuditionResponse updateStatus(@PathVariable Long id,
                                         @Valid @RequestBody StatusUpdateRequest request,
                                         Authentication auth) {
        return auditionService.updateStatus(id, request.status(), auth.getName());
    }
}
