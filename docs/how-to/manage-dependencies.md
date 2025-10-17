# How to Manage Dependencies

This guide shows you how to add, manage, and optimize dependencies in your Jolt projects.

## Quick Start

Add a dependency to your `Jolt.toml`:

```toml
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

Build your project:

```bash
jolt build
```

Jolt automatically downloads dependencies from Maven Central.

## Understanding Dependencies

Dependencies are external libraries your project needs. They're defined in `Jolt.toml` using Maven coordinates:

```
"groupId:artifactId" = "version"
```

Example:

```toml
[dependencies]
"org.apache.commons:commons-lang3" = "3.14.0"
```

## Adding Dependencies

### 1. Find the Dependency

Search [Maven Central](https://search.maven.org/):

```
https://search.maven.org/search?q=g:org.apache.commons+AND+a:commons-lang3
```

Or use MVNRepository:

```
https://mvnrepository.com/artifact/org.apache.commons/commons-lang3
```

### 2. Add to Jolt.toml

Copy the coordinates to your `Jolt.toml`:

```toml
[dependencies]
"org.apache.commons:commons-lang3" = "3.14.0"
"com.google.code.gson:gson" = "2.10.1"
"org.slf4j:slf4j-api" = "2.0.9"
```

### 3. Build

```bash
jolt build
```

Jolt downloads dependencies to `~/.jolt/repository/`.

## Dependency Types

### Runtime Dependencies

Normal dependencies needed at runtime:

```toml
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
"org.postgresql:postgresql" = "42.7.1"
```

### Test Dependencies

Dependencies only needed for tests:

```toml
[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
"org.mockito:mockito-core" = "5.8.0"
"org.assertj:assertj-core" = "3.25.1"
```

Test dependencies are only included when running `jolt test`, not in the final package.

## Dependency Scopes

Jolt uses two scopes:

### compile (default)

For runtime and compilation:

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
```

### test

For testing only:

```toml
[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

## Viewing Dependencies

### List All Dependencies

```bash
jolt deps
```

Output:

```
Dependencies for my-app v0.1.0
├─ com.google.guava:guava:32.1.3-jre
├─ org.postgresql:postgresql:42.7.1
└─ org.slf4j:slf4j-api:2.0.9

Test Dependencies:
├─ org.junit.jupiter:junit-jupiter:5.10.1
└─ org.mockito:mockito-core:5.8.0
```

### Dependency Tree

See the full dependency tree including transitive dependencies:

```bash
jolt deps --tree
```

Output:

```
my-app v0.1.0
├─ com.google.guava:guava:32.1.3-jre
│  ├─ com.google.code.findbugs:jsr305:3.0.2
│  ├─ org.checkerframework:checker-qual:3.37.0
│  └─ com.google.errorprone:error_prone_annotations:2.21.1
├─ org.postgresql:postgresql:42.7.1
└─ org.slf4j:slf4j-api:2.0.9
```

## Common Dependencies

### Web Frameworks

#### Spring Boot

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"

[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

#### Quarkus

```toml
[dependencies]
"io.quarkus:quarkus-resteasy-reactive-jackson" = "3.20.0"
"io.quarkus:quarkus-hibernate-orm-panache" = "3.20.0"

[dependencies.test]
"io.quarkus:quarkus-junit5" = "3.20.0"
"io.rest-assured:rest-assured" = "5.4.0"
```

### Database Drivers

```toml
[dependencies]
# PostgreSQL
"org.postgresql:postgresql" = "42.7.1"

# MySQL
"com.mysql:mysql-connector-j" = "8.2.0"

# H2 (embedded)
"com.h2database:h2" = "2.2.224"

# MongoDB
"org.mongodb:mongodb-driver-sync" = "4.11.1"
```

### Testing

```toml
[dependencies.test]
# JUnit 5
"org.junit.jupiter:junit-jupiter" = "5.10.1"

# Mockito
"org.mockito:mockito-core" = "5.8.0"
"org.mockito:mockito-junit-jupiter" = "5.8.0"

# AssertJ
"org.assertj:assertj-core" = "3.25.1"

# REST Assured
"io.rest-assured:rest-assured" = "5.4.0"
```

### Logging

```toml
[dependencies]
# SLF4J API
"org.slf4j:slf4j-api" = "2.0.9"

# Logback (implementation)
"ch.qos.logback:logback-classic" = "1.4.14"

# Log4j 2
"org.apache.logging.log4j:log4j-core" = "2.22.0"
"org.apache.logging.log4j:log4j-slf4j2-impl" = "2.22.0"
```

### JSON Processing

```toml
[dependencies]
# Gson
"com.google.code.gson:gson" = "2.10.1"

# Jackson
"com.fasterxml.jackson.core:jackson-databind" = "2.16.0"

# JSON-B
"org.eclipse:yasson" = "3.0.3"
```

### HTTP Clients

```toml
[dependencies]
# OkHttp
"com.squareup.okhttp3:okhttp" = "4.12.0"

# Apache HttpClient
"org.apache.httpcomponents.client5:httpclient5" = "5.3"

# Java HTTP Client (built-in, no dependency needed)
```

### Utilities

```toml
[dependencies]
# Apache Commons Lang
"org.apache.commons:commons-lang3" = "3.14.0"

# Apache Commons IO
"commons-io:commons-io" = "2.15.1"

# Guava
"com.google.guava:guava" = "32.1.3-jre"

# Lombok
"org.projectlombok:lombok" = "1.18.30"
```

## Version Management

### Exact Versions

Specify exact versions (recommended):

```toml
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

### Semantic Versioning

Jolt supports semantic version ranges:

```toml
[dependencies]
# Any 32.x.x version
"com.google.guava:guava" = "32.*"

# Any 3.x version
"org.slf4j:slf4j-api" = "3.*"
```

**Note**: Using exact versions is recommended for reproducible builds.

### Version Variables

Define versions as variables:

```toml
[versions]
spring-boot = "3.2.0"
junit = "5.10.1"

[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "{spring-boot}"
"org.springframework.boot:spring-boot-starter-data-jpa" = "{spring-boot}"

[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "{junit}"
```

## Dependency Exclusions

Exclude transitive dependencies:

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = { version = "3.2.0", exclude = ["org.springframework.boot:spring-boot-starter-logging"] }
```

## Bill of Materials (BOM)

Import BOMs to manage versions:

```toml
[dependencies.bom]
"org.springframework.boot:spring-boot-dependencies" = "3.2.0"

[dependencies]
# Version inherited from BOM
"org.springframework.boot:spring-boot-starter-web" = "bom"
"org.springframework.boot:spring-boot-starter-data-jpa" = "bom"
```

## Repository Configuration

### Maven Central (default)

Jolt uses Maven Central by default. No configuration needed.

### Custom Repositories

Add custom Maven repositories:

```toml
[repositories]
spring-milestones = "https://repo.spring.io/milestone"
jitpack = "https://jitpack.io"
```

### Private Repositories

Configure authentication:

```toml
[repositories]
private-repo = { url = "https://repo.company.com/maven", username = "${MAVEN_USER}", password = "${MAVEN_PASSWORD}" }
```

Set environment variables:

```bash
export MAVEN_USER=myuser
export MAVEN_PASSWORD=mypass
jolt build
```

## Dependency Cache

### Cache Location

Dependencies are cached in:

```
~/.jolt/repository/
```

### Clear Cache

Clear downloaded dependencies:

```bash
rm -rf ~/.jolt/repository
jolt build
```

### Cache Size

Check cache size:

```bash
du -sh ~/.jolt/repository
```

## Optimization

### Minimize Dependencies

Only include what you need:

```bash
# Review dependencies
jolt deps --tree

# Remove unused dependencies
```

### Choose Smaller Libraries

Compare alternatives:

```toml
# Instead of Guava (2.7 MB)
"com.google.guava:guava" = "32.1.3-jre"

# Consider Apache Commons (smaller)
"org.apache.commons:commons-lang3" = "3.14.0"  # 600 KB
```

### Exclude Unnecessary Transitive Dependencies

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = {
  version = "3.2.0",
  exclude = [
    "org.springframework.boot:spring-boot-starter-tomcat"
  ]
}

# Use Jetty instead
"org.springframework.boot:spring-boot-starter-jetty" = "3.2.0"
```

## Dependency Conflicts

### Version Conflicts

When multiple versions of the same dependency are requested, Jolt uses the highest version.

View conflicts:

```bash
jolt deps --tree
```

### Resolve Manually

Force a specific version:

```toml
[dependencies]
# Force specific version
"org.slf4j:slf4j-api" = "2.0.9"

[dependencies.resolutions]
# Override all transitive versions
"org.slf4j:slf4j-api" = "2.0.9"
```

## Security

### Check for Vulnerabilities

Use dependency-check:

```bash
# Install OWASP Dependency Check
wget https://github.com/jeremylong/DependencyCheck/releases/download/v9.0.0/dependency-check-9.0.0-release.zip
unzip dependency-check-9.0.0-release.zip

# Run scan
./dependency-check/bin/dependency-check.sh --project my-app --scan ~/.jolt/repository
```

### Update Dependencies

Keep dependencies up-to-date:

```bash
# Check for updates manually
# Visit https://mvnrepository.com/

# Update versions in Jolt.toml
vim Jolt.toml

# Rebuild
jolt clean
jolt build
```

## Best Practices

### 1. Use Exact Versions

```toml
# ✅ Good
"com.google.guava:guava" = "32.1.3-jre"

# ❌ Bad
"com.google.guava:guava" = "32.*"
```

### 2. Minimize Dependencies

Only add what you actually use.

### 3. Use Test Scope

Keep test dependencies separate:

```toml
[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

### 4. Document Why

Add comments for non-obvious dependencies:

```toml
[dependencies]
# Required for AWS S3 integration
"com.amazonaws:aws-java-sdk-s3" = "1.12.600"
```

### 5. Pin Versions in Production

Use exact versions for production:

```toml
[dependencies]
"org.postgresql:postgresql" = "42.7.1"  # Tested with this version
```

### 6. Review Transitive Dependencies

Check what your dependencies bring in:

```bash
jolt deps --tree
```

### 7. Regular Updates

Update dependencies regularly for security and bug fixes.

### 8. Test After Updates

Always test after updating dependencies:

```bash
jolt clean
jolt build
jolt test
```

## Troubleshooting

### Dependency Not Found

Check the coordinates:

```bash
# Search Maven Central
https://search.maven.org/
```

Verify the version exists:

```toml
# ❌ Wrong version
"com.google.guava:guava" = "32.9.9-jre"

# ✅ Correct version
"com.google.guava:guava" = "32.1.3-jre"
```

### Download Failures

Clear cache and retry:

```bash
rm -rf ~/.jolt/repository
jolt build
```

Check network connectivity:

```bash
curl -I https://repo1.maven.org/maven2/
```

### Version Conflicts

View dependency tree:

```bash
jolt deps --tree
```

Force specific version:

```toml
[dependencies.resolutions]
"org.slf4j:slf4j-api" = "2.0.9"
```

### ClassNotFoundException

Ensure dependency is in runtime scope:

```toml
[dependencies]
# ✅ Available at runtime
"com.google.guava:guava" = "32.1.3-jre"

[dependencies.test]
# ❌ Only available during tests
"com.google.guava:guava" = "32.1.3-jre"
```

## What's Next?

- **[Creating Java Apps](create-java-app.md)** - Create new projects
- **[Using Annotation Processors](use-annotation-processors.md)** - Add code generation
- **[Packaging for Deployment](package-for-deployment.md)** - Package with dependencies
- **[Tutorial: Adding Dependencies](../tutorials/02-adding-dependencies.md)** - Complete tutorial
- **[Reference: Jolt.toml](../reference/jolt-toml-reference.md)** - Full configuration reference

## Additional Resources

- [Maven Central Repository](https://search.maven.org/)
- [MVNRepository](https://mvnrepository.com/)
- [Spring Boot Dependencies](https://docs.spring.io/spring-boot/docs/current/reference/html/dependency-versions.html)
- [Quarkus Extensions](https://quarkus.io/extensions/)
