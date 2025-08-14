#!/bin/bash

# Run script for Resume Selection System
# This script compiles and runs the application

echo "Resume Selection System - Application Runner"
echo "=========================================="

# Check if Java is available
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher and try again."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "Warning: Java 11 or higher is recommended. Current version: $(java -version 2>&1 | head -n 1)"
fi

# Create build directory
mkdir -p build/classes

echo "Compiling Java sources..."

# Compile model classes
javac -d build/classes src/main/java/com/resumeselection/model/*.java
if [ $? -ne 0 ]; then
    echo "Error: Failed to compile model classes"
    exit 1
fi

# Compile demo
javac -cp build/classes -d build/classes src/main/java/com/resumeselection/demo/SimpleDemo.java
if [ $? -ne 0 ]; then
    echo "Error: Failed to compile demo class"
    exit 1
fi

echo "Compilation successful!"
echo ""
echo "Running Demo..."
echo "=============================="

# Run the demo
java -cp build/classes com.resumeselection.demo.SimpleDemo

echo ""
echo "Demo completed!"
echo ""
echo "To explore the full project:"
echo "1. Check out the complete source code in src/main/java/"
echo "2. Review the unit tests in src/test/java/"
echo "3. See the Maven configuration in pom.xml"
echo "4. Read the project documentation in README.md"
