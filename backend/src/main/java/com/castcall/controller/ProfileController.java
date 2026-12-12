package com.castcall.controller;

import com.castcall.dto.Dtos.ProfileRequest;
import com.castcall.dto.Dtos.ProfileResponse;
import com.castcall.service.ProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /** Actor: my profile (404 until it is created). */
    @GetMapping("/me")
    public ProfileResponse me(Authentication auth) {
        return profileService.get(auth.getName());
    }

    /** Actor: create or update my profile. */
    @PutMapping("/me")
    public ProfileResponse save(@Valid @RequestBody ProfileRequest request, Authentication auth) {
        return profileService.save(auth.getName(), request);
    }
}
