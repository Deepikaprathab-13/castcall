package com.castcall.service;

import com.castcall.dto.Dtos.ProfileRequest;
import com.castcall.dto.Dtos.ProfileResponse;
import com.castcall.exception.ApiException;
import com.castcall.model.ActorProfile;
import com.castcall.model.User;
import com.castcall.repository.ActorProfileRepository;
import com.castcall.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfileService {

    private final ActorProfileRepository profiles;
    private final UserRepository users;

    public ProfileService(ActorProfileRepository profiles, UserRepository users) {
        this.profiles = profiles;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(String actorEmail) {
        ActorProfile profile = profiles.findByUser(findUser(actorEmail))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not created yet"));
        return toResponse(profile);
    }

    /** Creates the profile the first time, updates it afterwards. */
    @Transactional
    public ProfileResponse save(String actorEmail, ProfileRequest request) {
        User user = findUser(actorEmail);
        ActorProfile profile = profiles.findByUser(user).orElseGet(ActorProfile::new);
        List<String> skills = CastingCallService.cleanList(request.skills());
        if (skills.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Add at least one skill");
        }
        profile.setUser(user);
        profile.setAge(request.age());
        profile.setGender(request.gender() == null ? null : request.gender().trim());
        profile.setLocation(request.location() == null ? null : request.location().trim());
        profile.setLanguages(String.join(",", CastingCallService.cleanList(request.languages())));
        profile.setSkills(String.join(",", skills));
        profile.setBio(request.bio() == null ? null : request.bio().trim());
        profile.setShowreelUrl(request.showreelUrl() == null || request.showreelUrl().isBlank()
                ? null : request.showreelUrl().trim());
        return toResponse(profiles.save(profile));
    }

    private User findUser(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private ProfileResponse toResponse(ActorProfile p) {
        return new ProfileResponse(p.getId(), p.getUser().getName(), p.getUser().getEmail(),
                p.getAge(), p.getGender(), p.getLocation(),
                CastingCallService.parseList(p.getLanguages()),
                CastingCallService.parseList(p.getSkills()),
                p.getBio(), p.getShowreelUrl());
    }
}
