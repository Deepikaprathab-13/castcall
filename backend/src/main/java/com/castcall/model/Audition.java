package com.castcall.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/** One actor submitting for one casting call. The unique constraint stops duplicate submissions. */
@Entity
@Table(name = "auditions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"casting_call_id", "actor_id"}))
public class Audition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "casting_call_id")
    private CastingCall castingCall;

    @ManyToOne(optional = false)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(length = 1000)
    private String note;

    /** 0-100: how many of the call's required skills the actor has. */
    @Column(nullable = false)
    private int matchScore;

    @Column(length = 1000)
    private String matchedSkills;

    /** True when the actor's age is inside the call's age range (or no range was set). */
    @Column(nullable = false)
    private boolean ageInRange;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditionStatus status = AuditionStatus.SUBMITTED;

    @Column(nullable = false)
    private Instant appliedAt = Instant.now();

    public Audition() {
    }

    public Long getId() { return id; }
    public CastingCall getCastingCall() { return castingCall; }
    public void setCastingCall(CastingCall castingCall) { this.castingCall = castingCall; }
    public User getActor() { return actor; }
    public void setActor(User actor) { this.actor = actor; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public String getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(String matchedSkills) { this.matchedSkills = matchedSkills; }
    public boolean isAgeInRange() { return ageInRange; }
    public void setAgeInRange(boolean ageInRange) { this.ageInRange = ageInRange; }
    public AuditionStatus getStatus() { return status; }
    public void setStatus(AuditionStatus status) { this.status = status; }
    public Instant getAppliedAt() { return appliedAt; }
    public void setAppliedAt(Instant appliedAt) { this.appliedAt = appliedAt; }
}
