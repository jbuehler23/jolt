# Jolt Documentation

Welcome to the Jolt documentation! Jolt is a lightning-fast build tool for Java inspired by Cargo.

## Getting Started

New to Jolt? Start here:

- **[Installation Guide](../README.md#installation)** - Install Jolt on your system
- **[Tutorial: Your First App](tutorials/01-your-first-app.md)** - Build your first Java application
- **[Quick Start](../README.md#quick-start)** - Get up and running in 5 minutes

## How-To Guides

Task-oriented guides for common operations:

### Creating Applications
- **[Create a Java App](how-to/create-java-app.md)** - Create new Java projects from scratch
- **[Build a Spring Boot App](how-to/build-spring-boot-app.md)** - Create Spring Boot REST APIs
- **[Build a Quarkus Microservice](how-to/build-quarkus-microservice.md)** - Create cloud-native microservices

### Building and Packaging
- **[Package for Deployment](how-to/package-for-deployment.md)** - Create executable JARs and deploy
- **[Create Native Images](how-to/create-native-image.md)** - Compile to native executables with GraalVM

### Dependencies and Configuration
- **[Manage Dependencies](how-to/manage-dependencies.md)** - Add and manage external libraries
- **[Use Annotation Processors](how-to/use-annotation-processors.md)** - Auto-generate code with Lombok, MapStruct, etc.
- **[Setup Workspaces](how-to/setup-workspaces.md)** - Manage multi-project monorepos

### Migration
- **[Migrate from Maven](how-to/migrate-from-maven.md)** - Convert Maven projects to Jolt
- **[Migrate from Gradle](how-to/migrate-from-gradle.md)** - Convert Gradle projects to Jolt

## Tutorials

Step-by-step learning paths:

1. **[Your First App](tutorials/01-your-first-app.md)** - Hello World with Jolt
2. **[Adding Dependencies](tutorials/02-adding-dependencies.md)** - Work with external libraries
3. **[REST API Tutorial](tutorials/03-rest-api-tutorial.md)** - Build a complete REST API
4. **[Database Integration](tutorials/04-database-integration.md)** - Add database persistence
5. **[Production Deployment](tutorials/05-production-deployment.md)** - Deploy to production

## Reference

Complete technical reference:

- **[Jolt.toml Reference](reference/jolt-toml-reference.md)** - Complete configuration file specification
- **[Command Reference](reference/command-reference.md)** - All Jolt commands and options
- **[Configuration Options](reference/configuration-options.md)** - Every configuration option explained

## Troubleshooting

- **[Troubleshooting Guide](troubleshooting.md)** - Common issues and solutions

## Examples

Working examples in the `examples/` directory:

- **hello-world** - Simple Hello World application
- **with-dependencies** - Using external dependencies
- **with-tests** - Writing and running tests
- **spring-boot-rest-api** - Complete Spring Boot REST API
- **quarkus-microservice** - Quarkus cloud-native microservice
- **workspace-demo** - Multi-project workspace

See [examples/README.md](../examples/README.md) for details.

## Key Features

### v0.2.0 Features

- **Framework Templates**: Generate Spring Boot and Quarkus projects
- **Native Image Support**: GraalVM native compilation with tracing agent
- **Annotation Processors**: Lombok, MapStruct, and custom processors
- **Workspace Support**: Multi-project monorepos
- **JAR Packaging**: Create uber-JARs or slim JARs
- **Incremental Builds**: Fast compilation with caching
- **Zero Configuration**: Sensible defaults, minimal setup

### Coming Soon

- **v0.3.0**: `jolt watch`, `jolt fmt`, build profiles
- **v0.4.0**: Maven Central publishing, plugin system
- **v0.5.0**: IDE integration (LSP), remote caching
- **v1.0.0**: Production stability, comprehensive ecosystem

See [ROADMAP.md](../ROADMAP.md) for details.

## Commands Quick Reference

| Command | Description |
|---------|-------------|
| `jolt new <name>` | Create new project |
| `jolt build` | Compile project |
| `jolt run` | Run application |
| `jolt test` | Run tests |
| `jolt package` | Create executable JAR |
| `jolt native-build` | Create native executable |
| `jolt clean` | Remove build artifacts |
| `jolt deps` | Show dependencies |
| `jolt --version` | Show version |
| `jolt --help` | Show help |

## Community and Support

- **GitHub**: [https://github.com/jolt-build/jolt](https://github.com/jolt-build/jolt)
- **Issues**: [https://github.com/jolt-build/jolt/issues](https://github.com/jolt-build/jolt/issues)
- **Discussions**: [https://github.com/jolt-build/jolt/discussions](https://github.com/jolt-build/jolt/discussions)

## Contributing

We welcome contributions! See [CONTRIBUTING.md](../CONTRIBUTING.md) for guidelines.

## License

Jolt is licensed under the MIT License. See [LICENSE](../LICENSE) for details.

---

**Need help?** Check the [Troubleshooting Guide](troubleshooting.md) or [open an issue](https://github.com/jolt-build/jolt/issues).
