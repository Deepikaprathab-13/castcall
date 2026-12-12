package com.castcall.repository;

import com.castcall.model.CallStatus;
import com.castcall.model.CastingCall;
import com.castcall.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CastingCallRepository extends JpaRepository<CastingCall, Long> {
    List<CastingCall> findByStatusOrderByCreatedAtDesc(CallStatus status);

    List<CastingCall> findByCreatedByOrderByCreatedAtDesc(User createdBy);
}
