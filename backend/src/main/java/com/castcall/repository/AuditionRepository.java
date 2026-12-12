package com.castcall.repository;

import com.castcall.model.Audition;
import com.castcall.model.CastingCall;
import com.castcall.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditionRepository extends JpaRepository<Audition, Long> {
    boolean existsByCastingCallAndActor(CastingCall call, User actor);

    List<Audition> findByActorOrderByAppliedAtDesc(User actor);

    /** Best match first, so the director sees the strongest submissions at the top. */
    List<Audition> findByCastingCallOrderByMatchScoreDescAppliedAtAsc(CastingCall call);
}
