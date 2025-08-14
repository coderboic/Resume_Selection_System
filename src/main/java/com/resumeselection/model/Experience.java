package com.resumeselection.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Represents work experience information with date handling and validation.
 */
public class Experience {
    private String company;
    private String position;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentJob;
    private String[] responsibilities;

    // Default constructor
    public Experience() {
        this.currentJob = false;
    }

    // Constructor with required fields
    public Experience(String company, String position, LocalDate startDate) {
        this();
        this.company = company;
        this.position = position;
        this.startDate = startDate;
    }

    // Constructor with end date
    public Experience(String company, String position, LocalDate startDate, LocalDate endDate) {
        this(company, position, startDate);
        this.endDate = endDate;
    }

    // Getters and Setters
    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
        this.currentJob = false;
    }

    public boolean isCurrentJob() {
        return currentJob;
    }

    public void setCurrentJob(boolean currentJob) {
        this.currentJob = currentJob;
        if (currentJob) {
            this.endDate = null;
        }
    }

    public String[] getResponsibilities() {
        return responsibilities;
    }

    public void setResponsibilities(String[] responsibilities) {
        this.responsibilities = responsibilities;
    }

    /**
     * Calculate duration in years
     * @return duration in years (rounded to nearest integer)
     */
    public int getDurationInYears() {
        LocalDate end = currentJob ? LocalDate.now() : endDate;
        if (startDate == null || end == null) {
            return 0;
        }
        return Period.between(startDate, end).getYears();
    }

    /**
     * Calculate duration in months
     * @return total duration in months
     */
    public int getDurationInMonths() {
        LocalDate end = currentJob ? LocalDate.now() : endDate;
        if (startDate == null || end == null) {
            return 0;
        }
        Period period = Period.between(startDate, end);
        return period.getYears() * 12 + period.getMonths();
    }

    /**
     * Check if this is a senior level position based on keywords
     */
    public boolean isSeniorPosition() {
        if (position == null) {
            return false;
        }
        String positionLower = position.toLowerCase();
        return positionLower.contains("senior") || 
               positionLower.contains("lead") ||
               positionLower.contains("principal") ||
               positionLower.contains("manager") ||
               positionLower.contains("director");
    }

    /**
     * Get formatted duration string
     */
    public String getFormattedDuration() {
        int years = getDurationInYears();
        int months = getDurationInMonths() % 12;
        
        if (years == 0) {
            return months == 1 ? "1 month" : months + " months";
        } else if (months == 0) {
            return years == 1 ? "1 year" : years + " years";
        } else {
            return years + (years == 1 ? " year, " : " years, ") + 
                   months + (months == 1 ? " month" : " months");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Experience that = (Experience) obj;
        return Objects.equals(company, that.company) &&
               Objects.equals(position, that.position) &&
               Objects.equals(startDate, that.startDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(company, position, startDate);
    }

    @Override
    public String toString() {
        return String.format("Experience{company='%s', position='%s', duration='%s'%s}", 
                           company, position, getFormattedDuration(), 
                           currentJob ? " (Current)" : "");
    }
}
