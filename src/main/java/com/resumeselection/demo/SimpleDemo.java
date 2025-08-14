package com.resumeselection.demo;

import com.resumeselection.model.Candidate;
import com.resumeselection.model.Education;
import com.resumeselection.model.Experience;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Simple demo version of the Resume Selection System
 * This version doesn't require external dependencies and demonstrates core functionality
 */
public class SimpleDemo {

    public static void main(String[] args) {
        System.out.println("=== Resume Selection System Demo ===");
        System.out.println("This demo showcases the core object model and functionality.\n");

        // Create sample candidates
        List<Candidate> candidates = createSampleCandidates();

        // Display candidates
        System.out.println("Sample Candidates:");
        System.out.println("=" .repeat(50));

        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            System.out.printf("%d. %s\n", (i + 1), candidate.getName());
            System.out.printf("   Email: %s\n", candidate.getEmail());
            System.out.printf("   Phone: %s\n", candidate.getPhone());
            System.out.printf("   Experience: %d years\n", candidate.getTotalYearsOfExperience());
            System.out.printf("   Education: %s\n", candidate.getHighestEducation());
            System.out.printf("   Skills: %s\n", 
                candidate.getSkills() != null ? String.join(", ", candidate.getSkills()) : "None");
            
            if (candidate.getExperiences() != null && !candidate.getExperiences().isEmpty()) {
                System.out.println("   Recent Experience:");
                Experience recentExp = candidate.getExperiences().get(0);
                System.out.printf("   - %s at %s (%s)\n", 
                    recentExp.getPosition(), recentExp.getCompany(), recentExp.getFormattedDuration());
            }
            System.out.println();
        }

        // Demonstrate sorting by experience
        System.out.println("Sorting by experience (descending):");
        System.out.println("=" .repeat(40));
        
        candidates.sort((c1, c2) -> Integer.compare(
            c2.getTotalYearsOfExperience(), c1.getTotalYearsOfExperience()));

        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            System.out.printf("%d. %s - %d years experience\n", 
                (i + 1), candidate.getName(), candidate.getTotalYearsOfExperience());
        }

        System.out.println("\n=== Demo Features Demonstrated ===");
        System.out.println("✓ Object-Oriented Design with encapsulation");
        System.out.println("✓ Builder pattern implementation");
        System.out.println("✓ Enum usage for degree types");
        System.out.println("✓ Date handling with LocalDate");
        System.out.println("✓ Collection operations and sorting");
        System.out.println("✓ Method overloading and polymorphism");
        System.out.println("✓ String formatting and manipulation");
        System.out.println("✓ Lambda expressions and functional interfaces");
        
        System.out.println("\n=== Project Structure Overview ===");
        System.out.println("Model Classes:");
        System.out.println("  - Candidate: Represents job applicants");
        System.out.println("  - Experience: Work history information");
        System.out.println("  - Education: Academic qualifications");
        System.out.println("  - Resume: Document processing details");
        System.out.println("\nService Classes (full version):");
        System.out.println("  - ResumeParser: Extracts data from text files");
        System.out.println("  - ScoringEngine: Ranks candidates by criteria");
        System.out.println("  - ReportGenerator: Creates detailed reports");
        System.out.println("\nUtility Classes (full version):");
        System.out.println("  - ValidationUtils: Input validation methods");
        System.out.println("  - FileHandler: File I/O operations");
        System.out.println("\nThis demonstrates intermediate Java concepts suitable for resume projects!");
    }

    private static List<Candidate> createSampleCandidates() {
        // Candidate 1: Senior Developer
        Candidate john = new Candidate.Builder("John Smith")
            .email("john.smith@example.com")
            .phone("(555) 123-4567")
            .skills(Arrays.asList("Java", "Spring Boot", "MySQL", "Docker", "Kubernetes", "Agile"))
            .build();

        Experience exp1 = new Experience("Tech Corp", "Senior Java Developer", 
            LocalDate.of(2020, 1, 1), LocalDate.of(2023, 12, 31));
        Experience exp2 = new Experience("StartupXYZ", "Software Developer", 
            LocalDate.of(2018, 6, 1), LocalDate.of(2019, 12, 31));
        john.setExperiences(Arrays.asList(exp1, exp2));

        Education johnEd = new Education("Bachelor of Science", "Computer Science", "State University");
        johnEd.setGraduationDate(LocalDate.of(2018, 5, 15));
        johnEd.setGpa(3.7);
        john.setEducations(Arrays.asList(johnEd));

        // Candidate 2: Data Analyst
        Candidate sarah = new Candidate.Builder("Sarah Johnson")
            .email("sarah.johnson@example.com")
            .phone("(555) 987-6543")
            .skills(Arrays.asList("Python", "R", "SQL", "Tableau", "Machine Learning", "Statistics"))
            .build();

        Experience exp3 = new Experience("Analytics Corp", "Senior Data Analyst", 
            LocalDate.of(2021, 3, 1));
        exp3.setCurrentJob(true);
        Experience exp4 = new Experience("Marketing LLC", "Data Analyst", 
            LocalDate.of(2019, 8, 1), LocalDate.of(2021, 2, 28));
        sarah.setExperiences(Arrays.asList(exp3, exp4));

        Education sarahEd1 = new Education("Master of Science", "Statistics", "Analytics University");
        sarahEd1.setGraduationDate(LocalDate.of(2019, 6, 15));
        sarahEd1.setGpa(3.9);
        Education sarahEd2 = new Education("Bachelor of Arts", "Mathematics", "Liberal Arts College");
        sarahEd2.setGraduationDate(LocalDate.of(2017, 5, 20));
        sarah.setEducations(Arrays.asList(sarahEd1, sarahEd2));

        // Candidate 3: Junior Developer
        Candidate alex = new Candidate.Builder("Alex Chen")
            .email("alex.chen@example.com")
            .phone("(555) 456-7890")
            .skills(Arrays.asList("JavaScript", "React", "Node.js", "HTML", "CSS"))
            .build();

        Experience exp5 = new Experience("Web Solutions", "Junior Developer", 
            LocalDate.of(2022, 9, 1));
        exp5.setCurrentJob(true);
        alex.setExperiences(Arrays.asList(exp5));

        Education alexEd = new Education("Bachelor of Science", "Information Technology", "Tech Institute");
        alexEd.setGraduationDate(LocalDate.of(2022, 5, 10));
        alexEd.setGpa(3.4);
        alex.setEducations(Arrays.asList(alexEd));

        return Arrays.asList(john, sarah, alex);
    }
}
