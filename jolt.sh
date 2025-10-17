#!/bin/bash
# Jolt launcher script

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_FILE="$SCRIPT_DIR/target/jolt-0.1.0-jar-with-dependencies.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: Jolt JAR not found. Please build with: mvn clean package"
    exit 1
fi

java -jar "$JAR_FILE" "$@"
