package com.resumeselection.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Represents a resume document
 * 
 * This class demonstrates:
 * - Composition with Candidate object
 * - File metadata handling
 * - Data transfer object pattern
 */
public class Resume {
    private String fileName;
    private String filePath;
    private String originalContent;
    private LocalDateTime processedDate;
    private Candidate candidate;
    private List<String> extractedKeywords;
    private String summary;
    private boolean processingSuccessful;
    private String errorMessage;

    // Default constructor
    public Resume() {
        this.processedDate = LocalDateTime.now();
        this.processingSuccessful = false;
    }

    // Constructor with file information
    public Resume(String fileName, String filePath) {
        this();
        this.fileName = fileName;
        this.filePath = filePath;
    }

    // Constructor with content
    public Resume(String fileName, String filePath, String originalContent) {
        this(fileName, filePath);
        this.originalContent = originalContent;
    }

    // Getters and Setters
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOriginalContent() {
        return originalContent;
    }

    public void setOriginalContent(String originalContent) {
        this.originalContent = originalContent;
    }

    public LocalDateTime getProcessedDate() {
        return processedDate;
    }

    public void setProcessedDate(LocalDateTime processedDate) {
        this.processedDate = processedDate;
    }

    public Candidate getCandidate() {
        return candidate;
    }

    public void setCandidate(Candidate candidate) {
        this.candidate = candidate;
    }

    public List<String> getExtractedKeywords() {
        return extractedKeywords;
    }

    public void setExtractedKeywords(List<String> extractedKeywords) {
        this.extractedKeywords = extractedKeywords;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public boolean isProcessingSuccessful() {
        return processingSuccessful;
    }

    public void setProcessingSuccessful(boolean processingSuccessful) {
        this.processingSuccessful = processingSuccessful;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Get the content length
     */
    public int getContentLength() {
        return originalContent != null ? originalContent.length() : 0;
    }

    /**
     * Check if resume contains specific keyword
     */
    public boolean containsKeyword(String keyword) {
        if (originalContent == null || keyword == null) {
            return false;
        }
        return originalContent.toLowerCase().contains(keyword.toLowerCase());
    }

    /**
     * Get file extension
     */
    public String getFileExtension() {
        if (fileName == null) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1).toLowerCase() : "";
    }

    /**
     * Mark processing as failed with error message
     */
    public void markProcessingFailed(String errorMessage) {
        this.processingSuccessful = false;
        this.errorMessage = errorMessage;
    }

    /**
     * Mark processing as successful
     */
    public void markProcessingSuccessful() {
        this.processingSuccessful = true;
        this.errorMessage = null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Resume resume = (Resume) obj;
        return Objects.equals(fileName, resume.fileName) &&
               Objects.equals(filePath, resume.filePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, filePath);
    }

    @Override
    public String toString() {
        return String.format("Resume{fileName='%s', candidate=%s, processed=%s, successful=%s}", 
                           fileName, 
                           candidate != null ? candidate.getName() : "Unknown",
                           processedDate != null ? processedDate.toLocalDate() : "Not processed",
                           processingSuccessful);
    }
}
