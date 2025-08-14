# Resume Selection System

## Project Overview
A Java application that automates resume screening and candidate ranking for HR departments. This project demonstrates object-oriented design principles and modern Java development practices.

## Features
- **Automated Resume Parsing**: Extract candidate information from text files
- **Scoring System**: Rank candidates based on configurable criteria  
- **Detailed Reporting**: Generate comprehensive analysis reports
- **Interactive CLI**: User-friendly command-line interface

## Quick Start
```bash
# Clone and run the demo
git clone <repository-url>
cd java_project
./run-demo.sh
```

## Technical Implementation

### Core Java Concepts
- **Object-Oriented Programming**: Encapsulation, inheritance, polymorphism
- **Design Patterns**: Builder, Strategy, Template Method
- **Modern Java Features**: Lambda expressions, Stream API, Optional, LocalDate
- **Collections Framework**: Sorting, filtering, and data manipulation
- **Exception Handling**: Custom exceptions with proper error handling

### Development Practices  
- **Clean Architecture**: Layered design with separation of concerns
- **Unit Testing**: JUnit 5 with test coverage
- **Input Validation**: Data validation and sanitization
- **File I/O**: NIO.2 API with resource management
- **Documentation**: Code documentation and developer guides

## 📁 Project Structure
```
src/main/java/com/resumeselection/
├── Main.java                    # Application entry point
├── demo/SimpleDemo.java         # Standalone demonstration
├── model/                       # Domain objects (Candidate, Experience, Education)
├── service/                     # Business logic (Parser, Scoring, Reporting)
├── util/                        # Utility classes (Validation, File handling)
└── exception/                   # Custom exception classes
```

## Technologies
- **Java 11+**: Core language features
- **Maven**: Build automation and dependency management
- **JUnit 5**: Unit testing framework
- **Apache Commons**: Utility libraries

## Running the Application

### Demo Mode (Recommended)
```bash
./run-demo.sh
```

### Full Application  
```bash
# With Maven
mvn exec:java -Dexec.mainClass="com.resumeselection.Main"

# Manual compilation
./build.sh
java -cp "libs/*:build/classes" com.resumeselection.Main
```

### Interactive Features
1. Place resume files (*.txt) in the `resumes/` directory
2. Run the application and select "Process Resumes"
3. View rankings and generate reports

## Testing
```bash
# Run tests
mvn test
```

## Extending the Project
This project can be extended with:
- **Database Integration**: Add JPA/Hibernate for data persistence
- **Web Interface**: Create REST API with Spring Boot
- **PDF Support**: Integrate Apache PDFBox for PDF resume parsing
- **Advanced Analytics**: Add text analysis and keyword matching

## License
This project is for educational and portfolio purposes.

---

*Resume Selection System - Java Application*
