# Jolt Examples

This directory contains example projects demonstrating various features of Jolt.

## Examples

### 1. hello-world

A simple "Hello World" application with no external dependencies.

```bash
cd hello-world
jolt build
jolt run
jolt run -- arg1 arg2
```

**Demonstrates:**
- Basic project structure
- Compilation
- Running with arguments

### 2. with-dependencies

A JSON processing application that uses the Gson library from Maven Central.

```bash
cd with-dependencies
jolt build
jolt run
```

**Demonstrates:**
- Automatic dependency resolution
- Downloading from Maven Central
- Using external libraries

### 3. with-tests

A calculator application with JUnit 5 tests demonstrating Jolt's test runner.

```bash
cd with-tests
jolt test
jolt test -v  # Verbose output
```

**Demonstrates:**
- JUnit 5 testing
- Test runner integration
- Dev dependencies

### 4. workspace-demo

A multi-module workspace with three packages: core, utils, and app.

```bash
cd workspace-demo
jolt build  # Builds all workspace members
```

**Demonstrates:**
- Workspace configuration
- Multi-module projects
- Building multiple packages together

### 5. spring-boot-rest-api

A RESTful API built with Spring Boot 3.2, showcasing modern framework integration.

```bash
cd spring-boot-rest-api
jolt build
jolt run
# Test the API
curl http://localhost:8080/api/hello
```

**Demonstrates:**
- Spring Boot integration
- RESTful web services
- Application properties configuration
- Spring Boot testing

### 6. quarkus-microservice

A Quarkus microservice optimized for cloud-native deployments and GraalVM native images.

```bash
cd quarkus-microservice
jolt build
jolt run
# Build native image (requires GraalVM)
jolt native-build
```

**Demonstrates:**
- Quarkus framework integration
- RESTful services with JAX-RS
- Native image compilation
- Supersonic startup times

## Running the Examples

First, make sure you've built Jolt:

```bash
cd ..
mvn clean package
```

Then you can use the launcher script to run Jolt:

```bash
# Linux/Mac
../jolt.sh build

# Windows
..\jolt.bat build
```

Or create an alias for convenience:

```bash
# Linux/Mac
alias jolt='java -jar /path/to/jolt/target/jolt-0.2.0-jar-with-dependencies.jar'

# Then use it like:
jolt build
jolt run
```

## What Each Command Does

- `jolt new <name>` - Creates a new project with the standard structure
- `jolt init` - Initializes Jolt in an existing directory
- `jolt build` - Compiles your project (incrementally!)
- `jolt run` - Builds and executes your main class
- `jolt clean` - Removes build artifacts
- `jolt add <dep>` - Adds a dependency to Jolt.toml
- `jolt update` - Updates dependencies and regenerates Jolt.lock
- `jolt test` - Runs JUnit 5 tests with colored output
- `jolt package` - Creates executable JAR files
- `jolt tree` - Shows dependency tree
- `jolt search <query>` - Searches Maven Central

## Tips

1. **Incremental Builds**: Jolt only recompiles changed files. Try modifying a source file and running `jolt build` again - it will be much faster!

2. **Dependency Caching**: Downloaded JARs are cached in `~/.jolt/cache/` and reused across projects.

3. **Lock Files**: Commit `Jolt.lock` to version control to ensure reproducible builds across your team.

4. **Workspaces**: Use workspaces to manage related packages together while sharing dependencies and build configuration.

## Troubleshooting

If you encounter issues:

1. Make sure you're using Java 21 or higher (JDK, not JRE)
2. Check that the Jolt JAR was built successfully
3. Ensure you have internet connectivity for downloading dependencies
4. Try `jolt clean` and rebuild

## Next Steps

After exploring these examples:

1. Create your own project with `jolt new my-project`
2. Add dependencies with `jolt add`
3. Explore the Jolt.toml configuration options
4. Try building larger projects to see incremental compilation in action
