package com.resumeselection.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents education information including degree type,
 * institution, field of study, and graduation details.
 */
public class Education implements Comparable<Education> {
    
    /**
     * Enumeration for different degree types with ranking
     */
    public enum DegreeType {
        HIGH_SCHOOL("High School", 1),
        ASSOCIATE("Associate Degree", 2),
        BACHELOR("Bachelor's Degree", 3),
        MASTER("Master's Degree", 4),
        DOCTORATE("Doctorate", 5),
        PROFESSIONAL("Professional Degree", 4),
        DIPLOMA("Diploma", 2),
        CERTIFICATE("Certificate", 1);

        private final String displayName;
        private final int rank;

        DegreeType(String displayName, int rank) {
            this.displayName = displayName;
            this.rank = rank;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getRank() {
            return rank;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private String degree;
    private String field;
    private String institution;
    private LocalDate graduationDate;
    private Double gpa;
    private String honors;
    private DegreeType degreeType;

    // Default constructor
    public Education() {}

    // Constructor with basic information
    public Education(String degree, String field, String institution) {
        this.degree = degree;
        this.field = field;
        this.institution = institution;
        this.degreeType = inferDegreeType(degree);
    }

    // Constructor with graduation date
    public Education(String degree, String field, String institution, LocalDate graduationDate) {
        this(degree, field, institution);
        this.graduationDate = graduationDate;
    }

    // Getters and Setters
    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
        this.degreeType = inferDegreeType(degree);
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public LocalDate getGraduationDate() {
        return graduationDate;
    }

    public void setGraduationDate(LocalDate graduationDate) {
        this.graduationDate = graduationDate;
    }

    public Double getGpa() {
        return gpa;
    }

    public void setGpa(Double gpa) {
        if (gpa != null && (gpa < 0.0 || gpa > 4.0)) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
        this.gpa = gpa;
    }

    public String getHonors() {
        return honors;
    }

    public void setHonors(String honors) {
        this.honors = honors;
    }

    public DegreeType getDegreeType() {
        return degreeType;
    }

    public void setDegreeType(DegreeType degreeType) {
        this.degreeType = degreeType;
    }

    /**
     * Infer degree type from degree string
     */
    private DegreeType inferDegreeType(String degree) {
        if (degree == null) {
            return DegreeType.CERTIFICATE;
        }
        
        String degreeLower = degree.toLowerCase();
        
        if (degreeLower.contains("phd") || degreeLower.contains("doctorate") || 
            degreeLower.contains("ph.d") || degreeLower.contains("doctor of philosophy") ||
            degreeLower.contains("doctoral")) {
            return DegreeType.DOCTORATE;
        } else if (degreeLower.contains("master") || degreeLower.contains("mba") ||
                   degreeLower.contains("ms") || degreeLower.contains("ma")) {
            return DegreeType.MASTER;
        } else if (degreeLower.contains("bachelor") || degreeLower.contains("bs") ||
                   degreeLower.contains("ba") || degreeLower.contains("be")) {
            return DegreeType.BACHELOR;
        } else if (degreeLower.contains("associate") || degreeLower.contains("aa") ||
                   degreeLower.contains("as")) {
            return DegreeType.ASSOCIATE;
        } else if (degreeLower.contains("high school") || degreeLower.contains("diploma")) {
            return DegreeType.HIGH_SCHOOL;
        } else if (degreeLower.contains("professional") || degreeLower.contains("md") ||
                   degreeLower.contains("jd")) {
            return DegreeType.PROFESSIONAL;
        } else {
            return DegreeType.CERTIFICATE;
        }
    }

    /**
     * Check if education is in STEM field
     */
    public boolean isSTEMField() {
        if (field == null) {
            return false;
        }
        
        String fieldLower = field.toLowerCase();
        return fieldLower.contains("computer") ||
               fieldLower.contains("engineering") ||
               fieldLower.contains("mathematics") ||
               fieldLower.contains("science") ||
               fieldLower.contains("technology") ||
               fieldLower.contains("physics") ||
               fieldLower.contains("chemistry") ||
               fieldLower.contains("biology") ||
               fieldLower.contains("data");
    }

    /**
     * Check if this is a recent graduation (within last 5 years)
     */
    public boolean isRecentGraduation() {
        if (graduationDate == null) {
            return false;
        }
        return graduationDate.isAfter(LocalDate.now().minusYears(5));
    }

    /**
     * Get years since graduation
     */
    public int getYearsSinceGraduation() {
        if (graduationDate == null) {
            return 0;
        }
        return LocalDate.now().getYear() - graduationDate.getYear();
    }

    /**
     * Compare educations by degree type rank (higher rank first)
     */
    @Override
    public int compareTo(Education other) {
        if (this.degreeType == null && other.degreeType == null) {
            return 0;
        }
        if (this.degreeType == null) {
            return 1;
        }
        if (other.degreeType == null) {
            return -1;
        }
        return Integer.compare(other.degreeType.getRank(), this.degreeType.getRank());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Education education = (Education) obj;
        return Objects.equals(degree, education.degree) &&
               Objects.equals(field, education.field) &&
               Objects.equals(institution, education.institution);
    }

    @Override
    public int hashCode() {
        return Objects.hash(degree, field, institution);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(degree);
        if (field != null) {
            sb.append(" in ").append(field);
        }
        if (institution != null) {
            sb.append(" from ").append(institution);
        }
        if (graduationDate != null) {
            sb.append(" (").append(graduationDate.getYear()).append(")");
        }
        if (gpa != null) {
            sb.append(" - GPA: ").append(String.format("%.2f", gpa));
        }
        return sb.toString();
    }
}
