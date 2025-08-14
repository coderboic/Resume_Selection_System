package com.resumeselection.debug;

import com.resumeselection.model.Candidate;
import com.resumeselection.model.Education;
import com.resumeselection.model.Experience;
import com.resumeselection.service.ScoringEngine;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;

public class TestScoring {
    public static void main(String[] args) {
        ScoringEngine engine = new ScoringEngine();
        
        // Test PhD candidate
        Candidate phdCandidate = new Candidate();
        phdCandidate.setName("PhD Candidate");
        
        Education phd = new Education("Doctor of Philosophy", "Computer Science", "Top University");
        phd.setGraduationDate(LocalDate.of(2020, 5, 15));
        phd.setGpa(3.9);
        phdCandidate.setEducations(Arrays.asList(phd));
        
        Candidate scored = engine.scoreCandidate(phdCandidate);
        
        System.out.println("PhD Candidate Education Score: " + scored.getEducationScore());
        System.out.println("Total Score: " + scored.getTotalScore());
        System.out.println("PhD degree type: " + phd.getDegreeType());
        System.out.println("Is STEM field: " + phd.isSTEMField());
        System.out.println("GPA: " + phd.getGpa());
        
        // Test the ranking issue
        Candidate candidate1 = createTestCandidate("High Score");
        candidate1.setSkills(Arrays.asList("Java", "Spring Boot", "MySQL", "Git", "Agile"));
        
        Candidate candidate2 = createTestCandidate("Medium Score");  
        candidate2.setSkills(Arrays.asList("Java", "Spring"));
        
        Candidate candidate3 = createTestCandidate("Low Score");
        candidate3.setSkills(Arrays.asList("HTML", "CSS"));
        
        var candidates = Arrays.asList(candidate1, candidate2, candidate3);
        var ranked = engine.scoreAndRankCandidates(candidates);
        
        System.out.println("\nRanked candidates:");
        for (int i = 0; i < ranked.size(); i++) {
            System.out.println((i + 1) + ". " + ranked.get(i).getName() + " - Score: " + ranked.get(i).getTotalScore());
        }
        
        // Test custom scoring config
        System.out.println("\n--- Testing Custom Scoring Config ---");
        
        Candidate testCandidate1 = createFullTestCandidate();
        Candidate testCandidate2 = createFullTestCandidate(); // Create separate instance
        
        ScoringEngine.ScoringConfig customConfig = new ScoringEngine.ScoringConfig()
            .skillsWeight(0.6)  // Increase skills weight
            .experienceWeight(0.2)
            .educationWeight(0.1)
            .keywordWeight(0.1)
            .requiredSkills(Set.of("java", "spring boot"))
            .preferredSkills(Set.of("mysql", "docker", "kubernetes"))
            .minimumExperience(3);

        ScoringEngine customEngine = new ScoringEngine(customConfig);
        
        Candidate scored1 = engine.scoreCandidate(testCandidate1);
        Candidate scored2 = customEngine.scoreCandidate(testCandidate2);
        
        System.out.println("Default engine - Total: " + scored1.getTotalScore());
        System.out.println("  Skills: " + scored1.getSkillsScore() + " Experience: " + scored1.getExperienceScore() + " Education: " + scored1.getEducationScore() + " Keywords: " + scored1.getKeywordScore());
        
        System.out.println("Custom engine - Total: " + scored2.getTotalScore());
        System.out.println("  Skills: " + scored2.getSkillsScore() + " Experience: " + scored2.getExperienceScore() + " Education: " + scored2.getEducationScore() + " Keywords: " + scored2.getKeywordScore());
        
        System.out.println("Scores are equal: " + (scored1.getTotalScore() == scored2.getTotalScore()));
    }
    
    private static Candidate createTestCandidate(String name) {
        Candidate candidate = new Candidate();
        candidate.setName(name);
        candidate.setEmail(name.toLowerCase().replace(" ", ".") + "@techfirm.com");
        candidate.setPhone("555-1234");
        return candidate;
    }
    
    private static Candidate createFullTestCandidate() {
        Candidate candidate = new Candidate();
        candidate.setName("John Doe");
        candidate.setEmail("john.developer@techfirm.com");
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
}
