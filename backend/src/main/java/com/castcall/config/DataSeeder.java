package com.castcall.config;

import com.castcall.model.ActorProfile;
import com.castcall.model.CastingCall;
import com.castcall.model.Role;
import com.castcall.model.User;
import com.castcall.repository.ActorProfileRepository;
import com.castcall.repository.CastingCallRepository;
import com.castcall.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Creates demo accounts and sample casting calls on first start (only when the database is empty). */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final ActorProfileRepository profiles;
    private final CastingCallRepository calls;
    private final PasswordEncoder encoder;
    private final boolean enabled;

    public DataSeeder(UserRepository users, ActorProfileRepository profiles, CastingCallRepository calls,
                      PasswordEncoder encoder, @Value("${app.seed-demo-data:true}") boolean enabled) {
        this.users = users;
        this.profiles = profiles;
        this.calls = calls;
        this.encoder = encoder;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || users.count() > 0) {
            return;
        }
        User director = users.save(new User("Demo Director", "director@castcall.dev",
                encoder.encode("Director@123"), Role.DIRECTOR));
        User actor = users.save(new User("Demo Actor", "actor@castcall.dev",
                encoder.encode("Actor@123"), Role.ACTOR));

        ActorProfile profile = new ActorProfile();
        profile.setUser(actor);
        profile.setAge(22);
        profile.setGender("Female");
        profile.setLocation("Chennai");
        profile.setLanguages("Tamil,English");
        profile.setSkills("acting,dancing,singing,theatre");
        profile.setBio("Fresher actor with stage and short-film experience, looking for first big break.");
        profiles.save(profile);

        calls.save(newCall(director, "Lead Actress", "Untitled Tamil Drama", "Chennai", "Tamil", 20, 28,
                "Emotional lead role in a family drama. Strong screen presence and Tamil dialogue delivery required.",
                "acting,tamil,dancing,theatre"));
        calls.save(newCall(director, "Young Antagonist", "Tamil Action Thriller", "Coimbatore", "Tamil", 18, 25,
                "Intense negative role with action sequences.",
                "acting,tamil,martial arts,horse riding"));
        calls.save(newCall(director, "Host / Anchor", "Web Series Promo Show", "Remote", "English", 20, 35,
                "Energetic on-camera host for a youth web series. Comfortable with improvisation.",
                "anchoring,english,tamil,improvisation"));

        log.info("Seeded demo data. Director: director@castcall.dev / Director@123 | Actor: actor@castcall.dev / Actor@123");
    }

    private CastingCall newCall(User director, String title, String project, String location, String language,
                                int minAge, int maxAge, String description, String skills) {
        CastingCall call = new CastingCall();
        call.setTitle(title);
        call.setProjectName(project);
        call.setLocation(location);
        call.setLanguage(language);
        call.setMinAge(minAge);
        call.setMaxAge(maxAge);
        call.setRoleDescription(description);
        call.setRequiredSkills(skills);
        call.setDeadline(LocalDate.now().plusDays(30));
        call.setCreatedBy(director);
        return call;
    }
}
