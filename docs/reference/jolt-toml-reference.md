# Jolt.toml Reference

Complete specification for the `Jolt.toml` configuration file.

## File Format

Jolt.toml uses [TOML format](https://toml.io/) - a minimal configuration file format that's easy to read.

## Sections

- **[package]** - Project metadata
- **[build]** - Build configuration
- **[dependencies]** - Runtime dependencies
- **[dependencies.test]** - Test dependencies
- **[workspace]** - Workspace configuration (monorepos)

## [package] Section

Project metadata and identification.

### name
- **Type**: String
- **Required**: Yes
- **Description**: Project name

```toml
[package]
name = "my-app"
```

### version
- **Type**: String
- **Required**: Yes
- **Format**: Semantic versioning (e.g., "1.0.0")
- **Description**: Project version

```toml
[package]
version = "1.0.0"
```

### description
- **Type**: String
- **Required**: No
- **Description**: Short project description

```toml
[package]
description = "My awesome Java application"
```

### authors
- **Type**: Array of strings
- **Required**: No
- **Description**: List of project authors

```toml
[package]
authors = ["John Doe <john@example.com>", "Jane Smith"]
```

### license
- **Type**: String
- **Required**: No
- **Description**: License identifier (SPDX format recommended)

```toml
[package]
license = "MIT"
```

### main-class
- **Type**: String
- **Required**: No (required for `jolt run`)
- **Description**: Fully qualified main class name

```toml
[package]
main-class = "com.example.Main"
```

### Complete [package] Example

```toml
[package]
name = "my-app"
version = "1.0.0"
description = "My awesome application"
authors = ["John Doe <john@example.com>"]
license = "MIT"
main-class = "com.example.Main"
```

## [build] Section

Build configuration and compiler settings.

### source-dir
- **Type**: String
- **Default**: `"src/main/java"`
- **Description**: Main source directory

```toml
[build]
source-dir = "src/main/java"
```

### test-dir
- **Type**: String
- **Default**: `"src/test/java"`
- **Description**: Test source directory

```toml
[build]
test-dir = "src/test/java"
```

### resource-dir
- **Type**: String
- **Default**: `"src/main/resources"`
- **Description**: Resource directory

```toml
[build]
resource-dir = "src/main/resources"
```

### output-dir
- **Type**: String
- **Default**: `"target"`
- **Description**: Build output directory

```toml
[build]
output-dir = "target"
```

### java-version
- **Type**: Integer
- **Default**: `21`
- **Description**: Java version for source and target compatibility

```toml
[build]
java-version = 21
```

### compiler-args
- **Type**: Array of strings
- **Default**: `[]`
- **Description**: Additional arguments passed to javac

```toml
[build]
compiler-args = [
    "-parameters",
    "-Xlint:unchecked",
    "-Xlint:deprecation"
]
```

### annotation-processors
- **Type**: Array of strings
- **Default**: `[]`
- **Description**: Fully qualified annotation processor class names

```toml
[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor"
]
```

### generate-sources-dir
- **Type**: String
- **Default**: `"target/generated-sources"`
- **Description**: Directory for annotation processor generated sources

```toml
[build]
generate-sources-dir = "target/generated-sources"
```

### Complete [build] Example

```toml
[build]
source-dir = "src/main/java"
test-dir = "src/test/java"
resource-dir = "src/main/resources"
output-dir = "target"
java-version = 21
compiler-args = ["-parameters", "-Xlint:unchecked"]
annotation-processors = ["lombok.launch.AnnotationProcessorHider$AnnotationProcessor"]
generate-sources-dir = "target/generated-sources"
```

## [dependencies] Section

Runtime dependencies required by your application.

### Format

```toml
[dependencies]
"groupId:artifactId" = "version"
```

### Example

```toml
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
"org.apache.commons:commons-lang3" = "3.14.0"
"org.slf4j:slf4j-api" = "2.0.9"
```

### Version Specification

**Exact version** (recommended):
```toml
"com.google.guava:guava" = "32.1.3-jre"
```

**Version range** (not recommended):
```toml
"com.google.guava:guava" = "32.*"
```

### Dependency Features (Future)

Advanced dependency features (coming in v0.4.0):

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = {
    version = "3.2.0",
    exclude = ["org.springframework.boot:spring-boot-starter-tomcat"]
}
```

## [dependencies.test] Section

Dependencies only needed for testing.

### Format

Same as `[dependencies]`:

```toml
[dependencies.test]
"groupId:artifactId" = "version"
```

### Example

```toml
[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
"org.mockito:mockito-core" = "5.8.0"
"org.assertj:assertj-core" = "3.25.1"
```

## [workspace] Section

Configuration for multi-project workspaces (monorepos).

### members
- **Type**: Array of strings
- **Required**: Yes (for workspaces)
- **Description**: List of workspace member directories

```toml
[workspace]
members = [
    "common",
    "service-a",
    "service-b"
]
```

### exclude
- **Type**: Array of strings
- **Default**: `[]`
- **Description**: Directories to exclude from workspace

```toml
[workspace]
members = ["*"]
exclude = ["examples", "benchmarks"]
```

### Workspace Dependencies

Shared dependencies for all workspace members:

```toml
[workspace]
members = ["common", "service-a", "service-b"]

[workspace.dependencies]
"org.slf4j:slf4j-api" = "2.0.9"
"com.google.guava:guava" = "32.1.3-jre"

[workspace.dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

Members inherit workspace dependencies:

```toml
# In member's Jolt.toml
[dependencies]
workspace = true  # Inherits workspace dependencies
```

## Complete Examples

### Simple Application

```toml
[package]
name = "hello-world"
version = "0.1.0"
main-class = "com.example.Main"

[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

### Spring Boot Application

```toml
[package]
name = "my-api"
version = "1.0.0"
description = "REST API service"
main-class = "com.example.Application"

[build]
java-version = 21

[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"
"org.postgresql:postgresql" = "42.7.1"

[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### Quarkus Microservice

```toml
[package]
name = "my-service"
version = "1.0.0"
main-class = "io.quarkus.runner.GeneratedMain"

[dependencies]
"io.quarkus:quarkus-resteasy-reactive-jackson" = "3.20.0"
"io.quarkus:quarkus-hibernate-orm-panache" = "3.20.0"
"io.quarkus:quarkus-jdbc-postgresql" = "3.20.0"

[dependencies.test]
"io.quarkus:quarkus-junit5" = "3.20.0"
"io.rest-assured:rest-assured" = "5.4.0"
```

### Library with Annotation Processors

```toml
[package]
name = "my-library"
version = "0.1.0"
description = "Reusable library"

[build]
java-version = 21
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
    "org.mapstruct.ap.MappingProcessor"
]
compiler-args = ["-parameters"]

[dependencies]
"org.projectlombok:lombok" = "1.18.30"
"org.mapstruct:mapstruct" = "1.5.5.Final"

[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
"org.assertj:assertj-core" = "3.25.1"
```

### Workspace (Monorepo)

**Root Jolt.toml:**
```toml
[workspace]
members = [
    "common",
    "user-service",
    "order-service"
]

[workspace.dependencies]
"org.slf4j:slf4j-api" = "2.0.9"
"com.google.guava:guava" = "32.1.3-jre"

[workspace.dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

**Member Jolt.toml (user-service/Jolt.toml):**
```toml
[package]
name = "user-service"
version = "0.1.0"
main-class = "com.example.UserService"

[dependencies]
"common" = { path = "../common" }
workspace = true  # Inherits workspace dependencies
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
```

## Environment Variables

Jolt.toml supports environment variable substitution:

```toml
[package]
version = "${PROJECT_VERSION}"

[dependencies]
"com.example:my-lib" = "${LIB_VERSION}"
```

Set environment variables:

```bash
export PROJECT_VERSION=1.0.0
export LIB_VERSION=2.3.0
jolt build
```

## Comments

TOML supports comments with `#`:

```toml
[package]
name = "my-app"  # Project name
version = "1.0.0"

# Runtime dependencies
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"  # Utility library
```

## Best Practices

### 1. Use Exact Versions

```toml
# ✅ Good
"com.google.guava:guava" = "32.1.3-jre"

# ❌ Avoid
"com.google.guava:guava" = "32.*"
```

### 2. Organize Dependencies

Group related dependencies:

```toml
[dependencies]
# Spring Boot
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"

# Database
"org.postgresql:postgresql" = "42.7.1"

# Utilities
"com.google.guava:guava" = "32.1.3-jre"
```

### 3. Document Configuration

Add comments explaining non-obvious choices:

```toml
[build]
# Use Java 21 for virtual threads and pattern matching
java-version = 21

# Enable parameter names for better debugging
compiler-args = ["-parameters"]
```

### 4. Keep Test Dependencies Separate

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"

[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

## Validation

Jolt validates your configuration on build. Common errors:

### Missing Required Fields

```
Error: Missing required field 'name' in [package] section
```

### Invalid Version Format

```
Error: Invalid version format '1.x'. Use semantic versioning (e.g., '1.0.0')
```

### Invalid Dependency Format

```
Error: Invalid dependency format. Use 'groupId:artifactId' = 'version'
```

## See Also

- **[Command Reference](command-reference.md)** - All Jolt commands
- **[Managing Dependencies](../how-to/manage-dependencies.md)** - Dependency management guide
- **[Setup Workspaces](../how-to/setup-workspaces.md)** - Workspace configuration guide
- **[TOML Specification](https://toml.io/)** - TOML format details
