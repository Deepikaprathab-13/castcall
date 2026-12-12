package com.castcall.service;

import com.castcall.dto.Dtos.AuditionResponse;
import com.castcall.exception.ApiException;
import com.castcall.model.ActorProfile;
import com.castcall.model.Audition;
import com.castcall.model.AuditionStatus;
import com.castcall.model.CallStatus;
import com.castcall.model.CastingCall;
import com.castcall.model.User;
import com.castcall.repository.ActorProfileRepository;
import com.castcall.repository.AuditionRepository;
import com.castcall.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AuditionService {

    private final AuditionRepository auditions;
    private final ActorProfileRepository profiles;
    private final UserRepository users;
    private final CastingCallService callService;
    private final MatchService matchService;
    private final NotificationService notifications;

    public AuditionService(AuditionRepository auditions, ActorProfileRepository profiles, UserRepository users,
                           CastingCallService callService, MatchService matchService,
                           NotificationService notifications) {
        this.auditions = auditions;
        this.profiles = profiles;
        this.users = users;
        this.callService = callService;
        this.matchService = matchService;
        this.notifications = notifications;
    }

    @Transactional
    public AuditionResponse apply(Long callId, String actorEmail, String note) {
        CastingCall call = callService.findCall(callId);
        if (call.getStatus() != CallStatus.OPEN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This casting call is closed");
        }
        if (call.getDeadline() != null && call.getDeadline().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The deadline for this casting call has passed");
        }
        User actor = users.findByEmail(actorEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        ActorProfile profile = profiles.findByUser(actor)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Please complete your actor profile before applying"));
        if (auditions.existsByCastingCallAndActor(call, actor)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already applied to this casting call");
        }

        // Match the actor's skills and languages against the skills the director asked for.
        String actorText = String.join(", ", CastingCallService.parseList(profile.getSkills()))
                + ", " + String.join(", ", CastingCallService.parseList(profile.getLanguages()));
        MatchService.MatchResult result =
                matchService.match(actorText, CastingCallService.parseList(call.getRequiredSkills()));

        Audition audition = new Audition();
        audition.setCastingCall(call);
        audition.setActor(actor);
        audition.setNote(note == null || note.isBlank() ? null : note.trim());
        audition.setMatchScore(result.score());
        audition.setMatchedSkills(String.join(",", result.matched()));
        audition.setAgeInRange(ageFits(call, profile.getAge()));
        auditions.save(audition);

        notifications.auditionSubmitted(audition);
        return toResponse(audition);
    }

    @Transactional(readOnly = true)
    public List<AuditionResponse> myAuditions(String actorEmail) {
        User actor = users.findByEmail(actorEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        return auditions.findByActorOrderByAppliedAtDesc(actor).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditionResponse> forCall(Long callId, String directorEmail) {
        CastingCall call = callService.findCall(callId);
        callService.requireOwner(call, directorEmail);
        return auditions.findByCastingCallOrderByMatchScoreDescAppliedAtAsc(call).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public AuditionResponse updateStatus(Long auditionId, AuditionStatus status, String directorEmail) {
        Audition audition = auditions.findById(auditionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Submission not found"));
        callService.requireOwner(audition.getCastingCall(), directorEmail);
        audition.setStatus(status);
        auditions.save(audition);
        notifications.statusChanged(audition);
        return toResponse(audition);
    }

    private boolean ageFits(CastingCall call, Integer age) {
        if (age == null) {
            return true;
        }
        boolean aboveMin = call.getMinAge() == null || age >= call.getMinAge();
        boolean belowMax = call.getMaxAge() == null || age <= call.getMaxAge();
        return aboveMin && belowMax;
    }

    private AuditionResponse toResponse(Audition a) {
        ActorProfile profile = profiles.findByUser(a.getActor()).orElse(null);
        List<String> matched = CastingCallService.parseList(a.getMatchedSkills());
        List<String> missing = CastingCallService.parseList(a.getCastingCall().getRequiredSkills()).stream()
                .filter(skill -> matched.stream().noneMatch(m -> m.equalsIgnoreCase(skill)))
                .toList();
        return new AuditionResponse(
                a.getId(), a.getCastingCall().getId(), a.getCastingCall().getTitle(), a.getCastingCall().getProjectName(),
                a.getActor().getName(), a.getActor().getEmail(),
                profile == null ? null : profile.getAge(),
                profile == null ? null : profile.getLocation(),
                profile == null ? List.of() : CastingCallService.parseList(profile.getSkills()),
                profile == null ? null : profile.getShowreelUrl(),
                a.getMatchScore(), matched, missing, a.isAgeInRange(),
                a.getNote(), a.getStatus().name(), a.getAppliedAt());
    }
}
