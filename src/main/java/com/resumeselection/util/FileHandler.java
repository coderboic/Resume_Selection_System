package com.resumeselection.util;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class for file operations
 * 
 * This class demonstrates:
 * - File I/O operations
 * - Directory management
 * - Use of Java NIO and Apache Commons IO
 * - Error handling for file operations
 */
public final class FileHandler {

    // Private constructor to prevent instantiation
    private FileHandler() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Create directory if it doesn't exist
     */
    public static void createDirectoryIfNotExists(String directoryPath) throws IOException {
        Path path = Paths.get(directoryPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
            System.out.println("Created directory: " + directoryPath);
        }
    }

    /**
     * Read file content as string
     */
    public static String readFileContent(String filePath) throws IOException {
        return FileUtils.readFileToString(new File(filePath), StandardCharsets.UTF_8);
    }

    /**
     * Write content to file
     */
    public static void writeContentToFile(String filePath, String content) throws IOException {
        FileUtils.writeStringToFile(new File(filePath), content, StandardCharsets.UTF_8);
    }

    /**
     * Append content to file
     */
    public static void appendContentToFile(String filePath, String content) throws IOException {
        FileUtils.writeStringToFile(new File(filePath), content, StandardCharsets.UTF_8, true);
    }

    /**
     * Check if file exists and is readable
     */
    public static boolean isFileReadable(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.isFile() && file.canRead();
    }

    /**
     * Get file extension
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1).toLowerCase() : "";
    }

    /**
     * Get files with specific extensions from directory
     */
    public static File[] getFilesWithExtensions(String directoryPath, String... extensions) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return new File[0];
        }

        List<String> extList = Arrays.asList(extensions);
        return directory.listFiles((dir, name) -> {
            String extension = getFileExtension(name);
            return extList.contains(extension);
        });
    }

    /**
     * Create backup of file
     */
    public static void createBackup(String originalFilePath) throws IOException {
        File originalFile = new File(originalFilePath);
        if (!originalFile.exists()) {
            throw new IOException("Original file does not exist: " + originalFilePath);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String backupPath = originalFilePath + ".backup." + timestamp;
        
        FileUtils.copyFile(originalFile, new File(backupPath));
        System.out.println("Backup created: " + backupPath);
    }

    /**
     * Clean temporary files older than specified days
     */
    public static void cleanOldFiles(String directoryPath, int daysOld) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return;
        }

        long cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L);
        
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        System.out.println("Deleted old file: " + file.getName());
                    }
                }
            }
        }
    }

    /**
     * Create sample resume files for testing
     */
    public static void createSampleResumeFiles(String directoryPath) {
        try {
            createDirectoryIfNotExists(directoryPath);

            // Sample Resume 1 - Software Developer
            String resume1 = "John Smith\n" +
                "Software Developer\n" +
                "john.smith@email.com\n" +
                "(555) 123-4567\n" +
                "123 Main Street, City, State 12345\n\n" +
                "EXPERIENCE\n" +
                "Senior Java Developer - Tech Company Inc. (2020-2023)\n" +
                "- Developed microservices using Java and Spring Boot\n" +
                "- Worked with MySQL and PostgreSQL databases\n" +
                "- Implemented REST APIs and GraphQL endpoints\n" +
                "- Used Docker and Kubernetes for deployment\n" +
                "- Collaborated with cross-functional teams using Agile methodology\n\n" +
                "Software Developer - StartupXYZ (2018-2020)\n" +
                "- Built web applications using React and Node.js\n" +
                "- Integrated third-party APIs\n" +
                "- Wrote unit tests using JUnit and Jest\n" +
                "- Participated in code reviews and sprint planning\n\n" +
                "EDUCATION\n" +
                "Bachelor of Science in Computer Science - State University (2018)\n" +
                "- GPA: 3.7/4.0\n" +
                "- Relevant coursework: Data Structures, Algorithms, Software Engineering\n\n" +
                "SKILLS\n" +
                "Programming Languages: Java, JavaScript, Python, SQL\n" +
                "Frameworks: Spring Boot, React, Express.js\n" +
                "Databases: MySQL, PostgreSQL, MongoDB\n" +
                "Tools: Git, Maven, Docker, Jenkins\n" +
                "Methodologies: Agile, Scrum, TDD\n";

            // Sample Resume 2 - Data Analyst
            String resume2 = "Sarah Johnson\n" +
                "Data Analyst\n" +
                "sarah.johnson@email.com\n" +
                "(555) 987-6543\n" +
                "456 Oak Avenue, City, State 67890\n\n" +
                "EXPERIENCE\n" +
                "Senior Data Analyst - Analytics Corp (2021-Present)\n" +
                "- Analyzed large datasets using Python and R\n" +
                "- Created data visualizations with Tableau and Power BI\n" +
                "- Built predictive models using machine learning\n" +
                "- Collaborated with business stakeholders to define KPIs\n" +
                "- Automated reporting processes using SQL and Python scripts\n\n" +
                "Data Analyst - Marketing Solutions LLC (2019-2021)\n" +
                "- Performed statistical analysis on customer data\n" +
                "- Created dashboards for marketing campaigns\n" +
                "- Conducted A/B testing for website optimization\n" +
                "- Presented findings to executive leadership\n\n" +
                "EDUCATION\n" +
                "Master of Science in Statistics - Analytics University (2019)\n" +
                "Bachelor of Arts in Mathematics - Liberal Arts College (2017)\n\n" +
                "SKILLS\n" +
                "Programming: Python, R, SQL, VBA\n" +
                "Tools: Tableau, Power BI, Excel, SPSS\n" +
                "Databases: MySQL, PostgreSQL, Oracle\n" +
                "Machine Learning: Scikit-learn, TensorFlow\n" +
                "Statistics: Hypothesis Testing, Regression Analysis, Time Series\n";

            // Sample Resume 3 - Project Manager
            String resume3 = "Michael Brown\n" +
                "Project Manager\n" +
                "michael.brown@email.com\n" +
                "(555) 246-8135\n" +
                "789 Pine Street, City, State 13579\n\n" +
                "EXPERIENCE\n" +
                "Senior Project Manager - Enterprise Solutions Inc. (2020-Present)\n" +
                "- Managed cross-functional teams of 15+ members\n" +
                "- Led digital transformation projects worth $2M+\n" +
                "- Implemented Agile and Scrum methodologies\n" +
                "- Coordinated with stakeholders across multiple departments\n" +
                "- Achieved 95% project success rate with on-time delivery\n\n" +
                "Project Coordinator - Tech Innovations LLC (2018-2020)\n" +
                "- Assisted in managing software development projects\n" +
                "- Organized daily standups and sprint planning meetings\n" +
                "- Tracked project progress using Jira and Confluence\n" +
                "- Facilitated communication between development and business teams\n\n" +
                "EDUCATION\n" +
                "Master of Business Administration - Business School (2018)\n" +
                "Bachelor of Engineering - Engineering College (2016)\n\n" +
                "CERTIFICATIONS\n" +
                "- Project Management Professional (PMP)\n" +
                "- Certified Scrum Master (CSM)\n" +
                "- Agile Certified Practitioner (PMI-ACP)\n\n" +
                "SKILLS\n" +
                "Project Management: Agile, Scrum, Waterfall, Kanban\n" +
                "Tools: Jira, Confluence, MS Project, Trello\n" +
                "Leadership: Team Building, Stakeholder Management, Risk Management\n" +
                "Communication: Presentation, Negotiation, Conflict Resolution\n";

            writeContentToFile(directoryPath + "/john_smith_resume.txt", resume1);
            writeContentToFile(directoryPath + "/sarah_johnson_resume.txt", resume2);
            writeContentToFile(directoryPath + "/michael_brown_resume.txt", resume3);

            System.out.println("Sample resume files created successfully!");
            
        } catch (IOException e) {
            System.err.println("Error creating sample resume files: " + e.getMessage());
        }
    }

    /**
     * Validate file for resume processing
     */
    public static boolean isValidResumeFile(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }

        // Check file size (not too large or too small)
        long fileSizeKB = file.length() / 1024;
        if (fileSizeKB < 1 || fileSizeKB > 1024) { // 1KB to 1MB
            return false;
        }

        // Check file extension
        String extension = getFileExtension(file.getName());
        List<String> allowedExtensions = Arrays.asList("txt", "doc", "docx", "pdf");
        
        return allowedExtensions.contains(extension);
    }

    /**
     * Get file size in human readable format
     */
    public static String getHumanReadableFileSize(File file) {
        if (file == null || !file.exists()) {
            return "0 B";
        }

        long bytes = file.length();
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        } else {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        }
    }

    /**
     * Create report directory with timestamp
     */
    public static String createReportDirectory(String baseDirectory) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportDir = baseDirectory + "/report_" + timestamp;
        createDirectoryIfNotExists(reportDir);
        return reportDir;
    }
}
