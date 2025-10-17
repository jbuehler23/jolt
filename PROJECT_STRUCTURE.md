# Jolt Project Structure

Complete overview of the Jolt codebase.

## Directory Structure

```
jolt/
├── pom.xml                          # Maven build configuration
├── README.md                        # Main documentation
├── QUICKSTART.md                    # Quick start guide
├── PROJECT_STRUCTURE.md             # This file
├── .gitignore                       # Git ignore rules
├── jolt.sh                         # Linux/Mac launcher script
├── jolt.bat                        # Windows launcher script
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── jolt/
│                   ├── Jolt.java                    # Main entry point & CLI root
│                   │
│                   ├── commands/                      # Command implementations
│                   │   ├── NewCommand.java           # Create new project
│                   │   ├── InitCommand.java          # Initialize existing directory
│                   │   ├── BuildCommand.java         # Compile project
│                   │   ├── RunCommand.java           # Build and run
│                   │   ├── TestCommand.java          # Run tests
│                   │   ├── CleanCommand.java         # Remove build artifacts
│                   │   ├── AddCommand.java           # Add dependencies
│                   │   └── UpdateCommand.java        # Update dependencies
│                   │
│                   ├── core/                          # Core functionality
│                   │   ├── ManifestParser.java       # Parse Jolt.toml files
│                   │   ├── DependencyResolver.java   # Resolve & download dependencies
│                   │   ├── LockFileManager.java      # Manage Jolt.lock
│                   │   └── BuildEngine.java          # Incremental compilation engine
│                   │
│                   └── model/                         # Data models
│                       ├── JoltManifest.java        # Represents Jolt.toml
│                       └── Dependency.java           # Dependency representation
│
└── examples/                        # Example projects
    ├── README.md                    # Examples documentation
    │
    ├── hello-world/                 # Simple hello world
    │   ├── Jolt.toml
    │   └── src/main/java/
    │       └── HelloWorld.java
    │
    ├── with-dependencies/           # Project with external deps
    │   ├── Jolt.toml
    │   └── src/main/java/
    │       └── JsonProcessor.java
    │
    └── workspace-demo/              # Multi-module workspace
        ├── Jolt.toml               # Workspace root
        ├── core/
        │   ├── Jolt.toml
        │   └── src/main/java/
        │       └── DataProcessor.java
        ├── utils/
        │   ├── Jolt.toml
        │   └── src/main/java/
        │       └── StringUtils.java
        └── app/
            ├── Jolt.toml
            └── src/main/java/
                └── App.java
```

## Component Overview

### Main Application (Jolt.java)

Entry point that sets up the CLI using PicoCLI and delegates to command classes.

### Commands Package

Each command is a separate class implementing `Runnable`:

- **NewCommand**: Creates a new project with directory structure, Jolt.toml, and starter code
- **InitCommand**: Initializes Jolt in an existing directory
- **BuildCommand**: Orchestrates the build process, handles workspaces
- **RunCommand**: Builds (if needed) then executes the main class
- **TestCommand**: Compiles and runs tests (basic implementation)
- **CleanCommand**: Removes build artifacts
- **AddCommand**: Adds dependencies to Jolt.toml
- **UpdateCommand**: Updates the lock file with latest dependency resolution

### Core Package

The core build logic:

#### ManifestParser.java
- Parses Jolt.toml files using TOML4J
- Converts TOML to JoltManifest objects
- Writes manifests back to TOML format
- Handles package info, dependencies, build config, and workspace config

#### DependencyResolver.java
- Integrates with Maven Central Repository
- Resolves transitive dependencies
- Downloads JAR files
- Caches artifacts in `~/.jolt/cache/`
- Provides search functionality

#### LockFileManager.java
- Reads and writes Jolt.lock files
- Tracks resolved dependency versions
- Ensures reproducible builds
- Detects when lock file needs updating

#### BuildEngine.java
- Incremental compilation using Java Compiler API
- Source file change detection via SHA-256 hashing
- Build cache management in `.jolt/cache/`
- Parallel compilation
- Resource copying
- Classpath construction

### Model Package

Data classes representing configuration and dependencies:

#### JoltManifest.java
- `PackageInfo`: name, version, authors, description, main-class
- `BuildConfig`: source dirs, output dir, Java version, compiler args
- `WorkspaceConfig`: member packages, shared dependencies

#### Dependency.java
- Maven coordinates (groupId:artifactId:version)
- Scope (compile, test, provided)
- Optional flag

## Key Features Implementation

### 1. Incremental Compilation

**Location**: `BuildEngine.java`

```
1. Hash all source files (SHA-256)
2. Compare with cached hashes from previous build
3. Only compile files that changed or have missing class files
4. Update hash cache after successful compilation
```

### 2. Dependency Resolution

**Location**: `DependencyResolver.java`

```
1. Fetch POM file from Maven Central
2. Parse dependencies from POM
3. Recursively resolve transitive dependencies
4. Download all JARs to local cache
5. Build classpath from cached JARs
```

### 3. Lock File Management

**Location**: `LockFileManager.java`

```
1. Check if Jolt.lock is newer than Jolt.toml
2. If outdated: resolve all dependencies and write new lock file
3. If current: read resolved versions from lock file
4. Use locked versions for builds
```

### 4. Workspace Support

**Location**: `BuildCommand.java`

```
1. Detect workspace root by finding [workspace] section
2. Iterate through workspace members
3. Build each member independently
4. Share lock file across workspace
```

## Data Flow

### Build Process

```
1. Parse Jolt.toml → JoltManifest
2. Check/update Jolt.lock → Resolved dependencies
3. Download dependencies → Cached JARs
4. Find source files → List of .java files
5. Check for changes → Files to compile
6. Compile → .class files in target/
7. Copy resources → Resources in target/
8. Update build cache → Hash file
```

### Run Process

```
1. Execute build process
2. Construct classpath (target/classes + all dependency JARs)
3. Launch java process with main class
4. Forward arguments and I/O
```

### Add Dependency

```
1. Parse dependency specification (group:artifact:version)
2. Search Maven Central if version not specified
3. Add to JoltManifest
4. Write updated Jolt.toml
```

## Technologies Used

- **PicoCLI**: Command-line argument parsing
- **TOML4J**: TOML configuration parsing
- **OkHttp**: HTTP client for Maven Central
- **Gson**: JSON parsing for Maven search API
- **Java Compiler API**: Programmatic compilation
- **SLF4J**: Logging

## Build Artifacts

When you build Jolt:
- `target/classes/`: Compiled class files
- `target/jolt-0.1.0.jar`: Basic JAR
- `target/jolt-0.1.0-jar-with-dependencies.jar`: Executable uber-JAR

## User-Facing Artifacts

When users build their projects with Jolt:
- `target/classes/`: Compiled application classes
- `Jolt.lock`: Locked dependency versions
- `.jolt/cache/`: Build cache (source hashes)
- `~/.jolt/cache/`: Global dependency cache

## Extension Points

Future enhancements could add:

1. **Plugin System**: Load additional commands dynamically
2. **Build Scripts**: Execute custom Java code during build
3. **Publishing**: Upload to Maven Central
4. **IDE Integration**: Language Server Protocol support
5. **Native Compilation**: GraalVM native-image integration
6. **Parallel Workspace Builds**: Build independent modules concurrently
7. **Incremental Test Running**: Only run tests affected by changes

## Configuration Files

### Jolt.toml (Project Manifest)

```toml
[package]          # Package metadata
[build]            # Build configuration
[dependencies]     # Runtime dependencies
[dev-dependencies] # Development dependencies
[build-dependencies] # Build-time dependencies
[workspace]        # Workspace configuration
```

### Jolt.lock (Lock File)

```toml
[dependencies]
[dependencies."group:artifact"]  # Locked version info
```

## Performance Characteristics

- **First Build**: Slow (downloads dependencies, compiles all sources)
- **Incremental Build**: Fast (only recompiles changed files)
- **Clean Build**: Medium (uses cached dependencies)
- **Workspace Build**: Scales with number of modules

## Comparison with Maven

| Aspect | Maven | Jolt |
|--------|-------|-------|
| Config | XML (verbose) | TOML (concise) |
| Lock file | No | Yes |
| Incremental | Limited | Full |
| Startup | Slow (~3s) | Fast (<1s with native) |
| Plugins | 100+ | Built-in only |
| Maturity | Very mature | Proof of concept |

## Code Metrics

- **Total Classes**: 15
- **Lines of Code**: ~2,500
- **Dependencies**: 5 external libraries
- **Commands**: 8
- **Supported Features**: Project creation, building, running, dependency management, workspaces

## Testing the Project

To test Jolt itself:

```bash
# Build Jolt
mvn clean package

# Try the examples
cd examples/hello-world
../../jolt.sh build
../../jolt.sh run

cd ../with-dependencies
../../jolt.sh build
../../jolt.sh run

cd ../workspace-demo
../../jolt.sh build
```

## Contributing

Key areas for contribution:
1. Test runner implementation
2. Better POM parsing (use proper XML parser)
3. Parallel workspace builds
4. Version range resolution
5. Publishing support
6. IDE integration

See the TODO comments in the code for specific areas needing work.
