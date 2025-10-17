# Command Reference

Complete reference for all Jolt commands and options.

## Global Options

Available for all commands:

```bash
jolt [OPTIONS] <COMMAND>
```

### --version, -v
Show Jolt version

```bash
jolt --version
# Jolt 0.2.0
```

### --help, -h
Show help information

```bash
jolt --help
jolt <command> --help
```

## Commands

### jolt new

Create a new Java project.

**Usage:**
```bash
jolt new [OPTIONS] <name>
```

**Arguments:**
- `<name>` - Project name (required)

**Options:**
- `--lib` - Create a library project (no main class)
- `--spring-boot` - Create Spring Boot application
- `--quarkus` - Create Quarkus application
- `--package <name>` - Java package name (default: "com.example")

**Examples:**
```bash
# Basic application
jolt new my-app

# Library
jolt new my-lib --lib

# Spring Boot app
jolt new my-api --spring-boot

# Quarkus microservice
jolt new my-service --quarkus

# Custom package
jolt new my-app --package com.mycompany.myapp
```

**See also:** [Creating Java Apps](../how-to/create-java-app.md)

---

### jolt build

Compile the project.

**Usage:**
```bash
jolt build [OPTIONS]
```

**Options:**
- `--release` - Build in release mode (reserved for future use)
- `--package <name>` - Build specific workspace member

**Examples:**
```bash
# Build current project
jolt build

# Build workspace member
jolt build --package user-service
```

**Behavior:**
- Compiles Java source files
- Runs annotation processors
- Copies resources to output directory
- Uses incremental compilation (only rebuilds changed files)

**Output:** Compiled classes in `target/classes/`

**See also:** [How to Build](../how-to/create-java-app.md#building-your-application)

---

### jolt run

Run the application.

**Usage:**
```bash
jolt run [OPTIONS] [-- <args>...]
```

**Options:**
- `--main-class <class>` - Specify main class (overrides Jolt.toml)
- `-- <args>...` - Arguments passed to the application

**Examples:**
```bash
# Run with main class from Jolt.toml
jolt run

# Specify main class
jolt run --main-class com.example.Main

# Pass arguments to application
jolt run -- arg1 arg2 arg3

# Both
jolt run --main-class com.example.Main -- --port 8080
```

**Requirements:**
- `main-class` must be set in Jolt.toml or via `--main-class`
- Project must be built (jolt run builds automatically)

**See also:** [Running Applications](../how-to/create-java-app.md#running-your-application)

---

### jolt test

Run project tests.

**Usage:**
```bash
jolt test [OPTIONS]
```

**Options:**
- `--package <name>` - Test specific workspace member

**Examples:**
```bash
# Run all tests
jolt test

# Test workspace member
jolt test --package common
```

**Behavior:**
- Compiles test sources
- Runs JUnit tests
- Reports results

**Requirements:**
- Test framework dependency (e.g., JUnit 5)
- Test classes in `src/test/java/`

**See also:** [Testing Applications](../how-to/create-java-app.md#testing-your-application)

---

### jolt package

Create an executable JAR file.

**Usage:**
```bash
jolt package [OPTIONS]
```

**Options:**
- `--no-uber` - Create slim JAR (without dependencies)
- `--package <name>` - Package specific workspace member

**Examples:**
```bash
# Create uber-JAR (default)
jolt package

# Create slim JAR
jolt package --no-uber

# Package workspace member
jolt package --package service-a
```

**Output:**
- Uber-JAR: `target/<name>-<version>-jar-with-dependencies.jar`
- Slim JAR: `target/<name>-<version>.jar`

**Running packaged JAR:**
```bash
java -jar target/my-app-0.1.0-jar-with-dependencies.jar
```

**See also:** [Packaging for Deployment](../how-to/package-for-deployment.md)

---

### jolt native-build

Compile to native executable with GraalVM.

**Usage:**
```bash
jolt native-build [OPTIONS]
```

**Options:**
- `--agent` - Run with tracing agent to generate reflection configuration

**Examples:**
```bash
# Standard native build
jolt native-build

# Build with tracing agent
jolt native-build --agent
```

**Requirements:**
- GraalVM installed
- `native-image` tool available

**Output:** Native executable in `target/<project-name>`

**Running native executable:**
```bash
./target/my-app
```

**See also:** [Creating Native Images](../how-to/create-native-image.md)

---

### jolt clean

Remove build artifacts.

**Usage:**
```bash
jolt clean
```

**Behavior:**
- Deletes `target/` directory
- Removes build cache (`.jolt/cache/`)

**Example:**
```bash
jolt clean
jolt build  # Clean build
```

---

### jolt migrate

Migrate existing Maven or Gradle projects to Jolt.

**Usage:**
```bash
jolt migrate <subcommand>
```

**Subcommands:**
- `maven` - Migrate from Maven (pom.xml)
- `gradle` - Migrate from Gradle (build.gradle)

**See also:** Subcommand details below

---

### jolt migrate maven

Migrate a Maven project to Jolt.

**Usage:**
```bash
jolt migrate maven [OPTIONS] [path]
```

**Arguments:**
- `[path]` - Project directory (default: current directory)

**Options:**
- `--dry-run` - Preview migration without creating files
- `--keep-pom` - Keep pom.xml after migration (default: backup to .bak)

**Examples:**
```bash
# Migrate Maven project in current directory
jolt migrate maven

# Preview migration
jolt migrate maven --dry-run

# Migrate and keep pom.xml
jolt migrate maven --keep-pom

# Migrate project in different directory
jolt migrate maven path/to/project
```

**What it does:**
- Parses `pom.xml` using Maven Model API
- Extracts project metadata, dependencies, and build configuration
- Detects Spring Boot parent POMs
- Converts multi-module projects to workspaces
- Auto-detects common annotation processors (Lombok, MapStruct)
- Generates `Jolt.toml`
- Backs up or removes `pom.xml`

**See also:** [Migrate from Maven](../how-to/migrate-from-maven.md)

---

### jolt migrate gradle

Migrate a Gradle project to Jolt.

**Usage:**
```bash
jolt migrate gradle [OPTIONS] [path]
```

**Arguments:**
- `[path]` - Project directory (default: current directory)

**Options:**
- `--dry-run` - Preview migration without creating files
- `--keep-gradle` - Keep build.gradle after migration (default: backup to .bak)
- `--kotlin` - Parse build.gradle.kts (Kotlin DSL)

**Examples:**
```bash
# Migrate Gradle project in current directory
jolt migrate gradle

# Preview migration
jolt migrate gradle --dry-run

# Migrate Kotlin DSL project
jolt migrate gradle --kotlin

# Migrate and keep build.gradle
jolt migrate gradle --keep-gradle
```

**What it does:**
- Parses `build.gradle` or `build.gradle.kts` using regex patterns
- Extracts project metadata, dependencies, and build configuration
- Supports both Groovy and Kotlin DSL
- Converts multi-project builds (settings.gradle) to workspaces
- Auto-detects common annotation processors
- Generates `Jolt.toml`
- Backs up or removes build files

**Limitations:**
- Custom Gradle tasks not migrated (use shell scripts)
- Complex Groovy/Kotlin logic not supported
- Plugin configurations may need manual review

**See also:** [Migrate from Gradle](../how-to/migrate-from-gradle.md)

---

### jolt deps

Show project dependencies.

**Usage:**
```bash
jolt deps [OPTIONS]
```

**Options:**
- `--tree` - Show dependency tree (including transitive dependencies)

**Examples:**
```bash
# List direct dependencies
jolt deps

# Show full dependency tree
jolt deps --tree
```

**Output example:**
```
Dependencies for my-app v0.1.0
├─ com.google.guava:guava:32.1.3-jre
├─ org.slf4j:slf4j-api:2.0.9
└─ org.postgresql:postgresql:42.7.1

Test Dependencies:
├─ org.junit.jupiter:junit-jupiter:5.10.1
└─ org.mockito:mockito-core:5.8.0
```

**See also:** [Managing Dependencies](../how-to/manage-dependencies.md)

---

## Exit Codes

Jolt uses standard exit codes:

- **0** - Success
- **1** - General error
- **2** - Invalid command or arguments
- **3** - Build failure (compilation errors)
- **4** - Test failure

**Usage in scripts:**
```bash
if jolt build; then
    echo "Build successful"
else
    echo "Build failed with code $?"
fi
```

## Environment Variables

### JOLT_HOME
Location of Jolt's home directory.

**Default:** `~/.jolt/`

```bash
export JOLT_HOME=/custom/path
```

### JAVA_HOME
Java installation directory.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
```

### JOLT_LOG_LEVEL
Logging level (DEBUG, INFO, WARN, ERROR).

**Default:** INFO

```bash
export JOLT_LOG_LEVEL=DEBUG
jolt build
```

## Configuration Files

### Jolt.toml
Main project configuration file.

**Location:** Project root

**See:** [Jolt.toml Reference](jolt-toml-reference.md)

### .jolt/
Jolt's working directory (created automatically).

**Location:** Project root

**Contents:**
- `cache/` - Build cache
- `repository/` - Downloaded dependencies (symlinked to `~/.jolt/repository`)

**Note:** Add `.jolt/` to `.gitignore`

## Command Chaining

Chain commands with shell operators:

```bash
# Build and run
jolt build && jolt run

# Clean, build, and test
jolt clean && jolt build && jolt test

# Package if tests pass
jolt test && jolt package
```

## Workspace Commands

Commands work across workspace members:

```bash
# Build all workspace members
jolt build

# Build specific member
jolt build --package service-a

# Test all members
jolt test

# Test specific member
jolt test --package common

# Package all members
jolt package
```

**See also:** [Setup Workspaces](../how-to/setup-workspaces.md)

## Tips and Tricks

### Faster Builds

Use incremental compilation (default):
```bash
jolt build  # Only rebuilds changed files
```

### Verbose Output

Enable debug logging:
```bash
export JOLT_LOG_LEVEL=DEBUG
jolt build
```

### Build in Watch Mode (Coming in v0.3.0)

Auto-rebuild on file changes:
```bash
jolt watch
```

### Format Code (Coming in v0.3.0)

Format Java code:
```bash
jolt fmt
```

## Common Workflows

### Development Workflow
```bash
# Initial setup
jolt new my-app
cd my-app

# Development cycle
jolt build
jolt run
jolt test

# Make changes...
jolt build  # Incremental build
jolt test
```

### Release Workflow
```bash
# Update version in Jolt.toml
vim Jolt.toml

# Clean build and test
jolt clean
jolt build
jolt test

# Package for distribution
jolt package

# Optional: Create native image
jolt native-build
```

### CI/CD Workflow
```bash
#!/bin/bash
set -e

jolt build
jolt test
jolt package

# Upload artifacts
cp target/*.jar dist/
```

## See Also

- **[Jolt.toml Reference](jolt-toml-reference.md)** - Configuration file reference
- **[How-To Guides](../how-to/)** - Task-oriented guides
- **[Troubleshooting](../troubleshooting.md)** - Common issues and solutions
