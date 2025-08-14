package com.resumeselection.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Utility class for validation operations
 * 
 * This class demonstrates:
 * - Static utility methods
 * - Input validation patterns
 * - Use of external libraries (Apache Commons)
 * - Regular expressions for validation
 */
public final class ValidationUtils {
    
    // Private constructor to prevent instantiation
    private ValidationUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    // Common validation patterns
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^(\\+?1?[-\\s]?)?\\(?[0-9]{3}\\)?[-\\s]?[0-9]{3}[-\\s]?[0-9]{4}$");
    
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[a-zA-Z\\s'-]{2,50}$");

    // Stop words to filter out from keywords
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with",
        "by", "from", "up", "about", "into", "through", "during", "before", "after",
        "above", "below", "between", "among", "under", "over", "this", "that", "these",
        "those", "is", "are", "was", "were", "be", "been", "being", "have", "has", "had",
        "do", "does", "did", "will", "would", "could", "should", "may", "might", "must",
        "can", "shall", "i", "you", "he", "she", "it", "we", "they", "me", "him", "her",
        "us", "them", "my", "your", "his", "her", "its", "our", "their"
    ));

    /**
     * Validate email address
     */
    public static boolean isValidEmail(String email) {
        return StringUtils.isNotBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate phone number
     */
    public static boolean isValidPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[\\s()-]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }

    /**
     * Validate person name
     */
    public static boolean isValidName(String name) {
        return StringUtils.isNotBlank(name) && NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validate if a string is a valid keyword (not a stop word)
     */
    public static boolean isValidKeyword(String word) {
        if (StringUtils.isBlank(word)) {
            return false;
        }
        
        String cleanWord = word.toLowerCase().replaceAll("[^a-zA-Z0-9]", "");
        return cleanWord.length() > 2 && !STOP_WORDS.contains(cleanWord);
    }

    /**
     * Validate score (should be between 0 and 100)
     */
    public static boolean isValidScore(double score) {
        return score >= 0.0 && score <= 100.0;
    }

    /**
     * Validate GPA (should be between 0 and 4)
     */
    public static boolean isValidGPA(double gpa) {
        return gpa >= 0.0 && gpa <= 4.0;
    }

    /**
     * Validate year (should be reasonable range for resumes)
     */
    public static boolean isValidYear(int year) {
        int currentYear = java.time.Year.now().getValue();
        return year >= 1950 && year <= (currentYear + 1);
    }

    /**
     * Validate file name
     */
    public static boolean isValidFileName(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return false;
        }
        
        // Check for invalid characters
        Pattern invalidChars = Pattern.compile("[<>:\"/\\\\|?*]");
        return !invalidChars.matcher(fileName).find() && fileName.length() <= 255;
    }

    /**
     * Clean and validate input string
     */
    public static String cleanAndValidateInput(String input, int maxLength) {
        if (StringUtils.isBlank(input)) {
            return null;
        }
        
        String cleaned = input.trim();
        if (cleaned.length() > maxLength) {
            cleaned = cleaned.substring(0, maxLength);
        }
        
        return cleaned;
    }

    /**
     * Check if string contains only alphanumeric characters and common punctuation
     */
    public static boolean isSafeText(String text) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        
        Pattern safePattern = Pattern.compile("^[a-zA-Z0-9\\s.,;:!?'\"()-]+$");
        return safePattern.matcher(text).matches();
    }

    /**
     * Validate experience years (should be reasonable)
     */
    public static boolean isValidExperienceYears(int years) {
        return years >= 0 && years <= 50;
    }

    /**
     * Check if text looks like a valid address
     */
    public static boolean looksLikeAddress(String text) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        
        // Simple heuristic: contains numbers and common address keywords
        boolean hasNumber = text.matches(".*\\d+.*");
        boolean hasAddressKeywords = text.toLowerCase().matches(
            ".*(street|st|avenue|ave|road|rd|lane|ln|drive|dr|court|ct|place|pl|way|blvd|boulevard).*"
        );
        
        return hasNumber || hasAddressKeywords;
    }

    /**
     * Normalize phone number format
     */
    public static String normalizePhoneNumber(String phone) {
        if (!isValidPhone(phone)) {
            return null;
        }
        
        // Remove all non-digits
        String digits = phone.replaceAll("[^0-9]", "");
        
        // Format as (XXX) XXX-XXXX
        if (digits.length() == 10) {
            return String.format("(%s) %s-%s", 
                digits.substring(0, 3),
                digits.substring(3, 6),
                digits.substring(6));
        } else if (digits.length() == 11 && digits.startsWith("1")) {
            return String.format("+1 (%s) %s-%s", 
                digits.substring(1, 4),
                digits.substring(4, 7),
                digits.substring(7));
        }
        
        return phone; // Return original if can't format
    }

    /**
     * Check if string contains potential skill keywords
     */
    public static boolean containsSkillKeywords(String text) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        
        String[] skillIndicators = {
            "experience", "skilled", "proficient", "expertise", "knowledge",
            "familiar", "worked", "used", "implemented", "developed"
        };
        
        String lowerText = text.toLowerCase();
        return Arrays.stream(skillIndicators)
                .anyMatch(lowerText::contains);
    }
}
