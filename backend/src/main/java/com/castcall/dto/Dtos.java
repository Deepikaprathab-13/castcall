package com.castcall.dto;

import com.castcall.model.AuditionStatus;
import com.castcall.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Request / response objects. Entities are never returned directly,
 * so password hashes and internal fields cannot leak through the API.
 */
public final class Dtos {

    private Dtos() {
    }

    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password,
            @NotNull(message = "Choose a role: ACTOR or DIRECTOR") Role role) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {
    }

    public record AuthResponse(String token, String name, String email, String role) {
    }

    public record ProfileRequest(
            @NotNull(message = "Age is required") @Min(5) @Max(100) Integer age,
            String gender,
            String location,
            List<String> languages,
            @NotEmpty(message = "Add at least one skill") List<String> skills,
            @Size(max = 2000) String bio,
            @Size(max = 500)
            @Pattern(regexp = "^$|^https?://\\S+$",
                    message = "Showreel must be a link starting with http:// or https://") String showreelUrl) {
    }

    public record ProfileResponse(
            Long id,
            String name,
            String email,
            Integer age,
            String gender,
            String location,
            List<String> languages,
            List<String> skills,
            String bio,
            String showreelUrl) {
    }

    public record CallRequest(
            @NotBlank String title,
            @NotBlank String projectName,
            @NotBlank @Size(max = 4000) String roleDescription,
            String location,
            String language,
            @Min(0) Integer minAge,
            @Min(0) Integer maxAge,
            @NotEmpty(message = "Add at least one required skill") List<String> requiredSkills,
            LocalDate deadline) {
    }

    public record CallResponse(
            Long id,
            String title,
            String projectName,
            String roleDescription,
            String location,
            String language,
            Integer minAge,
            Integer maxAge,
            List<String> requiredSkills,
            LocalDate deadline,
            String status,
            String postedBy,
            Instant createdAt) {
    }

    public record AuditionRequest(@Size(max = 1000) String note) {
    }

    public record AuditionResponse(
            Long id,
            Long callId,
            String callTitle,
            String projectName,
            String actorName,
            String actorEmail,
            Integer actorAge,
            String actorLocation,
            List<String> actorSkills,
            String showreelUrl,
            int matchScore,
            List<String> matchedSkills,
            List<String> missingSkills,
            boolean ageInRange,
            String note,
            String status,
            Instant appliedAt) {
    }

    public record StatusUpdateRequest(@NotNull AuditionStatus status) {
    }
}
