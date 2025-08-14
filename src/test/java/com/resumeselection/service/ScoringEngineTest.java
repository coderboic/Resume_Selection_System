package com.resumeselection.service;

import com.resumeselection.model.Candidate;
import com.resumeselection.model.Education;
import com.resumeselection.model.Experience;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the ScoringEngine class
 * covering various scoring scenarios and edge cases.
 */
class ScoringEngineTest {

    private ScoringEngine scoringEngine;
    private Candidate testCandidate;

    @BeforeEach
    void setUp() {
        // Create scoring engine with default configuration
        scoringEngine = new ScoringEngine();
        
        // Create test candidate
        testCandidate = createTestCandidate();
    }

    private Candidate createTestCandidate() {
        Candidate candidate = new Candidate();
        candidate.setName("John Doe");
        candidate.setEmail("john.smith@techcorp.com");
        candidate.setPhone("(555) 123-4567");
        
        // Add skills
        candidate.setSkills(Arrays.asList("Java", "Spring Boot", "MySQL", "Git", "Agile"));
        
        // Add experience
        Experience exp1 = new Experience("Tech Corp", "Senior Java Developer", 
                                       LocalDate.of(2020, 1, 1), LocalDate.of(2023, 12, 31));
        Experience exp2 = new Experience("StartupXYZ", "Software Developer", 
                                       LocalDate.of(2018, 6, 1), LocalDate.of(2019, 12, 31));
        candidate.setExperiences(Arrays.asList(exp1, exp2));
        
        // Add education
        Education education = new Education("Bachelor of Science", "Computer Science", "State University");
        education.setGraduationDate(LocalDate.of(2018, 5, 15));
        education.setGpa(3.5);
        candidate.setEducations(Arrays.asList(education));
        
        return candidate;
    }

    @Test
    void testScoreCandidate() {
        Candidate scoredCandidate = scoringEngine.scoreCandidate(testCandidate);
        
        assertNotNull(scoredCandidate);
        assertTrue(scoredCandidate.getTotalScore() > 0);
        assertTrue(scoredCandidate.getSkillsScore() >= 0);
        assertTrue(scoredCandidate.getExperienceScore() >= 0);
        assertTrue(scoredCandidate.getEducationScore() >= 0);
        assertTrue(scoredCandidate.getKeywordScore() >= 0);
        
        // Verify score is within valid range
        assertTrue(scoredCandidate.getTotalScore() <= 100);
        assertTrue(scoredCandidate.getSkillsScore() <= 100);
        assertTrue(scoredCandidate.getExperienceScore() <= 100);
        assertTrue(scoredCandidate.getEducationScore() <= 100);
        assertTrue(scoredCandidate.getKeywordScore() <= 100);
    }

    @Test
    void testScoreAndRankCandidates() {
        // Create multiple candidates with different scores
        Candidate candidate1 = createTestCandidate();
        candidate1.setName("John High Score");
        
        Candidate candidate2 = createTestCandidate();
        candidate2.setName("Jane Medium Score");
        candidate2.setSkills(Arrays.asList("Java", "Spring")); // Fewer skills
        
        Candidate candidate3 = new Candidate();
        candidate3.setName("Bob Low Score");
        candidate3.setSkills(Arrays.asList("HTML", "CSS")); // Different skills
        candidate3.setExperiences(Arrays.asList()); // No experience
        candidate3.setEducations(Arrays.asList()); // No education
        
        List<Candidate> candidates = Arrays.asList(candidate1, candidate2, candidate3);
        List<Candidate> rankedCandidates = scoringEngine.scoreAndRankCandidates(candidates);
        
        assertNotNull(rankedCandidates);
        assertEquals(3, rankedCandidates.size());
        
        // Verify candidates are sorted by score (descending)
        for (int i = 0; i < rankedCandidates.size() - 1; i++) {
            assertTrue(rankedCandidates.get(i).getTotalScore() >= 
                      rankedCandidates.get(i + 1).getTotalScore());
        }
    }

    @Test
    void testCustomScoringConfiguration() {
        // Create custom configuration with different weights
        ScoringEngine.ScoringConfig customConfig = new ScoringEngine.ScoringConfig()
            .skillsWeight(0.6)  // Increase skills weight
            .experienceWeight(0.2)
            .educationWeight(0.1)
            .keywordWeight(0.1)
            .requiredSkills(Set.of("java", "spring boot"))
            .preferredSkills(Set.of("mysql", "docker", "kubernetes"))
            .minimumExperience(3);

        ScoringEngine customEngine = new ScoringEngine(customConfig);
        
        // Create separate candidate instances to avoid scoring conflicts
        Candidate testCandidate1 = createTestCandidate();
        Candidate testCandidate2 = createTestCandidate();
        
        Candidate scored1 = scoringEngine.scoreCandidate(testCandidate1);
        Candidate scored2 = customEngine.scoreCandidate(testCandidate2);
        
        // Scores should be different due to different weights
        assertNotEquals(scored1.getTotalScore(), scored2.getTotalScore());
    }

    @Test
    void testFilterByMinimumScore() {
        List<Candidate> candidates = Arrays.asList(
            createCandidateWithScore(85.0),
            createCandidateWithScore(75.0),
            createCandidateWithScore(65.0),
            createCandidateWithScore(45.0)
        );

        List<Candidate> filtered = scoringEngine.filterByMinimumScore(candidates, 70.0);
        
        assertEquals(2, filtered.size());
        assertTrue(filtered.stream().allMatch(c -> c.getTotalScore() >= 70.0));
    }

    @Test
    void testGetScoringBreakdown() {
        Candidate scoredCandidate = scoringEngine.scoreCandidate(testCandidate);
        var breakdown = scoringEngine.getScoringBreakdown(scoredCandidate);
        
        assertNotNull(breakdown);
        assertTrue(breakdown.containsKey("candidateName"));
        assertTrue(breakdown.containsKey("totalScore"));
        assertTrue(breakdown.containsKey("individualScores"));
        assertTrue(breakdown.containsKey("weights"));
        assertTrue(breakdown.containsKey("details"));
        
        assertEquals(testCandidate.getName(), breakdown.get("candidateName"));
        assertEquals(scoredCandidate.getTotalScore(), breakdown.get("totalScore"));
    }

    @Test
    void testEmptyCandidate() {
        Candidate emptyCandidate = new Candidate();
        emptyCandidate.setName("Empty Candidate");
        
        Candidate scored = scoringEngine.scoreCandidate(emptyCandidate);
        
        assertNotNull(scored);
        assertEquals(0.0, scored.getSkillsScore());
        assertEquals(0.0, scored.getExperienceScore());
        assertTrue(scored.getEducationScore() >= 0); // Should have minimum score
        assertEquals(0.0, scored.getKeywordScore());
    }

    @Test
    void testCandidateWithHighEducation() {
        Candidate candidate = new Candidate();
        candidate.setName("PhD Candidate");
        
        Education phd = new Education("Doctor of Philosophy", "Computer Science", "Top University");
        phd.setGraduationDate(LocalDate.of(2020, 5, 15));
        phd.setGpa(3.9);
        candidate.setEducations(Arrays.asList(phd));
        
        Candidate scored = scoringEngine.scoreCandidate(candidate);
        
        // PhD should get high education score
        assertTrue(scored.getEducationScore() >= 90);
    }

    @Test
    void testCandidateWithLongExperience() {
        Candidate candidate = new Candidate();
        candidate.setName("Experienced Developer");
        candidate.setSkills(Arrays.asList("Java"));
        
        // Add long experience
        Experience longExp = new Experience("Big Tech", "Principal Engineer", 
                                          LocalDate.of(2010, 1, 1), LocalDate.of(2023, 12, 31));
        candidate.setExperiences(Arrays.asList(longExp));
        
        Candidate scored = scoringEngine.scoreCandidate(candidate);
        
        // Long experience should get high experience score
        assertTrue(scored.getExperienceScore() >= 80);
    }

    @Test
    void testCandidateComparison() {
        Candidate candidate1 = createTestCandidate();
        candidate1.setName("Candidate 1");
        
        Candidate candidate2 = createTestCandidate();
        candidate2.setName("Candidate 2");
        candidate2.setSkills(Arrays.asList("HTML", "CSS")); // Lower skills
        
        scoringEngine.scoreCandidate(candidate1);
        scoringEngine.scoreCandidate(candidate2);
        
        // candidate1 should have higher score and come first when sorted
        assertTrue(candidate1.compareTo(candidate2) < 0);
    }

    // Helper method to create candidate with specific score
    private Candidate createCandidateWithScore(double score) {
        Candidate candidate = new Candidate();
        candidate.setName("Test Candidate " + score);
        candidate.setTotalScore(score);
        return candidate;
    }
}
