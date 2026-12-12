package com.castcall.repository;

import com.castcall.model.ActorProfile;
import com.castcall.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActorProfileRepository extends JpaRepository<ActorProfile, Long> {
    Optional<ActorProfile> findByUser(User user);
}
