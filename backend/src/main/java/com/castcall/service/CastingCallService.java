package com.castcall.service;

import com.castcall.dto.Dtos.CallRequest;
import com.castcall.dto.Dtos.CallResponse;
import com.castcall.exception.ApiException;
import com.castcall.model.CallStatus;
import com.castcall.model.CastingCall;
import com.castcall.model.User;
import com.castcall.repository.CastingCallRepository;
import com.castcall.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class CastingCallService {

    private final CastingCallRepository calls;
    private final UserRepository users;

    public CastingCallService(CastingCallRepository calls, UserRepository users) {
        this.calls = calls;
        this.users = users;
    }

    @Transactional
    public CallResponse create(CallRequest request, String directorEmail) {
        User director = findUser(directorEmail);
        List<String> skills = cleanList(request.requiredSkills());
        if (skills.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Add at least one required skill");
        }
        if (request.minAge() != null && request.maxAge() != null && request.minAge() > request.maxAge()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Minimum age cannot be greater than maximum age");
        }
        CastingCall call = new CastingCall();
        call.setTitle(request.title().trim());
        call.setProjectName(request.projectName().trim());
        call.setRoleDescription(request.roleDescription().trim());
        call.setLocation(blankToNull(request.location()));
        call.setLanguage(blankToNull(request.language()));
        call.setMinAge(request.minAge());
        call.setMaxAge(request.maxAge());
        call.setRequiredSkills(String.join(",", skills));
        call.setDeadline(request.deadline());
        call.setCreatedBy(director);
        return toResponse(calls.save(call));
    }

    /** Open calls whose deadline has not passed. */
    @Transactional(readOnly = true)
    public List<CallResponse> listOpen() {
        LocalDate today = LocalDate.now();
        return calls.findByStatusOrderByCreatedAtDesc(CallStatus.OPEN).stream()
                .filter(c -> c.getDeadline() == null || !c.getDeadline().isBefore(today))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CallResponse> listMine(String directorEmail) {
        return calls.findByCreatedByOrderByCreatedAtDesc(findUser(directorEmail)).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CallResponse get(Long id) {
        return toResponse(findCall(id));
    }

    @Transactional
    public CallResponse close(Long id, String directorEmail) {
        CastingCall call = findCall(id);
        requireOwner(call, directorEmail);
        call.setStatus(CallStatus.CLOSED);
        return toResponse(calls.save(call));
    }

    // ---- helpers shared with the other services ----

    public CastingCall findCall(Long id) {
        return calls.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Casting call not found"));
    }

    /** Object-level security: a director can only manage casting calls they created. */
    public void requireOwner(CastingCall call, String directorEmail) {
        if (!call.getCreatedBy().getEmail().equalsIgnoreCase(directorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only manage your own casting calls");
        }
    }

    public static List<String> parseList(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public static List<String> cleanList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(v -> v != null)
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .map(v -> v.replace(",", " "))
                .distinct()
                .toList();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private User findUser(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private CallResponse toResponse(CastingCall c) {
        return new CallResponse(c.getId(), c.getTitle(), c.getProjectName(), c.getRoleDescription(),
                c.getLocation(), c.getLanguage(), c.getMinAge(), c.getMaxAge(),
                parseList(c.getRequiredSkills()), c.getDeadline(), c.getStatus().name(),
                c.getCreatedBy().getName(), c.getCreatedAt());
    }
}
