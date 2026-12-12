package com.castcall.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** An actor's portfolio. One profile per actor account. */
@Entity
@Table(name = "actor_profiles")
public class ActorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    private Integer age;

    private String gender;

    private String location;

    /** Comma separated, e.g. "Tamil,English". */
    @Column(length = 500)
    private String languages;

    /** Comma separated, e.g. "acting,dancing,singing". Used for matching with casting calls. */
    @Column(length = 1000)
    private String skills;

    @Column(length = 2000)
    private String bio;

    /** Link to a showreel / audition video (YouTube, Google Drive...). */
    @Column(length = 500)
    private String showreelUrl;

    public ActorProfile() {
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getLanguages() { return languages; }
    public void setLanguages(String languages) { this.languages = languages; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getShowreelUrl() { return showreelUrl; }
    public void setShowreelUrl(String showreelUrl) { this.showreelUrl = showreelUrl; }
}
