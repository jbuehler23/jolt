# Jolt Quick Start Guide

Get up and running with Jolt in 5 minutes!

## 1. Build Jolt

```bash
cd jolt
mvn clean package
```

This creates `target/jolt-0.1.0-jar-with-dependencies.jar`.

## 2. Set Up an Alias

### Linux/Mac

```bash
# Add to ~/.bashrc or ~/.zshrc
alias jolt='java -jar /full/path/to/jolt/target/jolt-0.1.0-jar-with-dependencies.jar'

# Reload your shell
source ~/.bashrc
```

### Windows

```batch
# Add to your PATH or create a batch file
doskey jolt=java -jar C:\path\to\jolt\target\jolt-0.1.0-jar-with-dependencies.jar $*
```

Or use the provided launcher scripts:
- `jolt.sh` (Linux/Mac)
- `jolt.bat` (Windows)

## 3. Create Your First Project

```bash
jolt new hello-jolt
cd hello-jolt
```

This creates:
```
hello-jolt/
├── Jolt.toml          # Project manifest
├── .gitignore
└── src/
    ├── main/
    │   ├── java/
    │   │   └── Main.java
    │   └── resources/
    └── test/
        └── java/
```

## 4. Build and Run

```bash
# Build the project
jolt build

# Run the application
jolt run

# Run with arguments
jolt run -- arg1 arg2
```

## 5. Add Dependencies

```bash
# Add Gson for JSON processing
jolt add com.google.code.gson:gson:2.10.1

# Or let Jolt find the latest version
jolt add com.google.guava:guava
```

## 6. Use the Dependency

Edit `src/main/java/Main.java`:

```java
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        var data = Map.of(
            "message", "Hello from Jolt!",
            "version", "0.1.0"
        );

        System.out.println(gson.toJson(data));
    }
}
```

Build and run:

```bash
jolt build
jolt run
```

## 7. Explore More Commands

```bash
# Clean build artifacts
jolt clean

# Update dependencies
jolt update

# Run tests (basic support)
jolt test

# View help
jolt --help
jolt build --help
```

## What Makes Jolt Special?

### 🚀 Fast Incremental Builds

Jolt only recompiles files that changed:

```bash
# First build
jolt build  # Compiles everything

# Modify one file
echo "// comment" >> src/main/java/Main.java

# Second build
jolt build  # Only recompiles Main.java!
```

### 📦 Automatic Dependency Management

No need to manually download JARs:

```bash
jolt add com.google.code.gson:gson:2.10.1
jolt build  # Automatically downloads Gson and its dependencies
```

### 🔒 Reproducible Builds

The `Jolt.lock` file ensures everyone gets the same dependency versions:

```bash
git add Jolt.lock
git commit -m "Lock dependency versions"
```

### 🏗️ Workspace Support

Manage multi-module projects:

```toml
# Jolt.toml
[workspace]
members = ["core", "api", "cli"]
```

```bash
jolt build  # Builds all workspace members
jolt build -p core  # Build specific package
```

## Configuration: Jolt.toml

```toml
[package]
name = "my-app"
version = "0.1.0"
authors = ["Your Name <you@example.com>"]
description = "A cool Java application"
main-class = "com.example.Main"
license = "MIT"

[build]
java-version = 21
source-dir = "src/main/java"
output-dir = "target"

[dependencies]
"com.google.code.gson:gson" = "2.10.1"
"com.google.guava:guava" = "32.1.3-jre"

[dev-dependencies]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

## Tips & Tricks

1. **Speed Tip**: Build artifacts are cached in `.jolt/cache/` - don't delete this directory!

2. **Dependency Cache**: Downloaded JARs go to `~/.jolt/cache/` and are shared across all projects.

3. **Parallel Work**: Jolt uses all available CPU cores for compilation.

4. **Version Control**: Commit `Jolt.toml` and `Jolt.lock`, but add `target/` and `.jolt/` to `.gitignore`.

5. **Clean Builds**: If something seems wrong, try `jolt clean && jolt build`.

## Common Commands Comparison

| Task | Maven | Gradle | Jolt |
|------|-------|--------|-------|
| New project | `mvn archetype:generate` | `gradle init` | `jolt new` |
| Build | `mvn compile` | `gradle build` | `jolt build` |
| Run | `mvn exec:java` | `gradle run` | `jolt run` |
| Add dependency | Edit pom.xml | Edit build.gradle | `jolt add` |
| Clean | `mvn clean` | `gradle clean` | `jolt clean` |
| Update deps | `mvn update` | `gradle refresh` | `jolt update` |

## Next Steps

1. ✅ Read the [README.md](README.md) for complete documentation
2. ✅ Check out the [examples/](examples/) directory
3. ✅ Try building a real project
4. ✅ Report issues or contribute!

## Troubleshooting

**Problem**: "Java compiler not available"
- **Solution**: Install JDK (not JRE). Java 21+ required.

**Problem**: "Jolt.toml not found"
- **Solution**: Run `jolt init` to create one, or make sure you're in the project directory.

**Problem**: "Cannot download dependency"
- **Solution**: Check internet connection. Maven Central might be temporarily unavailable.

**Problem**: Slow first build
- **Solution**: This is normal - Jolt downloads dependencies. Subsequent builds are cached and fast!

## Help & Support

- View this guide: `cat QUICKSTART.md`
- View help: `jolt --help`
- Command help: `jolt <command> --help`

Happy coding with Jolt! 🎉
