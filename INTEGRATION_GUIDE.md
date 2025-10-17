# Framework Integration Guide

This guide explains how to use Jolt with popular Java frameworks and tools.

## Table of Contents

- [Spring Boot](#spring-boot)
- [Quarkus](#quarkus)
- [GraalVM Native Image](#graalvm-native-image)
- [Common Patterns](#common-patterns)
- [Migration from Maven/Gradle](#migration-from-mavengradle)

---

## Spring Boot

### Quick Start

Create a new Spring Boot project:
```bash
jolt new my-spring-app --spring-boot
cd my-spring-app
jolt run
```

### Manual Setup

If you have an existing project, add Spring Boot dependencies to your `Jolt.toml`:

```toml
[package]
name = "my-spring-app"
version = "0.1.0"
main-class = "com.example.Application"

[build]
java-version = 21

[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"

[dev-dependencies]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### Project Structure

```
my-spring-app/
├── Jolt.toml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       ├── Application.java
│   │   │       └── controller/
│   │   │           └── HelloController.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/example/
│               └── ApplicationTests.java
```

### Application.java

```java
package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.java, args);
    }
}
```

### REST Controller Example

```java
package com.example.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Jolt + Spring Boot!";
    }
}
```

### Building and Running

```bash
# Development mode
jolt run

# Build executable JAR
jolt package --uber

# Run the JAR
java -jar target/my-spring-app-0.1.0-jar-with-dependencies.jar
```

### Testing

```bash
jolt test
```

### Common Spring Boot Dependencies

Add these with `jolt add`:

```bash
# Web applications
jolt add org.springframework.boot:spring-boot-starter-web:3.2.0

# Data JPA
jolt add org.springframework.boot:spring-boot-starter-data-jpa:3.2.0

# Security
jolt add org.springframework.boot:spring-boot-starter-security:3.2.0

# Actuator (monitoring)
jolt add org.springframework.boot:spring-boot-starter-actuator:3.2.0

# Validation
jolt add org.springframework.boot:spring-boot-starter-validation:3.2.0
```

---

## Quarkus

### Quick Start

Create a new Quarkus project:
```bash
jolt new my-quarkus-app --quarkus
cd my-quarkus-app
jolt run
```

### Manual Setup

Add Quarkus dependencies to your `Jolt.toml`:

```toml
[package]
name = "my-quarkus-app"
version = "0.1.0"
main-class = "io.quarkus.runner.GeneratedMain"

[build]
java-version = 21

[dependencies]
"io.quarkus:quarkus-resteasy-reactive" = "3.20.0"
"io.quarkus:quarkus-arc" = "3.20.0"

[dev-dependencies]
"io.quarkus:quarkus-junit5" = "3.20.0"
"io.rest-assured:rest-assured" = "5.3.0"
```

### Project Structure

```
my-quarkus-app/
├── Jolt.toml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       └── GreetingResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/example/
│               └── GreetingResourceTest.java
```

### REST Resource Example

```java
package com.example;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/hello")
public class GreetingResource {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from Jolt + Quarkus!";
    }
}
```

### Building and Running

```bash
# Development mode
jolt run

# Build JAR
jolt package --uber

# Build native image
jolt native-build
```

### Common Quarkus Extensions

```bash
# RESTEasy Reactive (REST APIs)
jolt add io.quarkus:quarkus-resteasy-reactive:3.20.0

# Hibernate ORM with Panache
jolt add io.quarkus:quarkus-hibernate-orm-panache:3.20.0

# PostgreSQL driver
jolt add io.quarkus:quarkus-jdbc-postgresql:3.20.0

# SmallRye Health (health checks)
jolt add io.quarkus:quarkus-smallrye-health:3.20.0

# OpenAPI/Swagger
jolt add io.quarkus:quarkus-smallrye-openapi:3.20.0
```

---

## GraalVM Native Image

GraalVM allows you to compile Java applications into native executables for faster startup and lower memory usage.

### Prerequisites

1. Install GraalVM:
```bash
# Using SDKMAN
sdk install java 21-graalce

# Or download from https://www.graalvm.org/
```

2. Verify installation:
```bash
java -version  # Should show GraalVM
native-image --version
```

### Building Native Images

#### Basic Configuration

Add to your `Jolt.toml`:

```toml
[build.native]
enable = true
reflect-config = "src/main/resources/META-INF/native-image"
```

#### Build Command

```bash
jolt native-build
```

This creates a native executable in `target/` (e.g., `my-app-native`).

### Reflection Configuration

Many frameworks use reflection, which requires configuration for native images.

#### Auto-Generate with Tracing Agent

1. Run your app with the agent:
```bash
java -agentlib:native-image-agent=config-output-dir=src/main/resources/META-INF/native-image \
     -jar target/my-app-0.1.0-jar-with-dependencies.jar
```

2. Exercise all code paths (make HTTP requests, run all features)

3. Stop the application (the agent saves configuration files)

4. Build native image:
```bash
jolt native-build
```

#### Manual Configuration

Create `src/main/resources/META-INF/native-image/reflect-config.json`:

```json
[
  {
    "name": "com.example.MyClass",
    "allDeclaredConstructors": true,
    "allPublicConstructors": true,
    "allDeclaredMethods": true,
    "allPublicMethods": true,
    "allDeclaredFields": true,
    "allPublicFields": true
  }
]
```

### Framework-Specific Native Image Support

#### Spring Boot Native

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.experimental:spring-native" = "0.12.1"

[build.native]
enable = true
```

Spring Boot 3+ has built-in native image support.

#### Quarkus Native

Quarkus has excellent native image support out of the box:

```bash
jolt native-build
```

No additional configuration needed for most use cases!

### Running Native Executables

```bash
# Run the native executable
./target/my-app-native

# Compare startup times
time ./target/my-app-native        # ~0.05s
time java -jar target/my-app.jar   # ~2.5s
```

### Troubleshooting Native Images

#### Missing Reflection Configuration

Error: `NoSuchMethodException` or `ClassNotFoundException`

Solution: Add classes to `reflect-config.json` or use tracing agent.

#### Resource Files Not Found

Create `resource-config.json`:

```json
{
  "resources": {
    "includes": [
      {"pattern": "application.properties"},
      {"pattern": ".*\\.xml"},
      {"pattern": ".*\\.json"}
    ]
  }
}
```

#### JNI Issues

Create `jni-config.json` for native libraries.

---

## Common Patterns

### Multi-Module Projects

For microservices or multi-module applications:

**Root Jolt.toml:**
```toml
[workspace]
members = [
    "backend",
    "frontend",
    "common"
]

[workspace.dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

**backend/Jolt.toml:**
```toml
[package]
name = "backend"
version = "0.1.0"
main-class = "com.example.backend.Application"

[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
```

Build all:
```bash
jolt build
```

Build specific module:
```bash
jolt build -p backend
```

### Environment-Specific Configuration

Use profiles in your `Jolt.toml`:

```toml
[profiles.dev]
java-version = 21
compiler-args = ["-g"]  # Debug info

[profiles.prod]
java-version = 21
compiler-args = ["-O"]  # Optimization
```

Build with profile:
```bash
jolt build --profile prod
```

### Custom Build Steps

For projects requiring additional build steps (e.g., frontend compilation), create a build script:

**build.sh:**
```bash
#!/bin/bash
# Build frontend
cd frontend && npm run build

# Build backend with Jolt
cd ../backend && jolt build

# Package everything
jolt package --uber
```

---

## Migration from Maven/Gradle

### From Maven

**Maven pom.xml:**
```xml
<dependencies>
    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.10.1</version>
    </dependency>
</dependencies>
```

**Jolt.toml:**
```toml
[dependencies]
"com.google.code.gson:gson" = "2.10.1"
```

### From Gradle

**Gradle build.gradle:**
```groovy
dependencies {
    implementation 'com.google.code.gson:gson:2.10.1'
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.1'
}
```

**Jolt.toml:**
```toml
[dependencies]
"com.google.code.gson:gson" = "2.10.1"

[dev-dependencies]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

### Migration Checklist

1. ✅ Create `Jolt.toml` with `jolt init`
2. ✅ Copy dependencies from pom.xml or build.gradle
3. ✅ Set main class in `[package]` section
4. ✅ Build project: `jolt build`
5. ✅ Run tests: `jolt test`
6. ✅ Test packaging: `jolt package`
7. ✅ Update CI/CD to use Jolt commands

### Command Mapping

| Maven | Gradle | Jolt |
|-------|--------|------|
| `mvn compile` | `gradle build` | `jolt build` |
| `mvn test` | `gradle test` | `jolt test` |
| `mvn clean` | `gradle clean` | `jolt clean` |
| `mvn exec:java` | `gradle run` | `jolt run` |
| `mvn package` | `gradle jar` | `jolt package` |
| Edit pom.xml | Edit build.gradle | `jolt add ...` |

---

## Best Practices

### Dependency Management

- Use `Jolt.lock` for reproducible builds (commit to version control)
- Specify exact versions for production dependencies
- Use `jolt update` to update dependencies and lock file

### Project Organization

- Follow standard Maven/Gradle directory structure
- Use workspaces for multi-module projects
- Keep `Jolt.toml` simple and readable

### CI/CD Integration

GitHub Actions example:

```yaml
name: Build
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
      - name: Install Jolt
        run: |
          wget https://github.com/jolt-build/jolt/releases/latest/download/jolt
          chmod +x jolt
          sudo mv jolt /usr/local/bin/
      - name: Build
        run: jolt build
      - name: Test
        run: jolt test
      - name: Package
        run: jolt package
```

---

## Troubleshooting

### Issue: "Jolt.toml not found"

Make sure you're in the project root directory or run `jolt init` to create one.

### Issue: Dependency resolution fails

Check your internet connection and Maven Central availability. Try:
```bash
jolt update --force
```

### Issue: Build fails with compilation errors

Check Java version compatibility:
```bash
java -version
```

Ensure it matches `java-version` in `Jolt.toml`.

### Issue: Native image build fails

Ensure GraalVM is installed and in your PATH:
```bash
native-image --version
```

Generate reflection configuration with the tracing agent (see GraalVM section).

---

## Additional Resources

- [Jolt README](README.md) - Main documentation
- [Jolt Quickstart](QUICKSTART.md) - Getting started
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Quarkus Guide](https://quarkus.io/guides/)
- [GraalVM Native Image Guide](https://www.graalvm.org/latest/reference-manual/native-image/)

---

## Getting Help

- GitHub Issues: [Report bugs or request features](https://github.com/jolt-build/jolt/issues)
- GitHub Discussions: [Ask questions](https://github.com/jolt-build/jolt/discussions)

Happy building with Jolt! ⚡
