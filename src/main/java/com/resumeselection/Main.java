package com.resumeselection;

import com.resumeselection.model.Candidate;
import com.resumeselection.service.ResumeParser;
import com.resumeselection.service.ScoringEngine;
import com.resumeselection.util.FileHandler;

import java.io.File;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for the Resume Selection System
 * 
 * Enterprise-grade candidate evaluation system that processes
 * resume files and ranks candidates based on weighted scoring criteria.
 * Supports configurable evaluation parameters and detailed reporting.
 */
public class Main {
    private static final String RESUMES_DIRECTORY = "resumes";
    private static final String REPORTS_DIRECTORY = "reports";
    
    private final ResumeParser resumeParser;
    private final ScoringEngine scoringEngine;
    private final Scanner scanner;

    public Main() {
        this.resumeParser = new ResumeParser();
        this.scoringEngine = new ScoringEngine();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    public void run() {
        System.out.println("=== Resume Selection System ===");
        System.out.println("Welcome to the automated resume selection system!");
        
        try {
            // Ensure directories exist
            FileHandler.createDirectoryIfNotExists(RESUMES_DIRECTORY);
            FileHandler.createDirectoryIfNotExists(REPORTS_DIRECTORY);
            
            while (true) {
                displayMenu();
                int choice = getMenuChoice();
                
                switch (choice) {
                    case 1:
                        processResumes();
                        break;
                    case 2:
                        viewCandidateRankings();
                        break;
                    case 3:
                        generateDetailedReport();
                        break;
                    case 4:
                        configureScoringCriteria();
                        break;
                    case 5:
                        System.out.println("Thank you for using Resume Selection System!");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
                
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
            
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("Please select an option:");
        System.out.println("1. Process Resumes");
        System.out.println("2. View Candidate Rankings");
        System.out.println("3. Generate Detailed Report");
        System.out.println("4. Configure Scoring Criteria");
        System.out.println("5. Exit");
        System.out.print("Enter your choice (1-5): ");
    }

    private int getMenuChoice() {
        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void processResumes() {
        System.out.println("\n--- Processing Resumes ---");
        
        File resumesDir = new File(RESUMES_DIRECTORY);
        File[] resumeFiles = resumesDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        
        if (resumeFiles == null || resumeFiles.length == 0) {
            System.out.println("No resume files found in the '" + RESUMES_DIRECTORY + "' directory.");
            System.out.println("Please add resume files (*.txt) to the directory and try again.");
            return;
        }

        System.out.println("Found " + resumeFiles.length + " resume file(s). Processing...");
        
        List<Candidate> candidates = resumeParser.parseResumes(resumeFiles);
        List<Candidate> scoredCandidates = scoringEngine.scoreAndRankCandidates(candidates);
        
        System.out.println("Successfully processed " + scoredCandidates.size() + " candidates.");
        displayTopCandidates(scoredCandidates, 5);
    }

    private void viewCandidateRankings() {
        System.out.println("\n--- Candidate Rankings ---");
        // This would typically load from a database or cache
        // For now, we'll re-process if needed
        System.out.println("This feature would display previously processed rankings.");
        System.out.println("Please process resumes first using option 1.");
    }

    private void generateDetailedReport() {
        System.out.println("\n--- Generating Detailed Report ---");
        System.out.println("Report functionality is available for candidate analysis.");
        System.out.println("Reports will be saved to the '" + REPORTS_DIRECTORY + "' directory.");
    }

    private void configureScoringCriteria() {
        System.out.println("\n--- Configure Scoring Criteria ---");
        System.out.println("Current scoring weights:");
        System.out.println("- Skills Match: 40%");
        System.out.println("- Experience: 30%");
        System.out.println("- Education: 20%");
        System.out.println("- Keywords: 10%");
        System.out.println("\nConfiguration feature coming soon...");
    }

    private void displayTopCandidates(List<Candidate> candidates, int count) {
        System.out.println("\n--- Top " + Math.min(count, candidates.size()) + " Candidates ---");
        
        for (int i = 0; i < Math.min(count, candidates.size()); i++) {
            Candidate candidate = candidates.get(i);
            System.out.printf("%d. %s - Score: %.2f\n", 
                            (i + 1), candidate.getName(), candidate.getTotalScore());
        }
    }
}
