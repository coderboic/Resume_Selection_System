# Resume Selection System - Developer Guide

## Table of Contents
1. [Project Overview](#project-overview)
2. [Technical Features](#technical-features)
3. [Architecture & Design Patterns](#architecture--design-patterns)
4. [Getting Started](#getting-started)
5. [Project Structure](#project-structure)
6. [Key Classes Explained](#key-classes-explained)
7. [Running the Application](#running-the-application)
8. [Testing](#testing)
9. [Extending the Project](#extending-the-project)

## Project Overview

The Resume Selection System is a Java application that automates the process of parsing, analyzing, and ranking job candidate resumes.

### Business Problem Solved
- Manual resume screening is time-consuming for HR departments
- Inconsistent evaluation criteria across different reviewers  
- Need for objective, data-driven candidate ranking
- Requirement for detailed reporting and audit trails

### Technical Level
This project implements professional Java development practices for:
- Enterprise software development
- Human resources management systems
- Automated candidate evaluation workflows
- Data-driven recruitment processes

## Technical Features

### Core Java Implementation Features

#### Object-Oriented Programming
- **Encapsulation**: Private fields with controlled access via getters/setters
- **Inheritance**: Education.DegreeType enum extending base functionality
- **Polymorphism**: Comparable interface implementations
- **Abstraction**: Service layer separating business logic from presentation

#### Advanced Java Features
- **Lambda Expressions**: Used in Stream API operations and sorting
- **Stream API**: For data filtering, mapping, and collection operations
- **Optional**: Safe null handling in data extraction
- **LocalDate/LocalDateTime**: Modern date-time handling
- **Generics**: Type-safe collections and method parameters
- **Enums**: Type-safe constants with behavior (DegreeType)

#### Design Patterns
- **Builder Pattern**: Candidate.Builder for flexible object creation
- **Strategy Pattern**: Different scoring algorithms in ScoringEngine
- **Template Method**: Report generation with customizable sections
- **Factory Method**: Resume parsing strategies for different file types

#### File I/O & Error Handling
- **NIO.2 API**: Modern file operations with Path and Files
- **Custom Exceptions**: ResumeProcessingException with detailed error info
- **Try-with-resources**: Automatic resource management
- **Exception Chaining**: Preserving stack traces across layers

## Architecture & Design Patterns

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Presentation  │    │     Service     │    │      Model      │
│      Layer      │    │     Layer       │    │     Layer       │
├─────────────────┤    ├─────────────────┤    ├─────────────────┤
│   Main.java     │───▶│ ResumeParser    │───▶│   Candidate     │
│   (CLI Menu)    │    │ ScoringEngine   │    │   Experience    │
│                 │    │ ReportGenerator │    │   Education     │
│                 │    │                 │    │   Resume        │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                ▲                       ▲
                                │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│    Exception    │    │    Utilities    │    │     Tests       │
│     Layer       │    │     Layer       │    │    Layer        │
├─────────────────┤    ├─────────────────┤    ├─────────────────┤
│ ResumeProcessing│    │ ValidationUtils │    │ ValidationUtils │
│   Exception     │    │ FileHandler     │    │     Test        │
│                 │    │                 │    │ ScoringEngine   │
│                 │    │                 │    │     Test        │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Layered Architecture Benefits
- **Separation of Concerns**: Each layer has distinct responsibilities
- **Maintainability**: Changes in one layer don't affect others
- **Testability**: Individual components can be unit tested
- **Scalability**: Easy to add new features or modify existing ones

## Getting Started

### Prerequisites
- **Java 11+**: The project uses modern Java features
- **Maven 3.6+**: For dependency management (optional)
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code with Java extensions

### Quick Start (No Maven Required)
```bash
# Clone or download the project
cd java_project

# Run the demo (compiles and executes automatically)
./run-demo.sh
```

### With Maven (Full Features)
```bash
# Compile the project
mvn clean compile

# Run tests
mvn test

# Run the application
mvn exec:java -Dexec.mainClass="com.resumeselection.Main"

# Package as JAR
mvn clean package
```

## Project Structure

```
java_project/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/resumeselection/
│   │           ├── Main.java                    # Application entry point
│   │           ├── demo/
│   │           │   └── SimpleDemo.java          # Standalone demo
│   │           ├── model/                       # Domain objects
│   │           │   ├── Candidate.java
│   │           │   ├── Experience.java
│   │           │   ├── Education.java
│   │           │   └── Resume.java
│   │           ├── service/                     # Business logic
│   │           │   ├── ResumeParser.java
│   │           │   ├── ScoringEngine.java
│   │           │   └── ReportGenerator.java
│   │           ├── util/                        # Utility classes
│   │           │   ├── FileHandler.java
│   │           │   └── ValidationUtils.java
│   │           └── exception/                   # Custom exceptions
│   │               └── ResumeProcessingException.java
│   └── test/
│       └── java/                                # Unit tests
│           └── com/resumeselection/
│               ├── service/
│               │   └── ScoringEngineTest.java
│               └── util/
│                   └── ValidationUtilsTest.java
├── pom.xml                                      # Maven configuration
├── build.sh                                     # Custom build script
├── run-demo.sh                                  # Demo runner
├── .gitignore                                   # Git ignore rules
└── README.md                                    # Project documentation
```

## Key Classes Explained

### 1. Model Classes (Domain Objects)

#### Candidate.java
```java
public class Candidate implements Comparable<Candidate> {
    // Demonstrates: Encapsulation, Builder pattern, Comparable interface
    private String name;
    private List<String> skills;
    private List<Experience> experiences;
    private List<Education> educations;
    
    // Builder pattern for flexible object creation
    public static class Builder { ... }
    
    // Business logic methods
    public int getTotalYearsOfExperience() { ... }
    public String getHighestEducation() { ... }
}
```

**Key Features:**
- Builder pattern for clean object construction
- Business logic methods for derived data
- Proper equals() and hashCode() implementation
- Comparable interface for natural ordering

#### Experience.java
```java
public class Experience {
    // Demonstrates: LocalDate usage, business calculations
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentJob;
    
    public int getDurationInYears() {
        // Calculates experience duration
    }
    
    public boolean isSeniorPosition() {
        // Business rule: detect senior roles by title keywords
    }
}
```

#### Education.java
```java
public class Education implements Comparable<Education> {
    // Demonstrates: Enums with behavior, data validation
    public enum DegreeType {
        HIGH_SCHOOL("High School", 1),
        BACHELOR("Bachelor's Degree", 3),
        MASTER("Master's Degree", 4),
        DOCTORATE("Doctorate", 5);
        
        // Enum with associated data and behavior
    }
    
    public boolean isSTEMField() {
        // Business logic for field classification
    }
}
```

### 2. Service Classes (Business Logic)

#### ResumeParser.java
```java
public class ResumeParser {
    // Demonstrates: Regular expressions, Stream API, error handling
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    
    public List<Candidate> parseResumes(File[] resumeFiles) {
        return Arrays.stream(resumeFiles)
            .map(this::parseResumeFile)
            .filter(resume -> resume.isProcessingSuccessful())
            .map(Resume::getCandidate)
            .collect(Collectors.toList());
    }
}
```

**Key Features:**
- Regular expressions for text parsing
- Stream API for functional programming
- Custom exception handling
- Strategy pattern for different file types

#### ScoringEngine.java
```java
public class ScoringEngine {
    // Demonstrates: Strategy pattern, configuration objects, complex algorithms
    
    public static class ScoringConfig {
        // Builder pattern for configuration
        private double skillsWeight = 0.4;
        private double experienceWeight = 0.3;
        // ...
    }
    
    public List<Candidate> scoreAndRankCandidates(List<Candidate> candidates) {
        return candidates.stream()
            .map(this::scoreCandidate)
            .sorted(Collections.reverseOrder())
            .collect(Collectors.toList());
    }
}
```

### 3. Utility Classes

#### ValidationUtils.java
```java
public final class ValidationUtils {
    // Demonstrates: Utility class pattern, static methods, input validation
    
    private ValidationUtils() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    public static boolean isValidEmail(String email) {
        return StringUtils.isNotBlank(email) && 
               EMAIL_PATTERN.matcher(email.trim()).matches();
    }
}
```

## Running the Application

### Demo Mode (Recommended for Initial Review)
```bash
./run-demo.sh
```
- Compiles and runs a standalone demonstration
- Shows object creation, data manipulation, and sorting
- No external dependencies required
- Perfect for quick project review

### Full Application Mode
```bash
# Using Maven
mvn exec:java -Dexec.mainClass="com.resumeselection.Main"

# Or compile manually and run
javac -cp "libs/*:build/classes" -d build/classes src/main/java/com/resumeselection/*.java
java -cp "libs/*:build/classes" com.resumeselection.Main
```

### Interactive Features
1. **Process Resumes**: Parse text files and extract candidate information
2. **View Rankings**: Display scored and ranked candidates  
3. **Generate Reports**: Create detailed analysis reports
4. **Configure Scoring**: Adjust weights for different criteria

## Testing

### Unit Tests Structure
```
src/test/java/com/resumeselection/
├── service/
│   └── ScoringEngineTest.java    # Business logic testing
└── util/
    └── ValidationUtilsTest.java  # Utility method testing
```

### Running Tests
```bash
# With Maven
mvn test

# Manual compilation and execution
javac -cp "junit-platform-console-standalone.jar:build/classes" -d build/test-classes src/test/java/**/*.java
java -cp "junit-platform-console-standalone.jar:build/classes:build/test-classes" org.junit.platform.console.ConsoleLauncher --scan-classpath
```

### Test Coverage Areas
- **Input Validation**: Email, phone, name format validation
- **Business Logic**: Scoring algorithms, ranking procedures
- **Edge Cases**: Empty inputs, null values, boundary conditions
- **Data Integrity**: Object equality, sorting consistency

## Extending the Project

### Easy Extensions (Beginner Level)
1. **Add New Skills Categories**: Extend skill detection patterns
2. **Additional Report Formats**: CSV, JSON export options
3. **Enhanced Validation**: More comprehensive input checks
4. **Configuration Files**: External scoring weights configuration

### Intermediate Extensions
1. **Database Integration**: Replace file storage with JPA/Hibernate
2. **Web Interface**: Spring Boot REST API with React frontend
3. **PDF Parsing**: Apache PDFBox integration for PDF resumes
4. **Machine Learning**: TF-IDF scoring for better keyword matching

### Advanced Extensions
1. **Microservices Architecture**: Split into multiple services
2. **Event-Driven Processing**: Apache Kafka for async processing
3. **Cloud Deployment**: Docker containers, Kubernetes orchestration
4. **AI Integration**: OpenAI API for resume analysis

## Interview Discussion Points

### Technical Architecture
- **"Walk me through the application architecture"**
  - Explain the layered architecture and separation of concerns
  - Discuss how the service layer encapsulates business logic
  - Describe the model-service-utility organization

### Design Patterns
- **"What design patterns did you use and why?"**
  - Builder pattern for flexible object creation (Candidate)
  - Strategy pattern for different scoring algorithms
  - Template method for report generation
  - Factory method concepts in resume parsing

### Object-Oriented Design
- **"How does your code demonstrate OOP principles?"**
  - Encapsulation: Private fields with controlled access
  - Inheritance: Education.DegreeType extending enum functionality  
  - Polymorphism: Comparable interface implementations
  - Abstraction: Service interfaces hiding implementation details

### Error Handling
- **"How do you handle errors and edge cases?"**
  - Custom exceptions with detailed error information
  - Input validation at multiple layers
  - Graceful degradation for partial data
  - Comprehensive logging and error reporting

### Performance Considerations
- **"What performance optimizations did you implement?"**
  - Stream API for efficient data processing
  - Lazy loading of complex calculations
  - Caching of computed values (scores)
  - Memory-efficient file processing

### Testing Strategy
- **"How would you test this application?"**
  - Unit tests for individual components
  - Integration tests for service layer
  - Mock objects for external dependencies
  - Test data generation and edge case coverage

### Scalability
- **"How would you scale this application?"**
  - Database integration for data persistence
  - Microservices for component separation
  - Caching layer for improved performance
  - Async processing for large file batches

### Code Quality
- **"What measures ensure code quality?"**
  - Consistent naming conventions and formatting
  - Comprehensive documentation and comments
  - SOLID principles adherence
  - Regular refactoring and code reviews

This project demonstrates **intermediate Java proficiency** with practical application of modern development practices, making it an excellent portfolio piece for technical interviews and career advancement.
