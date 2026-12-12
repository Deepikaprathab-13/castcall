package com.castcall.controller;

import com.castcall.dto.Dtos.AuditionRequest;
import com.castcall.dto.Dtos.AuditionResponse;
import com.castcall.dto.Dtos.CallRequest;
import com.castcall.dto.Dtos.CallResponse;
import com.castcall.service.AuditionService;
import com.castcall.service.CastingCallService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/calls")
@SecurityRequirement(name = "bearerAuth")
public class CastingCallController {

    private final CastingCallService callService;
    private final AuditionService auditionService;

    public CastingCallController(CastingCallService callService, AuditionService auditionService) {
        this.callService = callService;
        this.auditionService = auditionService;
    }

    /** Public: anyone can browse open casting calls. */
    @GetMapping
    public List<CallResponse> listOpen() {
        return callService.listOpen();
    }

    /** Director: casting calls I posted. */
    @GetMapping("/mine")
    public List<CallResponse> mine(Authentication auth) {
        return callService.listMine(auth.getName());
    }

    @GetMapping("/{id}")
    public CallResponse get(@PathVariable Long id) {
        return callService.get(id);
    }

    /** Director: post a new casting call. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CallResponse create(@Valid @RequestBody CallRequest request, Authentication auth) {
        return callService.create(request, auth.getName());
    }

    /** Director: stop accepting submissions. */
    @PatchMapping("/{id}/close")
    public CallResponse close(@PathVariable Long id, Authentication auth) {
        return callService.close(id, auth.getName());
    }

    /** Actor: submit for this role (uses the actor's saved profile). The note is optional. */
    @PostMapping("/{id}/audition")
    @ResponseStatus(HttpStatus.CREATED)
    public AuditionResponse apply(@PathVariable Long id,
                                  @Valid @RequestBody(required = false) AuditionRequest request,
                                  Authentication auth) {
        String note = request == null ? null : request.note();
        return auditionService.apply(id, auth.getName(), note);
    }

    /** Director: submissions for my casting call, best skill match first. */
    @GetMapping("/{id}/auditions")
    public List<AuditionResponse> auditions(@PathVariable Long id, Authentication auth) {
        return auditionService.forCall(id, auth.getName());
    }
}
