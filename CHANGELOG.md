# Changelog

All notable changes to Jolt will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.2.0] - 2025-TBD

### Added
- **Framework Integration**: Spring Boot project template with `jolt new --spring-boot`
- **Framework Integration**: Quarkus project template with `jolt new --quarkus`
- **Native Compilation**: `jolt native-build` command for GraalVM native image generation
- **JAR Packaging**: `jolt package` command to create executable JAR files
- **Annotation Processors**: Support for Lombok, MapStruct, and other annotation processors
- **Build Profiles**: Support for dev/prod profiles in Jolt.toml
- **Integration Guide**: Comprehensive documentation for framework integrations
- **Example Projects**: Spring Boot REST API and Quarkus microservice examples
- **License**: Added MIT License file
- **Versioning**: Added VERSION file for version tracking
- **Documentation**: CONTRIBUTING.md and CODE_OF_CONDUCT.md

### Changed
- Enhanced `Jolt.toml` schema with framework, profiles, and build.jar sections
- Improved BuildEngine to support annotation processing
- Updated all documentation to reflect new features

### Fixed
- Various bug fixes and performance improvements

## [0.1.0] - 2025-01-XX

### Added
- **Core Build System**: Basic project creation, compilation, and execution
- **Dependency Management**: Automatic resolution and downloading from Maven Central
- **Incremental Compilation**: SHA-256-based change detection for fast rebuilds
- **Lock File Support**: `Jolt.lock` for reproducible builds
- **Workspace Support**: Multi-module project management
- **Parallel Builds**: Multi-threaded compilation
- **JUnit 5 Integration**: Full test runner with colored output
- **Colored Terminal Output**: Cargo-style ANSI colored output
- **Fast Type Checking**: `jolt check` command for quick validation
- **Dependency Tree**: `jolt tree` command to visualize dependencies
- **Maven Search**: `jolt search` command to find packages
- **Dependency Management**: `jolt add` and `jolt remove` commands
- **Commands**: `new`, `init`, `build`, `run`, `test`, `clean`, `add`, `remove`, `update`, `check`, `tree`, `search`
- **Examples**: hello-world, with-dependencies, with-tests, workspace-demo
- **Documentation**: Comprehensive README, QUICKSTART, FEATURES, PROJECT_STRUCTURE guides

[0.2.0]: https://github.com/jolt-build/jolt/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/jolt-build/jolt/releases/tag/v0.1.0
