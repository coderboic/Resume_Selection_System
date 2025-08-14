package com.resumeselection.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a job candidate with their resume information.
 * 
 * Supports object composition with Education and Experience objects,
 * implements Comparable for sorting, and provides proper equals/hashCode.
 */
public class Candidate implements Comparable<Candidate> {
    private String name;
    private String email;
    private String phone;
    private String address;
    private List<String> skills;
    private List<Experience> experiences;
    private List<Education> educations;
    private double totalScore;
    private double skillsScore;
    private double experienceScore;
    private double educationScore;
    private double keywordScore;

    // Default constructor
    public Candidate() {
        this.totalScore = 0.0;
    }

    // Constructor with basic information
    public Candidate(String name, String email, String phone) {
        this();
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<Experience> getExperiences() {
        return experiences;
    }

    public void setExperiences(List<Experience> experiences) {
        this.experiences = experiences;
    }

    public List<Education> getEducations() {
        return educations;
    }

    public void setEducations(List<Education> educations) {
        this.educations = educations;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public double getSkillsScore() {
        return skillsScore;
    }

    public void setSkillsScore(double skillsScore) {
        this.skillsScore = skillsScore;
    }

    public double getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(double experienceScore) {
        this.experienceScore = experienceScore;
    }

    public double getEducationScore() {
        return educationScore;
    }

    public void setEducationScore(double educationScore) {
        this.educationScore = educationScore;
    }

    public double getKeywordScore() {
        return keywordScore;
    }

    public void setKeywordScore(double keywordScore) {
        this.keywordScore = keywordScore;
    }

    /**
     * Calculate total years of experience
     */
    public int getTotalYearsOfExperience() {
        if (experiences == null) {
            return 0;
        }
        return experiences.stream()
                .mapToInt(Experience::getDurationInYears)
                .sum();
    }

    /**
     * Get the highest education level
     */
    public String getHighestEducation() {
        if (educations == null || educations.isEmpty()) {
            return "Not specified";
        }
        
        return educations.stream()
                .map(Education::getDegree)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("Not specified");
    }

    /**
     * Compare candidates by total score (descending order)
     */
    @Override
    public int compareTo(Candidate other) {
        return Double.compare(other.totalScore, this.totalScore);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Candidate candidate = (Candidate) obj;
        return Objects.equals(name, candidate.name) &&
               Objects.equals(email, candidate.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, email);
    }

    @Override
    public String toString() {
        return String.format("Candidate{name='%s', email='%s', totalScore=%.2f, experience=%d years}", 
                           name, email, totalScore, getTotalYearsOfExperience());
    }

    /**
     * Builder pattern implementation for easy object creation
     */
    public static class Builder {
        private final Candidate candidate;

        public Builder(String name) {
            candidate = new Candidate();
            candidate.name = name;
        }

        public Builder email(String email) {
            candidate.email = email;
            return this;
        }

        public Builder phone(String phone) {
            candidate.phone = phone;
            return this;
        }

        public Builder address(String address) {
            candidate.address = address;
            return this;
        }

        public Builder skills(List<String> skills) {
            candidate.skills = skills;
            return this;
        }

        public Builder experiences(List<Experience> experiences) {
            candidate.experiences = experiences;
            return this;
        }

        public Builder educations(List<Education> educations) {
            candidate.educations = educations;
            return this;
        }

        public Candidate build() {
            return candidate;
        }
    }
}
