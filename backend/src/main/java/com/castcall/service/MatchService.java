package com.castcall.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Compares resume text with a job's required skills.
 * This is simple keyword matching (not machine learning): score = matched skills / required skills.
 * Whole-word matching means "java" does NOT match inside "javascript".
 */
@Service
public class MatchService {

    public record MatchResult(int score, List<String> matched, List<String> missing) {
    }

    public MatchResult match(String resumeText, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return new MatchResult(0, List.of(), List.of());
        }
        String text = normalize(resumeText);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String raw : requiredSkills) {
            String display = raw == null ? "" : raw.trim();
            if (display.isEmpty()) {
                continue;
            }
            String skill = normalize(display);
            // (?<![a-z0-9]) and (?![a-z0-9]) = "not part of a bigger word"
            Pattern pattern = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(skill) + "(?![a-z0-9])");
            if (pattern.matcher(text).find()) {
                matched.add(display);
            } else {
                missing.add(display);
            }
        }

        int total = matched.size() + missing.size();
        int score = total == 0 ? 0 : (int) Math.round(matched.size() * 100.0 / total);
        return new MatchResult(score, matched, missing);
    }

    /** Lowercase, and treat hyphens/underscores/line breaks as spaces ("Spring-Boot" == "spring boot"). */
    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[\\-_]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
