package com.resumeselection.service;

import com.resumeselection.exception.ResumeProcessingException;
import com.resumeselection.model.Candidate;
import com.resumeselection.model.Education;
import com.resumeselection.model.Experience;
import com.resumeselection.model.Resume;
import com.resumeselection.util.ValidationUtils;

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
 * Service class for parsing resume files and extracting candidate information
 * 
 * This class demonstrates:
 * - Regular expressions for text parsing
 * - File I/O operations
 * - Stream API usage
 * - Exception handling
 * - Strategy pattern for different parsing strategies
 */
public class ResumeParser {
    
    // Regular expression patterns for parsing
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("(\\+?1?[-\\s]?)?\\(?[0-9]{3}\\)?[-\\s]?[0-9]{3}[-\\s]?[0-9]{4}");
    
    private static final Pattern YEAR_PATTERN = 
        Pattern.compile("\\b(19|20)\\d{2}\\b");

    // Skill keywords for identification
    private static final Set<String> TECHNICAL_SKILLS = Set.of(
        "java", "python", "javascript", "react", "spring", "sql", "mysql", "postgresql",
        "mongodb", "docker", "kubernetes", "aws", "azure", "git", "maven", "gradle",
        "microservices", "restapi", "graphql", "junit", "selenium", "jenkins", "ci/cd",
        "agile", "scrum", "linux", "windows", "html", "css", "angular", "vue", "node.js",
        "express", "django", "flask", "hibernate", "kafka", "redis", "elasticsearch"
    );

    private static final Set<String> SOFT_SKILLS = Set.of(
        "communication", "leadership", "teamwork", "problem-solving", "analytical",
        "project management", "time management", "adaptability", "creativity",
        "collaboration", "presentation", "negotiation", "mentoring"
    );

    /**
     * Parse multiple resume files
     */
    public List<Candidate> parseResumes(File[] resumeFiles) {
        List<Candidate> candidates = new ArrayList<>();
        
        for (File file : resumeFiles) {
            try {
                Resume resume = parseResumeFile(file);
                if (resume.isProcessingSuccessful() && resume.getCandidate() != null) {
                    candidates.add(resume.getCandidate());
                }
            } catch (ResumeProcessingException e) {
                System.err.println("Error processing resume " + file.getName() + ": " + e.getMessage());
            }
        }
        
        return candidates;
    }

    /**
     * Parse a single resume file
     */
    public Resume parseResumeFile(File file) throws ResumeProcessingException {
        Resume resume = new Resume(file.getName(), file.getAbsolutePath());
        
        try {
            String content = readFileContent(file);
            resume.setOriginalContent(content);
            
            Candidate candidate = parseCandidate(content, file.getName());
            resume.setCandidate(candidate);
            resume.setExtractedKeywords(extractKeywords(content));
            resume.setSummary(generateSummary(candidate));
            resume.markProcessingSuccessful();
            
        } catch (Exception e) {
            resume.markProcessingFailed("Failed to parse resume: " + e.getMessage());
            throw new ResumeProcessingException("Error parsing resume " + file.getName(), e);
        }
        
        return resume;
    }

    /**
     * Read file content
     */
    private String readFileContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * Parse candidate information from resume content
     */
    private Candidate parseCandidate(String content, String fileName) {
        Candidate candidate = new Candidate();
        
        // Extract basic information
        candidate.setName(extractName(content, fileName));
        candidate.setEmail(extractEmail(content));
        candidate.setPhone(extractPhone(content));
        candidate.setAddress(extractAddress(content));
        
        // Extract skills
        candidate.setSkills(extractSkills(content));
        
        // Extract experience
        candidate.setExperiences(extractExperiences(content));
        
        // Extract education
        candidate.setEducations(extractEducations(content));
        
        return candidate;
    }

    /**
     * Extract candidate name
     */
    private String extractName(String content, String fileName) {
        String[] lines = content.split("\n");
        
        // First try to find name in the first few lines
        for (int i = 0; i < Math.min(3, lines.length); i++) {
            String line = lines[i].trim();
            if (!line.isEmpty() && !containsEmail(line) && !containsPhone(line) && 
                line.split("\\s+").length <= 4 && line.length() < 50) {
                return line;
            }
        }
        
        // Fallback to filename
        return fileName.replaceAll("\\.[^.]+$", "").replaceAll("[_-]", " ");
    }

    /**
     * Extract email address
     */
    private String extractEmail(String content) {
        Matcher matcher = EMAIL_PATTERN.matcher(content);
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * Extract phone number
     */
    private String extractPhone(String content) {
        Matcher matcher = PHONE_PATTERN.matcher(content);
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * Extract address (simplified implementation)
     */
    private String extractAddress(String content) {
        String[] lines = content.split("\n");
        
        for (String line : lines) {
            line = line.trim();
            if (line.toLowerCase().contains("address") || 
                line.toLowerCase().matches(".*\\d+\\s+\\w+\\s+(street|st|avenue|ave|road|rd|lane|ln).*")) {
                return line;
            }
        }
        
        return null;
    }

    /**
     * Extract skills from content
     */
    private List<String> extractSkills(String content) {
        Set<String> foundSkills = new HashSet<>();
        String contentLower = content.toLowerCase();
        
        // Look for technical skills
        for (String skill : TECHNICAL_SKILLS) {
            if (contentLower.contains(skill.toLowerCase())) {
                foundSkills.add(skill);
            }
        }
        
        // Look for soft skills
        for (String skill : SOFT_SKILLS) {
            if (contentLower.contains(skill.toLowerCase())) {
                foundSkills.add(skill);
            }
        }
        
        return new ArrayList<>(foundSkills);
    }

    /**
     * Extract work experiences
     */
    private List<Experience> extractExperiences(String content) {
        List<Experience> experiences = new ArrayList<>();
        String[] sections = content.split("(?i)(experience|work history|employment|professional experience)");
        
        if (sections.length > 1) {
            String experienceSection = sections[1];
            String[] lines = experienceSection.split("\n");
            
            Experience currentExp = null;
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // Look for job titles and companies
                if (looksLikeJobTitle(line)) {
                    if (currentExp != null) {
                        experiences.add(currentExp);
                    }
                    currentExp = parseExperienceLine(line);
                } else if (currentExp != null && line.length() > 20) {
                    // Add as description
                    currentExp.setDescription(line);
                }
            }
            
            if (currentExp != null) {
                experiences.add(currentExp);
            }
        }
        
        return experiences;
    }

    /**
     * Extract education information
     */
    private List<Education> extractEducations(String content) {
        List<Education> educations = new ArrayList<>();
        String[] sections = content.split("(?i)(education|academic|qualification)");
        
        if (sections.length > 1) {
            String educationSection = sections[1];
            String[] lines = educationSection.split("\n");
            
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                if (looksLikeEducation(line)) {
                    Education education = parseEducationLine(line);
                    if (education != null) {
                        educations.add(education);
                    }
                }
            }
        }
        
        return educations;
    }

    /**
     * Check if line looks like a job title
     */
    private boolean looksLikeJobTitle(String line) {
        String lineLower = line.toLowerCase();
        return lineLower.contains("developer") || lineLower.contains("engineer") ||
               lineLower.contains("manager") || lineLower.contains("analyst") ||
               lineLower.contains("consultant") || lineLower.contains("specialist") ||
               lineLower.contains("coordinator") || lineLower.contains("lead");
    }

    /**
     * Parse experience line
     */
    private Experience parseExperienceLine(String line) {
        // Simple parsing - in reality, this would be more sophisticated
        String[] parts = line.split("-|\\||@");
        
        if (parts.length >= 2) {
            String position = parts[0].trim();
            String company = parts[1].trim();
            
            Experience exp = new Experience(company, position, LocalDate.now().minusYears(2));
            
            // Look for dates
            Matcher yearMatcher = YEAR_PATTERN.matcher(line);
            if (yearMatcher.find()) {
                int year = Integer.parseInt(yearMatcher.group());
                exp.setStartDate(LocalDate.of(year, 1, 1));
            }
            
            return exp;
        }
        
        return new Experience("Unknown Company", line, LocalDate.now().minusYears(1));
    }

    /**
     * Check if line looks like education
     */
    private boolean looksLikeEducation(String line) {
        String lineLower = line.toLowerCase();
        return lineLower.contains("bachelor") || lineLower.contains("master") ||
               lineLower.contains("phd") || lineLower.contains("degree") ||
               lineLower.contains("university") || lineLower.contains("college") ||
               lineLower.contains("institute");
    }

    /**
     * Parse education line
     */
    private Education parseEducationLine(String line) {
        // Simple parsing
        String[] parts = line.split("-|,|\\||@");
        
        if (parts.length >= 2) {
            String degree = parts[0].trim();
            String institution = parts[1].trim();
            
            // Extract field if present
            String field = null;
            if (parts.length >= 3) {
                field = parts[2].trim();
            }
            
            Education education = new Education(degree, field, institution);
            
            // Look for graduation year
            Matcher yearMatcher = YEAR_PATTERN.matcher(line);
            if (yearMatcher.find()) {
                int year = Integer.parseInt(yearMatcher.group());
                education.setGraduationDate(LocalDate.of(year, 6, 1));
            }
            
            return education;
        }
        
        return null;
    }

    /**
     * Extract keywords from content
     */
    private List<String> extractKeywords(String content) {
        // Simple keyword extraction
        return Arrays.stream(content.toLowerCase().split("\\s+"))
                .filter(word -> word.length() > 3)
                .filter(ValidationUtils::isValidKeyword)
                .collect(Collectors.toList());
    }

    /**
     * Generate summary for candidate
     */
    private String generateSummary(Candidate candidate) {
        StringBuilder summary = new StringBuilder();
        
        summary.append("Candidate: ").append(candidate.getName()).append("\n");
        summary.append("Skills: ").append(candidate.getSkills().size()).append(" identified\n");
        summary.append("Experience: ").append(candidate.getTotalYearsOfExperience()).append(" years\n");
        summary.append("Education: ").append(candidate.getHighestEducation()).append("\n");
        
        return summary.toString();
    }

    // Helper methods
    private boolean containsEmail(String text) {
        return EMAIL_PATTERN.matcher(text).find();
    }

    private boolean containsPhone(String text) {
        return PHONE_PATTERN.matcher(text).find();
    }
}
