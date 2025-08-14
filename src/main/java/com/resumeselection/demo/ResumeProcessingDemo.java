package com.resumeselection.demo;

import com.resumeselection.model.Candidate;
import com.resumeselection.model.Education;
import com.resumeselection.model.Experience;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Enhanced demo that processes actual resume files and demonstrates scoring
 */
public class ResumeProcessingDemo {

    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("\\(?[0-9]{3}\\)?[-\\s]?[0-9]{3}[-\\s]?[0-9]{4}");

    // Technical skills for scoring
    private static final Set<String> TECHNICAL_SKILLS = Set.of(
        "java", "python", "javascript", "react", "spring", "sql", "mysql", "postgresql",
        "mongodb", "docker", "kubernetes", "aws", "azure", "git", "maven", "gradle",
        "microservices", "restapi", "graphql", "junit", "selenium", "jenkins", "ci/cd",
        "agile", "scrum", "linux", "windows", "html", "css", "angular", "vue", "node.js",
        "express", "django", "flask", "hibernate", "kafka", "redis", "elasticsearch",
        "tensorflow", "pytorch", "tableau", "powerbi", "spark", "hadoop", "r", "scala"
    );

    // Scoring weights
    private static final double SKILLS_WEIGHT = 0.4;
    private static final double EXPERIENCE_WEIGHT = 0.3;
    private static final double EDUCATION_WEIGHT = 0.2;
    private static final double KEYWORDS_WEIGHT = 0.1;

    public static void main(String[] args) {
        System.out.println("🔍 RESUME SELECTION SYSTEM - LIVE PROCESSING DEMO");
        System.out.println("=" .repeat(60));
        System.out.println("Processing actual resume files from the 'resumes/' directory...\n");

        try {
            // Process resume files
            List<Candidate> candidates = processResumeFiles();
            
            if (candidates.isEmpty()) {
                System.out.println("❌ No resume files found in the 'resumes/' directory.");
                return;
            }

            System.out.printf("✅ Successfully processed %d candidate resume(s)\n\n", candidates.size());

            // Display detailed candidate analysis
            displayCandidateAnalysis(candidates);

            // Score and rank candidates
            List<Candidate> rankedCandidates = scoreAndRankCandidates(candidates);

            // Display final rankings
            displayFinalRankings(rankedCandidates);

            // Display scoring insights
            displayScoringInsights(rankedCandidates);

        } catch (Exception e) {
            System.err.println("Error processing resumes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<Candidate> processResumeFiles() throws IOException {
        File resumesDir = new File("resumes");
        if (!resumesDir.exists()) {
            return new ArrayList<>();
        }

        File[] resumeFiles = resumesDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        if (resumeFiles == null) {
            return new ArrayList<>();
        }

        List<Candidate> candidates = new ArrayList<>();
        
        for (File file : resumeFiles) {
            System.out.printf("📄 Processing: %s\n", file.getName());
            
            try {
                String content = readFileContent(file);
                Candidate candidate = parseResumeContent(content);
                
                if (candidate != null) {
                    candidates.add(candidate);
                    System.out.printf("   ✓ Extracted candidate: %s\n", candidate.getName());
                } else {
                    System.out.printf("   ⚠️  Could not parse candidate information\n");
                }
            } catch (IOException e) {
                System.out.printf("   ❌ Error reading file: %s\n", e.getMessage());
            }
            
            System.out.println();
        }

        return candidates;
    }

    private static String readFileContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private static Candidate parseResumeContent(String content) {
        try {
            // Extract basic information
            String name = extractName(content);
            String email = extractEmail(content);
            String phone = extractPhone(content);

            if (name == null) return null;

            Candidate candidate = new Candidate.Builder(name)
                .email(email)
                .phone(phone)
                .build();

            // Extract skills
            candidate.setSkills(extractSkills(content));

            // Extract experience (simplified)
            candidate.setExperiences(extractExperience(content));

            // Extract education
            candidate.setEducations(extractEducation(content));

            return candidate;

        } catch (Exception e) {
            System.err.println("Error parsing resume content: " + e.getMessage());
            return null;
        }
    }

    private static String extractName(String content) {
        String[] lines = content.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty() && !containsEmail(line) && !containsPhone(line) && 
                line.split("\\s+").length <= 4 && line.length() < 50 && 
                line.matches("[a-zA-Z\\s'-]+")) {
                return line;
            }
        }
        return null;
    }

    private static String extractEmail(String content) {
        Matcher matcher = EMAIL_PATTERN.matcher(content);
        return matcher.find() ? matcher.group() : null;
    }

    private static String extractPhone(String content) {
        Matcher matcher = PHONE_PATTERN.matcher(content);
        return matcher.find() ? matcher.group() : null;
    }

    private static List<String> extractSkills(String content) {
        Set<String> foundSkills = new HashSet<>();
        String contentLower = content.toLowerCase();
        
        for (String skill : TECHNICAL_SKILLS) {
            if (contentLower.contains(skill.toLowerCase())) {
                foundSkills.add(skill);
            }
        }
        
        return new ArrayList<>(foundSkills);
    }

    private static List<Experience> extractExperience(String content) {
        List<Experience> experiences = new ArrayList<>();
        
        // Simple experience extraction based on common patterns
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.contains(" - ") && (line.toLowerCase().contains("engineer") || 
                line.toLowerCase().contains("developer") || 
                line.toLowerCase().contains("manager") ||
                line.toLowerCase().contains("analyst") ||
                line.toLowerCase().contains("scientist"))) {
                
                String[] parts = line.split(" - ");
                if (parts.length >= 2) {
                    String position = parts[0].trim();
                    String company = parts[1].trim();
                    
                    // Extract year range if present
                    LocalDate startDate = LocalDate.now().minusYears(3);
                    LocalDate endDate = null;
                    
                    if (company.contains("Present") || company.contains("Current")) {
                        endDate = null; // Current job
                    } else {
                        endDate = LocalDate.now().minusYears(1);
                    }
                    
                    Experience exp = new Experience(company, position, startDate, endDate);
                    if (endDate == null) {
                        exp.setCurrentJob(true);
                    }
                    experiences.add(exp);
                }
            }
        }
        
        return experiences;
    }

    private static List<Education> extractEducation(String content) {
        List<Education> educations = new ArrayList<>();
        
        String[] lines = content.split("\n");
        for (String line : lines) {
            String lineLower = line.toLowerCase();
            if (lineLower.contains("bachelor") || lineLower.contains("master") ||
                lineLower.contains("phd") || lineLower.contains("doctorate") ||
                lineLower.contains("university") || lineLower.contains("college")) {
                
                String degree = "Unknown Degree";
                String field = null;
                String institution = "Unknown Institution";
                
                if (lineLower.contains("master")) {
                    degree = "Master's Degree";
                } else if (lineLower.contains("bachelor")) {
                    degree = "Bachelor's Degree";
                } else if (lineLower.contains("phd") || lineLower.contains("doctorate")) {
                    degree = "Doctorate";
                }
                
                // Extract field if present
                if (lineLower.contains("computer science")) {
                    field = "Computer Science";
                } else if (lineLower.contains("data science")) {
                    field = "Data Science";
                } else if (lineLower.contains("engineering")) {
                    field = "Engineering";
                } else if (lineLower.contains("business")) {
                    field = "Business";
                }
                
                Education education = new Education(degree, field, institution);
                educations.add(education);
            }
        }
        
        return educations;
    }

    private static void displayCandidateAnalysis(List<Candidate> candidates) {
        System.out.println("📊 DETAILED CANDIDATE ANALYSIS");
        System.out.println("=" .repeat(50));
        
        for (Candidate candidate : candidates) {
            System.out.printf("👤 %s\n", candidate.getName());
            System.out.printf("   📧 Email: %s\n", candidate.getEmail());
            System.out.printf("   📞 Phone: %s\n", candidate.getPhone());
            System.out.printf("   💼 Experience: %d position(s) identified\n", 
                candidate.getExperiences() != null ? candidate.getExperiences().size() : 0);
            System.out.printf("   🎓 Education: %s\n", candidate.getHighestEducation());
            System.out.printf("   🛠️  Skills: %d technical skills identified\n", 
                candidate.getSkills() != null ? candidate.getSkills().size() : 0);
            
            if (candidate.getSkills() != null && !candidate.getSkills().isEmpty()) {
                System.out.printf("      Skills: %s\n", 
                    candidate.getSkills().stream()
                        .limit(8)
                        .collect(Collectors.joining(", ")));
            }
            System.out.println();
        }
    }

    private static List<Candidate> scoreAndRankCandidates(List<Candidate> candidates) {
        System.out.println("🎯 SCORING AND RANKING CANDIDATES");
        System.out.println("=" .repeat(50));
        System.out.println("Scoring Weights:");
        System.out.printf("  📊 Skills: %.0f%%\n", SKILLS_WEIGHT * 100);
        System.out.printf("  💼 Experience: %.0f%%\n", EXPERIENCE_WEIGHT * 100);
        System.out.printf("  🎓 Education: %.0f%%\n", EDUCATION_WEIGHT * 100);
        System.out.printf("  🔍 Keywords: %.0f%%\n", KEYWORDS_WEIGHT * 100);
        System.out.println();

        for (Candidate candidate : candidates) {
            double skillsScore = calculateSkillsScore(candidate);
            double experienceScore = calculateExperienceScore(candidate);
            double educationScore = calculateEducationScore(candidate);
            double keywordsScore = calculateKeywordsScore(candidate);
            
            double totalScore = (skillsScore * SKILLS_WEIGHT) +
                               (experienceScore * EXPERIENCE_WEIGHT) +
                               (educationScore * EDUCATION_WEIGHT) +
                               (keywordsScore * KEYWORDS_WEIGHT);

            candidate.setSkillsScore(skillsScore);
            candidate.setExperienceScore(experienceScore);
            candidate.setEducationScore(educationScore);
            candidate.setKeywordScore(keywordsScore);
            candidate.setTotalScore(totalScore);

            System.out.printf("📋 %s - Scoring Breakdown:\n", candidate.getName());
            System.out.printf("   Skills: %.1f/100 (%.1f weighted points)\n", 
                skillsScore, skillsScore * SKILLS_WEIGHT);
            System.out.printf("   Experience: %.1f/100 (%.1f weighted points)\n", 
                experienceScore, experienceScore * EXPERIENCE_WEIGHT);
            System.out.printf("   Education: %.1f/100 (%.1f weighted points)\n", 
                educationScore, educationScore * EDUCATION_WEIGHT);
            System.out.printf("   Keywords: %.1f/100 (%.1f weighted points)\n", 
                keywordsScore, keywordsScore * KEYWORDS_WEIGHT);
            System.out.printf("   🏆 TOTAL SCORE: %.2f/100\n", totalScore);
            System.out.println();
        }

        // Sort by total score (descending)
        candidates.sort((c1, c2) -> Double.compare(c2.getTotalScore(), c1.getTotalScore()));
        return candidates;
    }

    private static double calculateSkillsScore(Candidate candidate) {
        if (candidate.getSkills() == null || candidate.getSkills().isEmpty()) {
            return 0.0;
        }
        
        int skillCount = candidate.getSkills().size();
        // Score based on number of relevant technical skills
        // 0-5 skills: 0-40 points, 6-10 skills: 41-70 points, 11+ skills: 71-100 points
        if (skillCount <= 5) {
            return skillCount * 8.0; // 8 points per skill up to 40
        } else if (skillCount <= 10) {
            return 40 + ((skillCount - 5) * 6.0); // Additional 6 points per skill
        } else {
            return 70 + Math.min((skillCount - 10) * 3.0, 30); // Additional 3 points per skill, max 100
        }
    }

    private static double calculateExperienceScore(Candidate candidate) {
        if (candidate.getExperiences() == null || candidate.getExperiences().isEmpty()) {
            return 20.0; // Minimum score for candidates without clear experience data
        }
        
        int positionCount = candidate.getExperiences().size();
        double score = positionCount * 20.0; // 20 points per position
        
        // Bonus for senior positions
        long seniorPositions = candidate.getExperiences().stream()
            .filter(exp -> exp.getPosition() != null && 
                          (exp.getPosition().toLowerCase().contains("senior") ||
                           exp.getPosition().toLowerCase().contains("lead") ||
                           exp.getPosition().toLowerCase().contains("principal")))
            .count();
        
        score += seniorPositions * 15; // 15 bonus points per senior position
        
        return Math.min(score, 100.0);
    }

    private static double calculateEducationScore(Candidate candidate) {
        if (candidate.getEducations() == null || candidate.getEducations().isEmpty()) {
            return 40.0; // Base score for candidates without clear education data
        }
        
        double maxScore = 0.0;
        for (Education education : candidate.getEducations()) {
            double score = 50.0; // Base score
            
            if (education.getDegree() != null) {
                String degree = education.getDegree().toLowerCase();
                if (degree.contains("doctorate") || degree.contains("phd")) {
                    score = 100.0;
                } else if (degree.contains("master")) {
                    score = 85.0;
                } else if (degree.contains("bachelor")) {
                    score = 70.0;
                }
            }
            
            // STEM bonus
            if (education.getField() != null) {
                String field = education.getField().toLowerCase();
                if (field.contains("computer") || field.contains("engineering") ||
                    field.contains("science") || field.contains("data")) {
                    score += 10;
                }
            }
            
            maxScore = Math.max(maxScore, score);
        }
        
        return Math.min(maxScore, 100.0);
    }

    private static double calculateKeywordsScore(Candidate candidate) {
        // Simple keyword scoring based on skills count
        if (candidate.getSkills() == null) {
            return 0.0;
        }
        return Math.min(candidate.getSkills().size() * 5.0, 100.0);
    }

    private static void displayFinalRankings(List<Candidate> rankedCandidates) {
        System.out.println("🏆 FINAL CANDIDATE RANKINGS");
        System.out.println("=" .repeat(50));
        
        for (int i = 0; i < rankedCandidates.size(); i++) {
            Candidate candidate = rankedCandidates.get(i);
            String medal = i == 0 ? "🥇" : i == 1 ? "🥈" : i == 2 ? "🥉" : "🏅";
            
            System.out.printf("%s Rank #%d: %s\n", medal, i + 1, candidate.getName());
            System.out.printf("   Total Score: %.2f/100\n", candidate.getTotalScore());
            System.out.printf("   Skills: %d | Experience: %d positions | Education: %s\n",
                candidate.getSkills() != null ? candidate.getSkills().size() : 0,
                candidate.getExperiences() != null ? candidate.getExperiences().size() : 0,
                candidate.getHighestEducation());
            System.out.printf("   Contact: %s\n", candidate.getEmail());
            System.out.println();
        }
    }

    private static void displayScoringInsights(List<Candidate> candidates) {
        System.out.println("💡 SCORING INSIGHTS & RECOMMENDATIONS");
        System.out.println("=" .repeat(50));
        
        double averageScore = candidates.stream()
            .mapToDouble(Candidate::getTotalScore)
            .average()
            .orElse(0.0);
            
        System.out.printf("📈 Average Score: %.2f/100\n", averageScore);
        System.out.printf("🎯 Highest Score: %.2f/100 (%s)\n", 
            candidates.get(0).getTotalScore(), candidates.get(0).getName());
        
        // Count candidates by score ranges
        long highPerformers = candidates.stream()
            .filter(c -> c.getTotalScore() >= 75)
            .count();
        long mediumPerformers = candidates.stream()
            .filter(c -> c.getTotalScore() >= 50 && c.getTotalScore() < 75)
            .count();
        long lowPerformers = candidates.stream()
            .filter(c -> c.getTotalScore() < 50)
            .count();
            
        System.out.println("\n📊 Score Distribution:");
        System.out.printf("   High Performers (75+): %d candidates\n", highPerformers);
        System.out.printf("   Medium Performers (50-74): %d candidates\n", mediumPerformers);
        System.out.printf("   Developing Candidates (<50): %d candidates\n", lowPerformers);
        
        System.out.println("\n🎯 Recommendations:");
        if (highPerformers >= 2) {
            System.out.println("   ✅ Strong candidate pool - proceed with top performers");
        } else if (mediumPerformers >= 2) {
            System.out.println("   ⚠️  Moderate pool - consider additional screening for medium performers");
        } else {
            System.out.println("   🔍 Weak pool - may need to expand search criteria or sourcing");
        }
        
        System.out.println("\n🚀 Demo completed! This showcases:");
        System.out.println("   • Real resume file parsing and data extraction");
        System.out.println("   • Multi-criteria scoring algorithm with weighted components");
        System.out.println("   • Automated ranking and candidate comparison");
        System.out.println("   • Detailed analytics and business insights");
        System.out.println("   • Professional Java code structure and practices");
    }

    private static boolean containsEmail(String text) {
        return EMAIL_PATTERN.matcher(text).find();
    }

    private static boolean containsPhone(String text) {
        return PHONE_PATTERN.matcher(text).find();
    }
}
