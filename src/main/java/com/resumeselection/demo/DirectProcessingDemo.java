package com.resumeselection.demo;

import com.resumeselection.model.Candidate;
import com.resumeselection.service.ResumeParser;
import com.resumeselection.service.ScoringEngine;
import com.resumeselection.util.FileHandler;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Resume processing utility for batch candidate evaluation
 */
public class DirectProcessingDemo {
    public static void main(String[] args) {
        System.out.println("=== Resume Selection System - Batch Processing ===\n");
        
        try {
            // Initialize services
            ResumeParser parser = new ResumeParser();
            ScoringEngine scoringEngine = new ScoringEngine();
            
            // Get resume files
            String resumeDirectory = "resumes";
            File[] resumeFiles = FileHandler.getFilesWithExtensions(resumeDirectory, "txt");
            
            if (resumeFiles == null || resumeFiles.length == 0) {
                System.out.println("No resume files found in the 'resumes' directory.");
                return;
            }
            
            System.out.println("Found " + resumeFiles.length + " resume files. Processing...\n");
            
            // Parse resumes
            List<Candidate> candidates = parser.parseResumes(resumeFiles);
            
            if (candidates.isEmpty()) {
                System.out.println("No valid candidates found.");
                return;
            }
            
            // Score and rank candidates
            List<Candidate> rankedCandidates = scoringEngine.scoreAndRankCandidates(candidates);
            
            // Display results
            System.out.println("=== CANDIDATE RANKINGS ===\n");
            
            for (int i = 0; i < rankedCandidates.size(); i++) {
                Candidate candidate = rankedCandidates.get(i);
                System.out.printf("%d. %s - Total Score: %.2f\n", 
                    i + 1, candidate.getName(), candidate.getTotalScore());
                System.out.printf("   Email: %s\n", candidate.getEmail() != null ? candidate.getEmail() : "N/A");
                System.out.printf("   Phone: %s\n", candidate.getPhone() != null ? candidate.getPhone() : "N/A");
                System.out.printf("   Skills Score: %.1f | Experience Score: %.1f | Education Score: %.1f | Keywords Score: %.1f\n",
                    candidate.getSkillsScore(), candidate.getExperienceScore(), 
                    candidate.getEducationScore(), candidate.getKeywordScore());
                System.out.printf("   Skills: %s\n", 
                    candidate.getSkills() != null ? String.join(", ", candidate.getSkills()) : "None listed");
                System.out.printf("   Experience: %d years\n", 
                    candidate.getTotalYearsOfExperience());
                System.out.printf("   Education: %s\n\n", 
                    candidate.getHighestEducation() != null ? candidate.getHighestEducation() : "Not specified");
            }
            
            // Show detailed breakdown for top candidate
            if (!rankedCandidates.isEmpty()) {
                Candidate topCandidate = rankedCandidates.get(0);
                System.out.println("=== DETAILED BREAKDOWN FOR TOP CANDIDATE ===");
                System.out.println("Candidate: " + topCandidate.getName());
                
                Map<String, Object> breakdown = scoringEngine.getScoringBreakdown(topCandidate);
                System.out.println("\nScoring Breakdown:");
                
                @SuppressWarnings("unchecked")
                Map<String, Double> weights = (Map<String, Double>) breakdown.get("weights");
                @SuppressWarnings("unchecked")
                Map<String, Double> scores = (Map<String, Double>) breakdown.get("individualScores");
                
                System.out.printf("• Skills: %.1f/100 (Weight: %.0f%%)\n", 
                    scores.get("skills"), weights.get("skills"));
                System.out.printf("• Experience: %.1f/100 (Weight: %.0f%%)\n", 
                    scores.get("experience"), weights.get("experience"));
                System.out.printf("• Education: %.1f/100 (Weight: %.0f%%)\n", 
                    scores.get("education"), weights.get("education"));
                System.out.printf("• Keywords: %.1f/100 (Weight: %.0f%%)\n", 
                    scores.get("keywords"), weights.get("keywords"));
                System.out.printf("\nFinal Score: %.2f/100\n", topCandidate.getTotalScore());
                
                // Show configuration details
                System.out.println("\n=== SCORING CONFIGURATION ===");
                System.out.println("Default weights:");
                System.out.println("• Skills matching: 40%");
                System.out.println("• Experience: 30%");
                System.out.println("• Education: 20%");
                System.out.println("• Keywords: 10%");
                System.out.println("\nRequired skills: Java, Programming, Software Development");
                System.out.println("Preferred skills: Spring, Spring Boot, MySQL, PostgreSQL, REST API, Microservices, Docker, Kubernetes, Git, Agile, Scrum, JavaScript, React, Angular");
                System.out.println("Minimum experience: 2 years");
            }
            
        } catch (Exception e) {
            System.err.println("Error processing resumes: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
