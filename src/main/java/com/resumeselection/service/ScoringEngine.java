package com.resumeselection.service;

import com.resumeselection.model.Candidate;
import com.resumeselection.model.Education;
import com.resumeselection.model.Experience;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Advanced scoring engine for evaluating and ranking
 * candidates based on configurable weighted criteria.
 */
public class ScoringEngine {

    /**
     * Configuration class for scoring weights
     */
    public static class ScoringConfig {
        private double skillsWeight = 0.4;      // 40%
        private double experienceWeight = 0.3;   // 30%
        private double educationWeight = 0.2;    // 20%
        private double keywordWeight = 0.1;      // 10%
        
        private Set<String> requiredSkills = new HashSet<>();
        private Set<String> preferredSkills = new HashSet<>();
        private int minimumExperience = 0;
        private String preferredEducationLevel = "";

        // Builder methods
        public ScoringConfig skillsWeight(double weight) {
            this.skillsWeight = weight;
            return this;
        }

        public ScoringConfig experienceWeight(double weight) {
            this.experienceWeight = weight;
            return this;
        }

        public ScoringConfig educationWeight(double weight) {
            this.educationWeight = weight;
            return this;
        }

        public ScoringConfig keywordWeight(double weight) {
            this.keywordWeight = weight;
            return this;
        }

        public ScoringConfig requiredSkills(Set<String> skills) {
            this.requiredSkills = new HashSet<>(skills);
            return this;
        }

        public ScoringConfig preferredSkills(Set<String> skills) {
            this.preferredSkills = new HashSet<>(skills);
            return this;
        }

        public ScoringConfig minimumExperience(int years) {
            this.minimumExperience = years;
            return this;
        }

        public ScoringConfig preferredEducationLevel(String level) {
            this.preferredEducationLevel = level;
            return this;
        }

        // Getters
        public double getSkillsWeight() { return skillsWeight; }
        public double getExperienceWeight() { return experienceWeight; }
        public double getEducationWeight() { return educationWeight; }
        public double getKeywordWeight() { return keywordWeight; }
        public Set<String> getRequiredSkills() { return requiredSkills; }
        public Set<String> getPreferredSkills() { return preferredSkills; }
        public int getMinimumExperience() { return minimumExperience; }
        public String getPreferredEducationLevel() { return preferredEducationLevel; }
    }

    private ScoringConfig config;
    
    // Default job requirements for software development role
    private static final Set<String> DEFAULT_REQUIRED_SKILLS = Set.of(
        "java", "programming", "software development"
    );
    
    private static final Set<String> DEFAULT_PREFERRED_SKILLS = Set.of(
        "spring", "spring boot", "mysql", "postgresql", "rest api", "microservices",
        "docker", "kubernetes", "git", "agile", "scrum", "javascript", "react", "angular"
    );

    /**
     * Default constructor with standard configuration
     */
    public ScoringEngine() {
        this.config = new ScoringConfig()
            .requiredSkills(DEFAULT_REQUIRED_SKILLS)
            .preferredSkills(DEFAULT_PREFERRED_SKILLS)
            .minimumExperience(2)
            .preferredEducationLevel("bachelor");
    }

    /**
     * Constructor with custom configuration
     */
    public ScoringEngine(ScoringConfig config) {
        this.config = config;
    }

    /**
     * Score and rank a list of candidates
     */
    public List<Candidate> scoreAndRankCandidates(List<Candidate> candidates) {
        // Score each candidate
        List<Candidate> scoredCandidates = candidates.stream()
            .map(this::scoreCandidate)
            .collect(Collectors.toList());

        // Sort by total score (descending) - natural order is already descending
        Collections.sort(scoredCandidates);

        return scoredCandidates;
    }

    /**
     * Score an individual candidate
     */
    public Candidate scoreCandidate(Candidate candidate) {
        double skillsScore = calculateSkillsScore(candidate);
        double experienceScore = calculateExperienceScore(candidate);
        double educationScore = calculateEducationScore(candidate);
        double keywordScore = calculateKeywordScore(candidate);

        // Calculate weighted total score
        double totalScore = (skillsScore * config.getSkillsWeight()) +
                           (experienceScore * config.getExperienceWeight()) +
                           (educationScore * config.getEducationWeight()) +
                           (keywordScore * config.getKeywordWeight());

        // Set individual scores
        candidate.setSkillsScore(skillsScore);
        candidate.setExperienceScore(experienceScore);
        candidate.setEducationScore(educationScore);
        candidate.setKeywordScore(keywordScore);
        candidate.setTotalScore(totalScore);

        return candidate;
    }

    /**
     * Calculate skills score based on required and preferred skills
     */
    private double calculateSkillsScore(Candidate candidate) {
        if (candidate.getSkills() == null || candidate.getSkills().isEmpty()) {
            return 0.0;
        }

        Set<String> candidateSkills = candidate.getSkills().stream()
            .map(String::toLowerCase)
            .collect(Collectors.toSet());

        double score = 0.0;
        int totalRequirements = config.getRequiredSkills().size() + config.getPreferredSkills().size();

        if (totalRequirements == 0) {
            // If no specific requirements, give points for any technical skills
            return Math.min(candidateSkills.size() * 10, 100);
        }

        // Check required skills (worth 60% of skills score)
        int requiredMatches = 0;
        for (String requiredSkill : config.getRequiredSkills()) {
            if (candidateSkills.contains(requiredSkill.toLowerCase())) {
                requiredMatches++;
            }
        }
        
        if (!config.getRequiredSkills().isEmpty()) {
            score += (requiredMatches / (double) config.getRequiredSkills().size()) * 60;
        }

        // Check preferred skills (worth 40% of skills score)
        int preferredMatches = 0;
        for (String preferredSkill : config.getPreferredSkills()) {
            if (candidateSkills.contains(preferredSkill.toLowerCase())) {
                preferredMatches++;
            }
        }
        
        if (!config.getPreferredSkills().isEmpty()) {
            score += (preferredMatches / (double) config.getPreferredSkills().size()) * 40;
        }

        return Math.min(score, 100);
    }

    /**
     * Calculate experience score based on years and relevance
     */
    private double calculateExperienceScore(Candidate candidate) {
        if (candidate.getExperiences() == null || candidate.getExperiences().isEmpty()) {
            return 0.0;
        }

        int totalYears = candidate.getTotalYearsOfExperience();
        double score = 0.0;

        // Base score for meeting minimum experience
        if (totalYears >= config.getMinimumExperience()) {
            score += 50; // Base 50 points for meeting minimum
        } else {
            // Partial credit for partial experience
            score += (totalYears / (double) config.getMinimumExperience()) * 30;
        }

        // Bonus points for additional experience (up to 10 years)
        int bonusYears = Math.max(0, totalYears - config.getMinimumExperience());
        score += Math.min(bonusYears * 5, 25); // Up to 25 bonus points

        // Bonus for senior positions
        long seniorPositions = candidate.getExperiences().stream()
            .filter(Experience::isSeniorPosition)
            .count();
        score += seniorPositions * 10; // 10 points per senior position

        // Bonus for current employment
        boolean hasCurrentJob = candidate.getExperiences().stream()
            .anyMatch(Experience::isCurrentJob);
        if (hasCurrentJob) {
            score += 5;
        }

        return Math.min(score, 100);
    }

    /**
     * Calculate education score based on degree level and field
     */
    private double calculateEducationScore(Candidate candidate) {
        if (candidate.getEducations() == null || candidate.getEducations().isEmpty()) {
            return 20.0; // Minimum score for work experience
        }

        double score = 0.0;
        
        // Find the highest education level
        Education highestEducation = candidate.getEducations().stream()
            .max(Education::compareTo)
            .orElse(null);

        if (highestEducation != null) {
            // Score based on degree type
            switch (highestEducation.getDegreeType()) {
                case DOCTORATE:
                    score = 100;
                    break;
                case MASTER:
                case PROFESSIONAL:
                    score = 85;
                    break;
                case BACHELOR:
                    score = 70;
                    break;
                case ASSOCIATE:
                case DIPLOMA:
                    score = 50;
                    break;
                case HIGH_SCHOOL:
                case CERTIFICATE:
                    score = 30;
                    break;
                default:
                    score = 20;
            }

            // Bonus for STEM fields
            if (highestEducation.isSTEMField()) {
                score += 10;
            }

            // Bonus for recent graduation (fresh knowledge)
            if (highestEducation.isRecentGraduation()) {
                score += 5;
            }

            // GPA bonus if available
            if (highestEducation.getGpa() != null) {
                if (highestEducation.getGpa() >= 3.5) {
                    score += 10;
                } else if (highestEducation.getGpa() >= 3.0) {
                    score += 5;
                }
            }
        }

        return Math.min(score, 100);
    }

    /**
     * Calculate keyword score (simple implementation)
     */
    private double calculateKeywordScore(Candidate candidate) {
        // This could be enhanced to look for industry-specific keywords
        // For now, give points based on skills diversity
        if (candidate.getSkills() == null) {
            return 0.0;
        }

        int skillCount = candidate.getSkills().size();
        return Math.min(skillCount * 5, 100); // 5 points per skill, max 100
    }

    /**
     * Get detailed scoring breakdown for a candidate
     */
    public Map<String, Object> getScoringBreakdown(Candidate candidate) {
        Map<String, Object> breakdown = new HashMap<>();
        
        breakdown.put("candidateName", candidate.getName());
        breakdown.put("totalScore", candidate.getTotalScore());
        
        Map<String, Double> scores = new HashMap<>();
        scores.put("skills", candidate.getSkillsScore());
        scores.put("experience", candidate.getExperienceScore());
        scores.put("education", candidate.getEducationScore());
        scores.put("keywords", candidate.getKeywordScore());
        breakdown.put("individualScores", scores);
        
        Map<String, Double> weights = new HashMap<>();
        weights.put("skills", config.getSkillsWeight() * 100);
        weights.put("experience", config.getExperienceWeight() * 100);
        weights.put("education", config.getEducationWeight() * 100);
        weights.put("keywords", config.getKeywordWeight() * 100);
        breakdown.put("weights", weights);
        
        Map<String, Object> details = new HashMap<>();
        details.put("totalSkills", candidate.getSkills() != null ? candidate.getSkills().size() : 0);
        details.put("totalExperience", candidate.getTotalYearsOfExperience());
        details.put("highestEducation", candidate.getHighestEducation());
        details.put("requiredSkillsMatched", countMatchingSkills(candidate, config.getRequiredSkills()));
        details.put("preferredSkillsMatched", countMatchingSkills(candidate, config.getPreferredSkills()));
        breakdown.put("details", details);
        
        return breakdown;
    }

    /**
     * Count matching skills
     */
    private int countMatchingSkills(Candidate candidate, Set<String> targetSkills) {
        if (candidate.getSkills() == null || targetSkills.isEmpty()) {
            return 0;
        }
        
        Set<String> candidateSkills = candidate.getSkills().stream()
            .map(String::toLowerCase)
            .collect(Collectors.toSet());
        
        return (int) targetSkills.stream()
            .map(String::toLowerCase)
            .filter(candidateSkills::contains)
            .count();
    }

    /**
     * Filter candidates by minimum score
     */
    public List<Candidate> filterByMinimumScore(List<Candidate> candidates, double minimumScore) {
        return candidates.stream()
            .filter(candidate -> candidate.getTotalScore() >= minimumScore)
            .collect(Collectors.toList());
    }

    /**
     * Update scoring configuration
     */
    public void updateConfig(ScoringConfig newConfig) {
        this.config = newConfig;
    }

    /**
     * Get current configuration
     */
    public ScoringConfig getConfig() {
        return config;
    }
}
