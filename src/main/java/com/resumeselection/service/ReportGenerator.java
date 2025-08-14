package com.resumeselection.service;

import com.resumeselection.model.Candidate;
import com.resumeselection.util.FileHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Service class for generating comprehensive candidate reports
 * and statistical analysis summaries.
 */
public class ReportGenerator {

    private static final String REPORT_HEADER_TEMPLATE = 
        "================================================================\n" +
        "RESUME SELECTION SYSTEM - %s REPORT\n" +
        "================================================================\n" +
        "Generated on: %s\n" +
        "Total Candidates Processed: %d\n" +
        "================================================================\n";

    private static final String CANDIDATE_SUMMARY_TEMPLATE = 
        "\n" +
        "Rank %d: %s\n" +
        "----------------------------------------\n" +
        "Email: %s\n" +
        "Phone: %s\n" +
        "Total Score: %.2f/100.0\n" +
        "Skills Score: %.2f/100.0 (Weight: %.0f%%)\n" +
        "Experience Score: %.2f/100.0 (Weight: %.0f%%)\n" +
        "Education Score: %.2f/100.0 (Weight: %.0f%%)\n" +
        "Keywords Score: %.2f/100.0 (Weight: %.0f%%)\n" +
        "\n" +
        "Experience: %d years\n" +
        "Highest Education: %s\n" +
        "Skills Count: %d\n" +
        "Skills: %s\n";

    private final ScoringEngine scoringEngine;

    public ReportGenerator() {
        this.scoringEngine = new ScoringEngine();
    }

    public ReportGenerator(ScoringEngine scoringEngine) {
        this.scoringEngine = scoringEngine;
    }

    /**
     * Generate a comprehensive report for all candidates
     */
    public String generateComprehensiveReport(List<Candidate> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return generateEmptyReport();
        }

        StringBuilder report = new StringBuilder();
        
        // Header
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        report.append(String.format(REPORT_HEADER_TEMPLATE, 
            "COMPREHENSIVE", timestamp, candidates.size()));

        // Executive Summary
        report.append(generateExecutiveSummary(candidates));

        // Individual candidate details
        report.append("\nDETAILED CANDIDATE RANKINGS:\n");
        report.append("=" .repeat(66));
        
        ScoringEngine.ScoringConfig config = scoringEngine.getConfig();
        
        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            
            report.append(String.format(CANDIDATE_SUMMARY_TEMPLATE,
                i + 1,
                candidate.getName() != null ? candidate.getName() : "Unknown",
                candidate.getEmail() != null ? candidate.getEmail() : "Not provided",
                candidate.getPhone() != null ? candidate.getPhone() : "Not provided",
                candidate.getTotalScore(),
                candidate.getSkillsScore(),
                config.getSkillsWeight() * 100,
                candidate.getExperienceScore(),
                config.getExperienceWeight() * 100,
                candidate.getEducationScore(),
                config.getEducationWeight() * 100,
                candidate.getKeywordScore(),
                config.getKeywordWeight() * 100,
                candidate.getTotalYearsOfExperience(),
                candidate.getHighestEducation(),
                candidate.getSkills() != null ? candidate.getSkills().size() : 0,
                candidate.getSkills() != null ? String.join(", ", candidate.getSkills()) : "None listed"
            ));
        }

        // Footer with analysis
        report.append(generateReportFooter(candidates));

        return report.toString();
    }

    /**
     * Generate executive summary
     */
    private String generateExecutiveSummary(List<Candidate> candidates) {
        StringBuilder summary = new StringBuilder();
        summary.append("\nEXECUTIVE SUMMARY:\n");
        summary.append("-".repeat(50)).append("\n");

        // Score statistics
        double averageScore = candidates.stream()
            .mapToDouble(Candidate::getTotalScore)
            .average()
            .orElse(0.0);

        double highestScore = candidates.stream()
            .mapToDouble(Candidate::getTotalScore)
            .max()
            .orElse(0.0);

        double lowestScore = candidates.stream()
            .mapToDouble(Candidate::getTotalScore)
            .min()
            .orElse(0.0);

        summary.append(String.format("Average Score: %.2f/100.0\n", averageScore));
        summary.append(String.format("Highest Score: %.2f/100.0\n", highestScore));
        summary.append(String.format("Lowest Score: %.2f/100.0\n", lowestScore));

        // Top performers (top 25% or top 3, whichever is smaller)
        int topPerformersCount = Math.min(3, Math.max(1, candidates.size() / 4));
        summary.append(String.format("\nTop %d Candidates:\n", topPerformersCount));
        
        for (int i = 0; i < topPerformersCount; i++) {
            Candidate candidate = candidates.get(i);
            summary.append(String.format("  %d. %s (%.2f points)\n", 
                i + 1, candidate.getName(), candidate.getTotalScore()));
        }

        // Recommendations
        summary.append("\nRECOMMendations:\n");
        if (averageScore >= 70) {
            summary.append("- Strong candidate pool with high overall scores\n");
        } else if (averageScore >= 50) {
            summary.append("- Moderate candidate pool, consider additional screening\n");
        } else {
            summary.append("- Weak candidate pool, may need to expand search criteria\n");
        }

        if (highestScore >= 80) {
            summary.append("- Excellent top candidates available for immediate consideration\n");
        }

        return summary.toString();
    }

    /**
     * Generate report footer with analysis
     */
    private String generateReportFooter(List<Candidate> candidates) {
        StringBuilder footer = new StringBuilder();
        
        footer.append("\n" + "=".repeat(66));
        footer.append("\nREPORT ANALYSIS:\n");
        footer.append("-".repeat(50)).append("\n");

        // Experience analysis
        double avgExperience = candidates.stream()
            .mapToDouble(Candidate::getTotalYearsOfExperience)
            .average()
            .orElse(0.0);
        
        footer.append(String.format("Average Experience: %.1f years\n", avgExperience));

        // Education analysis
        long bachelorsOrHigher = candidates.stream()
            .filter(c -> c.getHighestEducation().toLowerCase().contains("bachelor") ||
                        c.getHighestEducation().toLowerCase().contains("master") ||
                        c.getHighestEducation().toLowerCase().contains("doctorate"))
            .count();
        
        footer.append(String.format("Candidates with Bachelor's or higher: %d (%.1f%%)\n", 
            bachelorsOrHigher, (bachelorsOrHigher * 100.0) / candidates.size()));

        // Skills analysis
        double avgSkills = candidates.stream()
            .mapToDouble(c -> c.getSkills() != null ? c.getSkills().size() : 0)
            .average()
            .orElse(0.0);
        
        footer.append(String.format("Average Skills per Candidate: %.1f\n", avgSkills));

        footer.append("\n" + "=".repeat(66));
        footer.append("\nEnd of Report\n");

        return footer.toString();
    }

    /**
     * Generate empty report when no candidates
     */
    private String generateEmptyReport() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return String.format(REPORT_HEADER_TEMPLATE, "EMPTY", timestamp, 0) + 
               "\nNo candidates found for processing.\n" +
               "Please ensure resume files are available in the specified directory.\n";
    }

    /**
     * Generate summary report (shorter version)
     */
    public String generateSummaryReport(List<Candidate> candidates, int topN) {
        if (candidates == null || candidates.isEmpty()) {
            return generateEmptyReport();
        }

        StringBuilder report = new StringBuilder();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        report.append(String.format(REPORT_HEADER_TEMPLATE, 
            "SUMMARY", timestamp, candidates.size()));

        report.append(String.format("\nTOP %d CANDIDATES:\n", Math.min(topN, candidates.size())));
        report.append("=" .repeat(50)).append("\n");

        int limit = Math.min(topN, candidates.size());
        for (int i = 0; i < limit; i++) {
            Candidate candidate = candidates.get(i);
            report.append(String.format("%d. %-25s Score: %6.2f  Experience: %2d years\n",
                i + 1,
                candidate.getName() != null ? candidate.getName() : "Unknown",
                candidate.getTotalScore(),
                candidate.getTotalYearsOfExperience()));
        }

        return report.toString();
    }

    /**
     * Generate detailed breakdown report for specific candidate
     */
    public String generateCandidateDetailReport(Candidate candidate) {
        if (candidate == null) {
            return "Error: No candidate data available.\n";
        }

        Map<String, Object> breakdown = scoringEngine.getScoringBreakdown(candidate);
        StringBuilder report = new StringBuilder();

        report.append("DETAILED CANDIDATE ANALYSIS\n");
        report.append("=" .repeat(50)).append("\n");
        report.append(String.format("Candidate: %s\n", candidate.getName()));
        report.append(String.format("Email: %s\n", candidate.getEmail()));
        report.append(String.format("Total Score: %.2f/100.0\n\n", candidate.getTotalScore()));

        report.append("SCORING BREAKDOWN:\n");
        report.append("-".repeat(30)).append("\n");
        
        @SuppressWarnings("unchecked")
        Map<String, Double> scores = (Map<String, Double>) breakdown.get("individualScores");
        @SuppressWarnings("unchecked")
        Map<String, Double> weights = (Map<String, Double>) breakdown.get("weights");

        report.append(String.format("Skills:     %6.2f × %.0f%% = %6.2f\n", 
            scores.get("skills"), weights.get("skills"), 
            scores.get("skills") * weights.get("skills") / 100));
        
        report.append(String.format("Experience: %6.2f × %.0f%% = %6.2f\n", 
            scores.get("experience"), weights.get("experience"), 
            scores.get("experience") * weights.get("experience") / 100));
            
        report.append(String.format("Education:  %6.2f × %.0f%% = %6.2f\n", 
            scores.get("education"), weights.get("education"), 
            scores.get("education") * weights.get("education") / 100));
            
        report.append(String.format("Keywords:   %6.2f × %.0f%% = %6.2f\n", 
            scores.get("keywords"), weights.get("keywords"), 
            scores.get("keywords") * weights.get("keywords") / 100));

        report.append(String.format("%s\nTOTAL:      %6.2f\n", "-".repeat(35), candidate.getTotalScore()));

        return report.toString();
    }

    /**
     * Save report to file
     */
    public void saveReportToFile(String reportContent, String filePath) throws IOException {
        FileHandler.writeContentToFile(filePath, reportContent);
        System.out.println("Report saved to: " + filePath);
    }
}
