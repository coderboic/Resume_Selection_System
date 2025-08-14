#!/bin/bash

# Simple build script for Resume Selection System
# This script compiles and runs the project without Maven

echo "Building Resume Selection System..."

# Create output directories
mkdir -p build/classes
mkdir -p build/libs

# Download dependencies if not present
DEPS_DIR="libs"
mkdir -p $DEPS_DIR

# Function to download jar if it doesn't exist
download_if_missing() {
    local url=$1
    local filename=$2
    if [ ! -f "$DEPS_DIR/$filename" ]; then
        echo "Downloading $filename..."
        wget -q "$url" -O "$DEPS_DIR/$filename" || {
            echo "Failed to download $filename"
            exit 1
        }
    fi
}

# Download Apache Commons dependencies
download_if_missing "https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.13.0/commons-lang3-3.13.0.jar" "commons-lang3-3.13.0.jar"
download_if_missing "https://repo1.maven.org/maven2/commons-io/commons-io/2.13.0/commons-io-2.13.0.jar" "commons-io-2.13.0.jar"

# Set classpath
CLASSPATH="build/classes:$DEPS_DIR/commons-lang3-3.13.0.jar:$DEPS_DIR/commons-io-2.13.0.jar"

# Compile Java sources
echo "Compiling Java sources..."
find src/main/java -name "*.java" | xargs javac -cp "$CLASSPATH" -d build/classes/ || {
    echo "Compilation failed!"
    exit 1
}

echo "Build completed successfully!"
echo "To run the application:"
echo "java -cp \"$CLASSPATH\" com.resumeselection.Main"
