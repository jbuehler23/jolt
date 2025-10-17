# Troubleshooting

Common issues and solutions when using Jolt.

## Installation Issues

### "command not found: jolt"

**Problem:** Shell can't find the jolt command.

**Solution:**

1. Verify installation:
```bash
ls -la /usr/local/bin/jolt
```

2. Ensure directory is in PATH:
```bash
echo $PATH | grep /usr/local/bin
```

3. Add to PATH if missing:
```bash
# bash/zsh
echo 'export PATH="/usr/local/bin:$PATH"' >> ~/.bashrc
source ~/.bashrc

# fish
fish_add_path /usr/local/bin
```

### "Permission denied" when running jolt

**Problem:** Execute permission not set.

**Solution:**
```bash
chmod +x /usr/local/bin/jolt
# or
chmod +x jolt-0.2.0-jar-with-dependencies.jar
```

## Build Issues

### "Java compiler not available"

**Problem:** Using JRE instead of JDK.

**Solution:** Install JDK:

```bash
# Ubuntu/Debian
sudo apt install openjdk-21-jdk

# macOS
brew install openjdk@21

# Verify
javac -version
```

### "Source directory not found"

**Problem:** Incorrect `source-dir` in Jolt.toml.

**Solution:**

1. Check directory exists:
```bash
ls -la src/main/java
```

2. Update Jolt.toml:
```toml
[build]
source-dir = "src/main/java"  # Ensure this matches your structure
```

### "No Java source files found"

**Problem:** Source directory is empty or wrong location.

**Solution:**

1. Verify files exist:
```bash
find src -name "*.java"
```

2. Check directory structure:
```
src/
└── main/
    └── java/
        └── com/
            └── example/
                └── Main.java
```

### Build not detecting changes

**Problem:** Incremental build cache stale.

**Solution:**
```bash
jolt clean
jolt build
```

### "package does not exist" compilation error

**Problem:** Missing dependency or wrong import.

**Solution:**

1. Check dependency exists in Jolt.toml:
```toml
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"
```

2. Clear and rebuild:
```bash
rm -rf ~/.jolt/repository
jolt build
```

3. Verify import statement matches dependency package.

## Dependency Issues

### "Failed to download dependency"

**Problem:** Network issue or invalid coordinates.

**Solution:**

1. Check internet connection:
```bash
curl -I https://repo1.maven.org/maven2/
```

2. Verify dependency exists on [Maven Central](https://search.maven.org/)

3. Check for typos in Jolt.toml:
```toml
# ❌ Wrong
"com.google.guava:guvaa" = "32.1.3-jre"

# ✅ Correct
"com.google.guava:guava" = "32.1.3-jre"
```

### "Version not found"

**Problem:** Invalid version number.

**Solution:**

1. Check available versions on [Maven Central](https://search.maven.org/)

2. Update Jolt.toml with correct version:
```toml
"com.google.guava:guava" = "32.1.3-jre"  # Not 32.1.9-jre
```

### ClassNotFoundException at runtime

**Problem:** Dependency not included in classpath.

**Solution:**

1. Verify dependency in [dependencies] not [dependencies.test]:
```toml
[dependencies]
"com.google.guava:guava" = "32.1.3-jre"  # Runtime

[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"  # Test only
```

2. Use uber-JAR:
```bash
jolt package  # Creates JAR with all dependencies
java -jar target/my-app-0.1.0-jar-with-dependencies.jar
```

### Dependency version conflicts

**Problem:** Multiple versions of same dependency.

**Solution:**

View dependency tree:
```bash
jolt deps --tree
```

Force specific version (coming in v0.4.0):
```toml
[dependencies.resolutions]
"org.slf4j:slf4j-api" = "2.0.9"
```

## Runtime Issues

### "Could not find or load main class"

**Problem:** Main class not found or incorrect.

**Solution:**

1. Verify main-class in Jolt.toml:
```toml
[package]
main-class = "com.example.Main"  # Fully qualified name
```

2. Check class exists and has main method:
```java
package com.example;

public class Main {
    public static void main(String[] args) {
        // ...
    }
}
```

3. Rebuild:
```bash
jolt clean && jolt build
```

### "Port already in use"

**Problem:** Another process using the port.

**Solution:**

1. Find process:
```bash
# Linux/macOS
lsof -i :8080

# Windows
netstat -ano | findstr :8080
```

2. Kill process or change port:
```bash
# Change port
jolt run -- --server.port=8081
```

Or in application.properties:
```properties
server.port=8081
```

### OutOfMemoryError

**Problem:** Not enough heap memory.

**Solution:**

Increase heap size:
```bash
export JAVA_OPTS="-Xmx2g"
jolt run
```

Or when running JAR:
```bash
java -Xmx2g -jar target/my-app.jar
```

## Testing Issues

### "No tests found"

**Problem:** Test framework not configured or tests in wrong location.

**Solution:**

1. Add JUnit dependency:
```toml
[dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

2. Verify test location:
```
src/
└── test/
    └── java/
        └── com/
            └── example/
                └── MyTest.java
```

3. Check test annotation:
```java
import org.junit.jupiter.api.Test;

class MyTest {
    @Test
    void myTest() {
        // ...
    }
}
```

### Tests passing locally but failing in CI

**Problem:** Environment differences.

**Solution:**

1. Check Java version matches:
```bash
java -version
```

2. Ensure clean build:
```bash
jolt clean
jolt test
```

3. Check for environment-specific configuration.

## Native Image Issues

### "native-image: command not found"

**Problem:** GraalVM native-image not installed.

**Solution:**

Install native-image:
```bash
gu install native-image
```

Verify:
```bash
native-image --version
```

### Native build fails with reflection errors

**Problem:** Missing reflection configuration.

**Solution:**

Use tracing agent:
```bash
jolt native-build --agent
```

Or manually create `src/main/resources/META-INF/native-image/reflect-config.json`:
```json
[
  {
    "name": "com.example.MyClass",
    "allDeclaredFields": true,
    "allDeclaredMethods": true
  }
]
```

### Native executable won't start

**Problem:** Platform mismatch or missing libraries.

**Solution:**

1. Ensure native image built for correct platform
2. Check for missing system libraries:
```bash
ldd target/my-app  # Linux
otool -L target/my-app  # macOS
```

## Workspace Issues

### "Not a workspace member"

**Problem:** Directory not listed in workspace members.

**Solution:**

Update workspace Jolt.toml:
```toml
[workspace]
members = [
    "common",
    "service-a",
    "service-b"  # Add missing member
]
```

### Workspace member not building

**Problem:** Dependency order issue.

**Solution:**

Jolt builds in dependency order automatically. Verify inter-member dependencies:

```toml
# In service-a/Jolt.toml
[dependencies]
"common" = { path = "../common" }
```

## Annotation Processor Issues

### Generated code not found

**Problem:** Annotation processor not running or IDE not recognizing generated sources.

**Solution:**

1. Verify processor configuration:
```toml
[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor"
]
```

2. Check generated sources exist:
```bash
ls -la target/generated-sources/
```

3. Mark as source root in IDE (IntelliJ):
   - Right-click `target/generated-sources`
   - Mark Directory as → Generated Sources Root

### Lombok not working

**Problem:** Lombok processor not configured.

**Solution:**

1. Add dependency and processor:
```toml
[dependencies]
"org.projectlombok:lombok" = "1.18.30"

[build]
annotation-processors = [
    "lombok.launch.AnnotationProcessorHider$AnnotationProcessor"
]
```

2. Rebuild:
```bash
jolt clean && jolt build
```

## Performance Issues

### Slow builds

**Problem:** Rebuilding everything or too many dependencies.

**Solution:**

1. Use incremental builds (default):
```bash
jolt build  # Only rebuilds changed files
```

2. Avoid `jolt clean` unless necessary

3. Review dependencies:
```bash
jolt deps --tree
```

4. Remove unused dependencies from Jolt.toml

### Large JAR size

**Problem:** Too many dependencies or large transitive dependencies.

**Solution:**

1. Check JAR size:
```bash
ls -lh target/*.jar
```

2. Review dependencies:
```bash
jolt deps --tree
```

3. Consider slim JAR:
```bash
jolt package --no-uber
```

4. Or use native image:
```bash
jolt native-build
```

## Getting Help

If you can't find a solution here:

1. **Check existing issues:** [GitHub Issues](https://github.com/jolt-build/jolt/issues)

2. **Search discussions:** [GitHub Discussions](https://github.com/jolt-build/jolt/discussions)

3. **Create a new issue:**
   - Include Jolt version (`jolt --version`)
   - Include Java version (`java -version`)
   - Include OS and architecture
   - Include Jolt.toml
   - Include full error message
   - Include steps to reproduce

4. **Enable debug logging:**
```bash
export JOLT_LOG_LEVEL=DEBUG
jolt build > build.log 2>&1
```

## See Also

- **[How-To Guides](how-to/)** - Task-specific guides
- **[Command Reference](reference/command-reference.md)** - All commands
- **[Jolt.toml Reference](reference/jolt-toml-reference.md)** - Configuration reference
