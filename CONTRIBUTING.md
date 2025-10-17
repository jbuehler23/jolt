# Contributing to Jolt

Thank you for your interest in contributing to Jolt! We welcome contributions from the community.

## Getting Started

### Prerequisites

- Java 21 or higher (JDK)
- Maven 3.9+
- Git
- (Optional) GraalVM for native image testing

### Development Setup

1. Fork and clone the repository:
```bash
git clone https://github.com/YOUR_USERNAME/jolt.git
cd jolt
```

2. Build the project:
```bash
mvn clean package
```

3. Create an alias for testing:
```bash
alias jolt='java -jar /path/to/jolt/target/jolt-0.2.0-jar-with-dependencies.jar'
```

4. Run the examples:
```bash
cd examples/hello-world
jolt build
jolt run
```

## Project Structure

```
jolt/
├── src/main/java/com/jolt/
│   ├── commands/          # CLI command implementations
│   ├── core/              # Core build logic
│   ├── model/             # Data models
│   └── util/              # Utility classes
├── examples/              # Example projects
└── docs/                  # Documentation
```

## How to Contribute

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates. When creating a bug report, include:

- A clear, descriptive title
- Steps to reproduce the issue
- Expected vs actual behavior
- Your environment (OS, Java version, Jolt version)
- Relevant logs or error messages

### Suggesting Enhancements

Enhancement suggestions are welcome! Please provide:

- A clear description of the enhancement
- Why this would be useful
- Examples of how it would work
- Any potential drawbacks

### Pull Requests

1. **Create a feature branch:**
```bash
git checkout -b feature/your-feature-name
```

2. **Make your changes:**
- Write clean, readable code
- Follow existing code style
- Add tests for new functionality
- Update documentation as needed

3. **Test your changes:**
```bash
mvn clean test
mvn clean package
# Test with real projects
```

4. **Commit your changes:**
```bash
git add .
git commit -m "feat: add amazing feature"
```

We follow [Conventional Commits](https://www.conventionalcommits.org/):
- `feat:` New features
- `fix:` Bug fixes
- `docs:` Documentation changes
- `style:` Code style changes (formatting, etc.)
- `refactor:` Code refactoring
- `test:` Adding or updating tests
- `chore:` Build process or auxiliary tool changes

5. **Push and create a pull request:**
```bash
git push origin feature/your-feature-name
```

Then create a Pull Request on GitHub.

### Pull Request Guidelines

- **One feature per PR**: Keep PRs focused on a single feature or fix
- **Write clear descriptions**: Explain what and why, not just how
- **Link related issues**: Reference issue numbers with `Fixes #123`
- **Update tests**: Ensure all tests pass
- **Update documentation**: Keep docs in sync with code changes
- **Follow code style**: Use consistent formatting
- **Be responsive**: Address review feedback promptly

## Code Style

### Java Code Style

- Use 4 spaces for indentation (no tabs)
- Opening braces on the same line
- Use descriptive variable names
- Keep methods focused and small
- Add Javadoc for public APIs
- Avoid abbreviations in names

Example:
```java
/**
 * Builds a Java project with incremental compilation
 */
public class BuildEngine {
    private final Path projectRoot;

    public boolean build(Set<Dependency> dependencies, boolean release) {
        // Implementation
    }
}
```

### Command Implementation

All commands should:
- Extend `Runnable`
- Use PicoCLI annotations
- Provide clear error messages
- Use TerminalColors for output
- Handle exceptions gracefully

Example:
```java
@Command(
    name = "build",
    description = "Compile the project"
)
public class BuildCommand implements Runnable {
    @Override
    public void run() {
        try {
            // Implementation
        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            System.exit(1);
        }
    }
}
```

## Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=BuildEngineTest

# Run with coverage
mvn clean test jacoco:report
```

### Writing Tests

- Place tests in `src/test/java/com/jolt/`
- Mirror the package structure of main code
- Use JUnit 5
- Aim for >70% code coverage
- Test happy paths and error cases

Example:
```java
class BuildEngineTest {
    @Test
    void testIncrementalBuild() {
        // Arrange
        Path tempDir = Files.createTempDirectory("jolt-test");
        JoltManifest manifest = createTestManifest();

        // Act
        BuildEngine engine = new BuildEngine(tempDir, manifest);
        boolean result = engine.build(Set.of(), false);

        // Assert
        assertTrue(result);
        assertTrue(Files.exists(tempDir.resolve("target/classes")));
    }
}
```

## Adding New Features

### Adding a New Command

1. Create a new command class in `com.jolt.commands`:
```java
@Command(name = "mycommand", description = "Does something cool")
public class MyCommand implements Runnable {
    @Override
    public void run() {
        // Implementation
    }
}
```

2. Register it in `Jolt.java`:
```java
@Command(subcommands = {
    // ...existing commands...
    MyCommand.class
})
```

3. Add tests in `src/test/java/com/jolt/commands/MyCommandTest.java`

4. Update documentation in `README.md`

### Adding Framework Support

1. Create a template class in `com.jolt.templates`:
```java
public class MyFrameworkTemplate {
    public void generate(Path projectRoot, String projectName) {
        // Generate framework-specific files
    }
}
```

2. Add template option to `NewCommand`:
```java
@Option(names = {"--my-framework"}, description = "Create MyFramework project")
private boolean myFramework;
```

3. Add example project in `examples/my-framework-demo/`

4. Document in `INTEGRATION_GUIDE.md`

## Documentation

### Updating Documentation

Documentation files to update:
- `README.md` - Main project documentation
- `QUICKSTART.md` - Getting started guide
- `FEATURES.md` - Feature comparison
- `INTEGRATION_GUIDE.md` - Framework integration guides
- `CHANGELOG.md` - Record changes

### Writing Good Documentation

- Use clear, concise language
- Provide code examples
- Include expected output
- Add troubleshooting sections
- Keep it up-to-date

## Release Process

Releases are managed by maintainers. The process:

1. Update version in `pom.xml` and `VERSION`
2. Update `CHANGELOG.md`
3. Create and push Git tag: `git tag v0.2.0 && git push --tags`
4. GitHub Actions builds and publishes release
5. Announce on relevant channels

## Community

- **GitHub Issues**: Bug reports and feature requests
- **GitHub Discussions**: Questions and general discussion
- **Pull Requests**: Code contributions

## License

By contributing to Jolt, you agree that your contributions will be licensed under the MIT License.

## Questions?

Feel free to open an issue or discussion if you have questions about contributing!

Thank you for contributing to Jolt! ⚡
