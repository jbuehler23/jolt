# How to Create a Java Application

This guide shows you how to create a new Java application with Jolt from scratch.

## Quick Start

Create a new Java application with a single command:

```bash
jolt new my-app
cd my-app
```

This creates a new directory `my-app/` with a basic Java project structure.

## Project Structure

Jolt generates this directory structure:

```
my-app/
├── Jolt.toml           # Project manifest
├── src/
│   ├── main/
│   │   ├── java/       # Java source files
│   │   └── resources/  # Application resources
│   └── test/
│       ├── java/       # Test source files
│       └── resources/  # Test resources
└── target/             # Build output (created on first build)
```

## Understanding Jolt.toml

The `Jolt.toml` file is the heart of your project. Here's what it looks like:

```toml
[package]
name = "my-app"
version = "0.1.0"

[build]
source-dir = "src/main/java"
output-dir = "target"
java-version = 21

[dependencies]
# Add your dependencies here
```

### Key Sections:

- **`[package]`** - Project metadata (name, version, description, authors)
- **`[build]`** - Build configuration (source directories, Java version, compiler args)
- **`[dependencies]`** - External libraries your project needs

## Building Your Application

Build your application:

```bash
jolt build
```

This compiles your Java source files and places the compiled `.class` files in `target/classes/`.

### Clean Build

Remove all build artifacts and rebuild from scratch:

```bash
jolt clean
jolt build
```

## Running Your Application

If your project has a main class, run it with:

```bash
jolt run
```

By default, Jolt looks for a `main-class` in your `Jolt.toml`:

```toml
[package]
name = "my-app"
version = "0.1.0"
main-class = "com.example.Main"
```

You can also specify the main class on the command line:

```bash
jolt run --main-class com.example.Main
```

Pass arguments to your application:

```bash
jolt run -- arg1 arg2 arg3
```

## Customizing the Project Template

### Custom Package Name

By default, Jolt uses `com.example` as the package name. Specify a custom package:

```bash
jolt new my-app --package com.mycompany.myapp
```

### Library Project

Create a library (no main class):

```bash
jolt new my-library --lib
```

This creates a project suitable for building a reusable library.

## Adding Source Files

Create new Java files in the `src/main/java/` directory:

```bash
mkdir -p src/main/java/com/example
cat > src/main/java/com/example/Hello.java <<EOF
package com.example;

public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello from Jolt!");
    }
}
EOF
```

Then build and run:

```bash
jolt build
jolt run --main-class com.example.Hello
```

## Adding Resources

Place application resources in `src/main/resources/`:

```bash
mkdir -p src/main/resources
echo "app.name=My Application" > src/main/resources/application.properties
```

Jolt automatically copies resources to the output directory during builds.

## Testing Your Application

Create test files in `src/test/java/`:

```bash
mkdir -p src/test/java/com/example
cat > src/test/java/com/example/HelloTest.java <<EOF
package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HelloTest {
    @Test
    void testHello() {
        assertTrue(true);
    }
}
EOF
```

Add JUnit dependency to `Jolt.toml`:

```toml
[dependencies]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

Run tests:

```bash
jolt test
```

## What's Next?

- **[Adding Dependencies](manage-dependencies.md)** - Learn how to add external libraries
- **[Building a Spring Boot App](build-spring-boot-app.md)** - Create a Spring Boot REST API
- **[Building a Quarkus Microservice](build-quarkus-microservice.md)** - Create a Quarkus microservice
- **[Packaging for Deployment](package-for-deployment.md)** - Create executable JARs
- **[Creating Native Images](create-native-image.md)** - Compile to native executables

## Troubleshooting

### "Java compiler not available"

This means you're using a JRE instead of a JDK. Install a JDK:

```bash
# Ubuntu/Debian
sudo apt install openjdk-21-jdk

# macOS (Homebrew)
brew install openjdk@21

# Windows (download from)
# https://adoptium.net/
```

### Build not detecting changes

Run a clean build:

```bash
jolt clean
jolt build
```

### Source files not found

Verify your `source-dir` in `Jolt.toml` matches your actual directory structure:

```toml
[build]
source-dir = "src/main/java"
```
