# How to Migrate from Gradle

This guide shows you how to migrate an existing Gradle project to Jolt.

## Automated Migration (Recommended)

The fastest way to migrate is using the `jolt migrate gradle` command:

```bash
cd your-gradle-project
jolt migrate gradle
```

This automatically:
- Parses your `build.gradle` (or `build.gradle.kts`)
- Extracts dependencies, build configuration, and metadata
- Generates `Jolt.toml`
- Backs up `build.gradle` to `build.gradle.bak`

### Preview Migration

See what will be migrated without modifying files:

```bash
jolt migrate gradle --dry-run
```

### Kotlin DSL

For Kotlin DSL projects:

```bash
jolt migrate gradle --kotlin
```

### Keep build.gradle

Keep your original `build.gradle`:

```bash
jolt migrate gradle --keep-gradle
```

## Manual Migration

If you prefer manual migration or need to understand the process:

## Step-by-Step Migration

### 1. Analyze Your Gradle Project

Review your `build.gradle`:

```groovy
plugins {
    id 'java'
}

group = 'com.example'
version = '1.0.0'

dependencies {
    implementation 'com.google.guava:guava:32.1.3-jre'
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.1'
}
```

### 2. Create Jolt.toml

Convert to Jolt format:

```toml
[package]
name = "my-app"
version = "1.0.0"

[dependencies]
"com.google.guava:guava" = "32.1.3-jre"

[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

### 3. Test the Build

```bash
jolt build
jolt test
```

## Configuration Mapping

### Project Metadata

**Gradle (build.gradle):**
```groovy
group = 'com.example'
version = '1.0.0'
description = 'My Application'
```

**Jolt (Jolt.toml):**
```toml
[package]
name = "my-app"
version = "1.0.0"
description = "My Application"
```

### Dependencies

**Gradle (Groovy):**
```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web:3.2.0'
    compileOnly 'org.projectlombok:lombok:1.18.30'
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.1'
}
```

**Gradle (Kotlin DSL):**
```kotlin
dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web:3.2.0")
    compileOnly("org.projectlombok:lombok:1.18.30")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
}
```

**Jolt:**
```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.projectlombok:lombok" = "1.18.30"

[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

### Java Version

**Gradle:**
```groovy
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
```

**Jolt:**
```toml
[build]
java-version = 21
```

### Source Directories

**Gradle:**
```groovy
sourceSets {
    main {
        java {
            srcDirs = ['src/main/java']
        }
        resources {
            srcDirs = ['src/main/resources']
        }
    }
}
```

**Jolt:**
```toml
[build]
source-dir = "src/main/java"
resource-dir = "src/main/resources"
```

### Compiler Options

**Gradle:**
```groovy
tasks.withType(JavaCompile) {
    options.compilerArgs += ['-parameters', '-Xlint:unchecked']
}
```

**Jolt:**
```toml
[build]
compiler-args = ["-parameters", "-Xlint:unchecked"]
```

## Command Mapping

| Gradle Command | Jolt Command | Description |
|----------------|--------------|-------------|
| `gradle clean` | `jolt clean` | Clean build artifacts |
| `gradle build` | `jolt build` | Compile project |
| `gradle test` | `jolt test` | Run tests |
| `gradle jar` | `jolt package` | Create JAR |
| `gradle run` | `jolt run` | Run application |
| `gradle dependencies` | `jolt deps --tree` | Show dependencies |

## Common Patterns

### Spring Boot

**Gradle:**
```groovy
plugins {
    id 'org.springframework.boot' version '3.2.0'
    id 'io.spring.dependency-management' version '1.1.4'
    id 'java'
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

**Jolt:**
```toml
[package]
name = "my-app"
version = "0.1.0"
main-class = "com.example.Application"

[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"

[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### Multi-Project Builds

**Gradle:** Uses `settings.gradle` and subprojects

```groovy
// settings.gradle
include 'common', 'service-a', 'service-b'

// build.gradle
subprojects {
    apply plugin: 'java'
}
```

**Jolt:** Uses workspaces

```toml
[workspace]
members = ["common", "service-a", "service-b"]
```

See [Setup Workspaces](setup-workspaces.md) for details.

### Custom Tasks

**Gradle tasks don't translate directly.** Jolt focuses on simplicity.

**Gradle:**
```groovy
task myCustomTask {
    doLast {
        println 'Custom task'
    }
}
```

**Jolt:** Use shell scripts or Java code instead

```bash
#!/bin/bash
# custom-task.sh
echo "Custom task"
```

## Dependency Configuration Mapping

| Gradle | Jolt | Description |
|--------|------|-------------|
| `implementation` | `[dependencies]` | Runtime dependency |
| `compileOnly` | `[dependencies]` | Compile-time only |
| `testImplementation` | `[dependencies.test]` | Test dependency |
| `runtimeOnly` | `[dependencies]` | Runtime only |

## Migration Checklist

- [ ] Create `Jolt.toml` from `build.gradle`
- [ ] Convert all dependencies
- [ ] Set Java version
- [ ] Configure compiler options
- [ ] Test with `jolt build`
- [ ] Run tests with `jolt test`
- [ ] Update CI/CD pipelines
- [ ] Remove `build.gradle` and `settings.gradle` (optional)

## Keeping Both

You can keep both Gradle and Jolt:

```
my-project/
├── build.gradle     # For Gradle users
├── Jolt.toml        # For Jolt users
└── src/
```

## Limitations

Jolt doesn't support:
- Gradle plugins
- Custom task definitions
- Complex build logic (use scripts instead)
- Build variants

## Examples

### Simple Application

**Gradle:**
```groovy
plugins {
    id 'application'
}

application {
    mainClass = 'com.example.Main'
}

dependencies {
    implementation 'com.google.guava:guava:32.1.3-jre'
}
```

**Jolt:**
```toml
[package]
name = "my-app"
version = "1.0.0"
main-class = "com.example.Main"

[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

### Library Project

**Gradle:**
```groovy
plugins {
    id 'java-library'
}

java {
    withJavadocJar()
    withSourcesJar()
}
```

**Jolt:**
```bash
jolt new my-library --lib
```

## What's Next?

- **[Creating Java Apps](create-java-app.md)** - Create new Jolt projects
- **[Managing Dependencies](manage-dependencies.md)** - Dependency management
- **[Setup Workspaces](setup-workspaces.md)** - Multi-project builds
- **[Reference: Jolt.toml](../reference/jolt-toml-reference.md)** - Complete configuration

## Additional Resources

- [Gradle Build Script Basics](https://docs.gradle.org/current/userguide/tutorial_using_tasks.html)
- [Gradle Dependency Management](https://docs.gradle.org/current/userguide/dependency_management.html)
