# How to Migrate from Maven

This guide shows you how to migrate an existing Maven project to Jolt.

## Automated Migration (Recommended)

The fastest way to migrate is using the `jolt migrate maven` command:

```bash
cd your-maven-project
jolt migrate maven
```

This automatically:
- Parses your `pom.xml`
- Extracts dependencies, build configuration, and metadata
- Generates `Jolt.toml`
- Backs up `pom.xml` to `pom.xml.bak`

### Preview Migration

See what will be migrated without modifying files:

```bash
jolt migrate maven --dry-run
```

### Keep pom.xml

Keep your original `pom.xml`:

```bash
jolt migrate maven --keep-pom
```

## Manual Migration

If you prefer manual migration or need to understand the process:

## Step-by-Step Migration

### 1. Analyze Your Maven Project

Review your `pom.xml`:

```xml
<project>
    <groupId>com.example</groupId>
    <artifactId>my-app</artifactId>
    <version>1.0.0</version>

    <dependencies>
        <dependency>
            <groupId>com.google.guava</groupId>
            <artifactId>guava</artifactId>
            <version>32.1.3-jre</version>
        </dependency>
    </dependencies>
</project>
```

### 2. Create Jolt.toml

Convert to Jolt format:

```toml
[package]
name = "my-app"
version = "1.0.0"

[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

### 3. Test the Build

```bash
jolt build
jolt test
```

## Configuration Mapping

### Project Metadata

**Maven (pom.xml):**
```xml
<groupId>com.example</groupId>
<artifactId>my-app</artifactId>
<version>1.0.0</version>
<description>My Application</description>
```

**Jolt (Jolt.toml):**
```toml
[package]
name = "my-app"
version = "1.0.0"
description = "My Application"
```

### Dependencies

**Maven:**
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <version>3.2.0</version>
    </dependency>

    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.1</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

**Jolt:**
```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"

[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

### Build Configuration

**Maven:**
```xml
<build>
    <sourceDirectory>src/main/java</sourceDirectory>
    <outputDirectory>target/classes</outputDirectory>

    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <configuration>
                <source>21</source>
                <target>21</target>
            </configuration>
        </plugin>
    </plugins>
</build>
```

**Jolt:**
```toml
[build]
source-dir = "src/main/java"
output-dir = "target"
java-version = 21
```

### Properties

**Maven:**
```xml
<properties>
    <spring.version>3.2.0</spring.version>
    <java.version>21</java.version>
</properties>
```

**Jolt:**
```toml
[versions]
spring-boot = "3.2.0"

[build]
java-version = 21
```

## Command Mapping

| Maven Command | Jolt Command | Description |
|---------------|--------------|-------------|
| `mvn clean` | `jolt clean` | Clean build artifacts |
| `mvn compile` | `jolt build` | Compile project |
| `mvn test` | `jolt test` | Run tests |
| `mvn package` | `jolt package` | Create JAR |
| `mvn install` | N/A | Jolt caches automatically |
| `mvn exec:java` | `jolt run` | Run application |
| `mvn dependency:tree` | `jolt deps --tree` | Show dependencies |

## Common Patterns

### Spring Boot

**Maven:**
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.0</version>
</parent>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

**Jolt:**
```toml
[package]
name = "my-app"
version = "0.1.0"
main-class = "com.example.Application"

[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
```

### Multi-Module Projects

**Maven:** Uses parent/child POMs and modules

**Jolt:** Uses workspaces

```toml
[workspace]
members = ["common", "service-a", "service-b"]
```

See [Setup Workspaces](setup-workspaces.md) for details.

## Migration Checklist

- [ ] Create `Jolt.toml` from `pom.xml`
- [ ] Convert dependencies
- [ ] Set build configuration
- [ ] Test with `jolt build`
- [ ] Run tests with `jolt test`
- [ ] Update CI/CD pipelines
- [ ] Update documentation
- [ ] Remove `pom.xml` (optional)

## Keeping Both

You can keep both Maven and Jolt:

```
my-project/
├── pom.xml          # For Maven users
├── Jolt.toml        # For Jolt users
└── src/
```

## Limitations

Jolt doesn't support:
- Maven plugins (use Java code instead)
- Complex build lifecycles
- Maven repositories other than Maven Central (coming in v0.4.0)

## What's Next?

- **[Creating Java Apps](create-java-app.md)** - Create new Jolt projects
- **[Managing Dependencies](manage-dependencies.md)** - Dependency management
- **[Setup Workspaces](setup-workspaces.md)** - Multi-module projects
- **[Reference: Jolt.toml](../reference/jolt-toml-reference.md)** - Complete configuration

## Additional Resources

- [Maven POM Reference](https://maven.apache.org/pom.html)
- [Maven to Cargo Migration](https://doc.rust-lang.org/cargo/) - Similar migration pattern
