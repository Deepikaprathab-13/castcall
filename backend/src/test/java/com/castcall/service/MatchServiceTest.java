package com.castcall.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchServiceTest {

    private final MatchService service = new MatchService();

    @Test
    void javaDoesNotMatchInsideJavaScript() {
        MatchService.MatchResult result =
                service.match("Skilled in JavaScript and React", List.of("Java", "React"));

        assertEquals(50, result.score());
        assertEquals(List.of("React"), result.matched());
        assertEquals(List.of("Java"), result.missing());
    }

    @Test
    void ignoresCaseAndTreatsHyphenAsSpace() {
        MatchService.MatchResult result =
                service.match("Built REST APIs with SPRING-BOOT and MySQL", List.of("spring boot", "rest", "mysql"));

        assertEquals(100, result.score());
        assertTrue(result.missing().isEmpty());
    }

    @Test
    void handlesSpecialCharactersInSkills() {
        MatchService.MatchResult result = service.match("Experienced in C++ and Node.js", List.of("C++", "Node.js"));

        assertEquals(100, result.score());
    }

    @Test
    void noSkillsGivesZeroScore() {
        assertEquals(0, service.match("anything", List.of()).score());
        assertEquals(0, service.match(null, null).score());
    }

    @Test
    void emptyResumeMatchesNothing() {
        MatchService.MatchResult result = service.match("", List.of("java", "sql"));

        assertEquals(0, result.score());
        assertEquals(2, result.missing().size());
    }
}
