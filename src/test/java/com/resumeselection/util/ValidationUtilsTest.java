package com.resumeselection.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ValidationUtils functionality
 * including email and phone validation methods.
 */
class ValidationUtilsTest {

    @Test
    void testValidEmail() {
        assertTrue(ValidationUtils.isValidEmail("test@company.com"));
        assertTrue(ValidationUtils.isValidEmail("user.name@domain.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("first.last+tag@organization.org"));
    }

    @Test
    void testInvalidEmail() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
        assertFalse(ValidationUtils.isValidEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidEmail("@domain.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
        assertFalse(ValidationUtils.isValidEmail("user@domain"));
    }

    @Test
    void testValidPhone() {
        assertTrue(ValidationUtils.isValidPhone("(555) 123-4567"));
        assertTrue(ValidationUtils.isValidPhone("555-123-4567"));
        assertTrue(ValidationUtils.isValidPhone("5551234567"));
        assertTrue(ValidationUtils.isValidPhone("+1 555 123 4567"));
        assertTrue(ValidationUtils.isValidPhone("1-555-123-4567"));
    }

    @Test
    void testInvalidPhone() {
        assertFalse(ValidationUtils.isValidPhone(null));
        assertFalse(ValidationUtils.isValidPhone(""));
        assertFalse(ValidationUtils.isValidPhone("123"));
        assertFalse(ValidationUtils.isValidPhone("abc-def-ghij"));
        assertFalse(ValidationUtils.isValidPhone("555-123-456"));  // Too short
        assertFalse(ValidationUtils.isValidPhone("555-123-45678")); // Too long
    }

    @Test
    void testValidName() {
        assertTrue(ValidationUtils.isValidName("John Smith"));
        assertTrue(ValidationUtils.isValidName("Mary Jane"));
        assertTrue(ValidationUtils.isValidName("O'Connor"));
        assertTrue(ValidationUtils.isValidName("Jean-Luc"));
        assertTrue(ValidationUtils.isValidName("Li"));
    }

    @Test
    void testInvalidName() {
        assertFalse(ValidationUtils.isValidName(null));
        assertFalse(ValidationUtils.isValidName(""));
        assertFalse(ValidationUtils.isValidName("   "));
        assertFalse(ValidationUtils.isValidName("A")); // Too short
        assertFalse(ValidationUtils.isValidName("John123")); // Contains numbers
        assertFalse(ValidationUtils.isValidName("John@Smith")); // Invalid characters
    }

    @Test
    void testValidKeyword() {
        assertTrue(ValidationUtils.isValidKeyword("Java"));
        assertTrue(ValidationUtils.isValidKeyword("programming"));
        assertTrue(ValidationUtils.isValidKeyword("software-development"));
        assertTrue(ValidationUtils.isValidKeyword("REST_API"));
    }

    @Test
    void testInvalidKeyword() {
        assertFalse(ValidationUtils.isValidKeyword(null));
        assertFalse(ValidationUtils.isValidKeyword(""));
        assertFalse(ValidationUtils.isValidKeyword("   "));
        assertFalse(ValidationUtils.isValidKeyword("a")); // Too short
        assertFalse(ValidationUtils.isValidKeyword("ab")); // Too short
        assertFalse(ValidationUtils.isValidKeyword("the")); // Stop word
        assertFalse(ValidationUtils.isValidKeyword("and")); // Stop word
        assertFalse(ValidationUtils.isValidKeyword("is")); // Stop word
    }

    @Test
    void testValidScore() {
        assertTrue(ValidationUtils.isValidScore(0.0));
        assertTrue(ValidationUtils.isValidScore(50.5));
        assertTrue(ValidationUtils.isValidScore(100.0));
        assertTrue(ValidationUtils.isValidScore(75.25));
    }

    @Test
    void testInvalidScore() {
        assertFalse(ValidationUtils.isValidScore(-0.1));
        assertFalse(ValidationUtils.isValidScore(-10.0));
        assertFalse(ValidationUtils.isValidScore(100.1));
        assertFalse(ValidationUtils.isValidScore(150.0));
    }

    @Test
    void testValidGPA() {
        assertTrue(ValidationUtils.isValidGPA(0.0));
        assertTrue(ValidationUtils.isValidGPA(2.5));
        assertTrue(ValidationUtils.isValidGPA(4.0));
        assertTrue(ValidationUtils.isValidGPA(3.75));
    }

    @Test
    void testInvalidGPA() {
        assertFalse(ValidationUtils.isValidGPA(-0.1));
        assertFalse(ValidationUtils.isValidGPA(4.1));
        assertFalse(ValidationUtils.isValidGPA(5.0));
    }

    @Test
    void testValidYear() {
        int currentYear = java.time.Year.now().getValue();
        assertTrue(ValidationUtils.isValidYear(1950));
        assertTrue(ValidationUtils.isValidYear(2000));
        assertTrue(ValidationUtils.isValidYear(currentYear));
        assertTrue(ValidationUtils.isValidYear(currentYear + 1));
    }

    @Test
    void testInvalidYear() {
        int currentYear = java.time.Year.now().getValue();
        assertFalse(ValidationUtils.isValidYear(1949));
        assertFalse(ValidationUtils.isValidYear(1800));
        assertFalse(ValidationUtils.isValidYear(currentYear + 2));
        assertFalse(ValidationUtils.isValidYear(3000));
    }

    @Test
    void testValidFileName() {
        assertTrue(ValidationUtils.isValidFileName("resume.txt"));
        assertTrue(ValidationUtils.isValidFileName("john_smith_resume.pdf"));
        assertTrue(ValidationUtils.isValidFileName("document-final.docx"));
        assertTrue(ValidationUtils.isValidFileName("file.with.dots.txt"));
    }

    @Test
    void testInvalidFileName() {
        assertFalse(ValidationUtils.isValidFileName(null));
        assertFalse(ValidationUtils.isValidFileName(""));
        assertFalse(ValidationUtils.isValidFileName("file<name>.txt"));
        assertFalse(ValidationUtils.isValidFileName("file>name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file:name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file\"name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file/name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file\\name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file|name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file?name.txt"));
        assertFalse(ValidationUtils.isValidFileName("file*name.txt"));
    }

    @Test
    void testCleanAndValidateInput() {
        assertEquals("Hello World", ValidationUtils.cleanAndValidateInput("  Hello World  ", 50));
        assertEquals("Short", ValidationUtils.cleanAndValidateInput("Short text", 5));
        assertNull(ValidationUtils.cleanAndValidateInput(null, 50));
        assertNull(ValidationUtils.cleanAndValidateInput("", 50));
        assertNull(ValidationUtils.cleanAndValidateInput("   ", 50));
    }

    @Test
    void testValidExperienceYears() {
        assertTrue(ValidationUtils.isValidExperienceYears(0));
        assertTrue(ValidationUtils.isValidExperienceYears(5));
        assertTrue(ValidationUtils.isValidExperienceYears(25));
        assertTrue(ValidationUtils.isValidExperienceYears(50));
    }

    @Test
    void testInvalidExperienceYears() {
        assertFalse(ValidationUtils.isValidExperienceYears(-1));
        assertFalse(ValidationUtils.isValidExperienceYears(51));
        assertFalse(ValidationUtils.isValidExperienceYears(100));
    }

    @Test
    void testNormalizePhoneNumber() {
        assertEquals("(555) 123-4567", ValidationUtils.normalizePhoneNumber("5551234567"));
        assertEquals("(555) 123-4567", ValidationUtils.normalizePhoneNumber("555-123-4567"));
        assertEquals("(555) 123-4567", ValidationUtils.normalizePhoneNumber("(555) 123-4567"));
        assertEquals("+1 (555) 123-4567", ValidationUtils.normalizePhoneNumber("15551234567"));
        assertEquals("+1 (555) 123-4567", ValidationUtils.normalizePhoneNumber("1-555-123-4567"));
        assertNull(ValidationUtils.normalizePhoneNumber("invalid"));
        assertNull(ValidationUtils.normalizePhoneNumber("123"));
    }
}
