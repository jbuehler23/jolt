# Building and Using Jolt

Step-by-step instructions for building and using Jolt.

## Prerequisites

- **Java Development Kit (JDK) 21 or higher**
  - Download from: https://adoptium.net/
  - Verify: `java -version` and `javac -version`
  
- **Apache Maven**
  - Download from: https://maven.apache.org/download.cgi
  - Verify: `mvn -version`

## Build Jolt

```bash
cd jolt
mvn clean package
```

This will:
1. Download all dependencies
2. Compile the Jolt source code
3. Run tests (if any)
4. Create two JAR files:
   - `target/jolt-0.1.0.jar` - Basic JAR
   - `target/jolt-0.1.0-jar-with-dependencies.jar` - Executable uber-JAR (use this one!)

Build time: ~30 seconds on first run (downloads dependencies), ~5 seconds thereafter.

## Verify the Build

```bash
java -jar target/jolt-0.1.0-jar-with-dependencies.jar --version
```

Expected output:
```
jolt 0.1.0
```

## Setup for Easy Usage

### Option 1: Shell Alias (Recommended)

#### Linux/Mac
Add to your `~/.bashrc` or `~/.zshrc`:

```bash
alias jolt='java -jar /full/path/to/jolt/target/jolt-0.1.0-jar-with-dependencies.jar'
```

Then reload:
```bash
source ~/.bashrc
```

#### Windows
Create a batch file `jolt.bat` in a directory on your PATH:

```batch
@echo off
java -jar C:\path\to\jolt\target\jolt-0.1.0-jar-with-dependencies.jar %*
```

### Option 2: Use Provided Launcher Scripts

```bash
# Linux/Mac
./jolt.sh --help

# Windows
jolt.bat --help
```

### Option 3: Native Image (Advanced)

For even faster startup, create a native executable with GraalVM:

```bash
# Install GraalVM first: https://www.graalvm.org/
mvn -Pnative native:compile
```

This creates a `jolt` native executable in `target/`.

## Try It Out

### 1. Create a New Project

```bash
jolt new hello-jolt
cd hello-jolt
```

### 2. Look at the Generated Files

```bash
tree .
```

Expected structure:
```
.
├── Jolt.toml
├── .gitignore
└── src
    ├── main
    │   ├── java
    │   │   └── Main.java
    │   └── resources
    └── test
        └── java
```

### 3. Build the Project

```bash
jolt build
```

Expected output:
```
   Compiling hello-jolt v0.1.0
   Compiling 1 file(s)
    Finished hello-jolt in 1.23s
```

### 4. Run the Project

```bash
jolt run
```

Expected output:
```
   Compiling hello-jolt v0.1.0
    Finished hello-jolt (up to date)
     Running `Main`

Hello from hello-jolt!
```

### 5. Make a Change

Edit `src/main/java/Main.java`:
```java
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello from Jolt! 🚀");
        System.out.println("This is amazing!");
    }
}
```

Build again:
```bash
jolt build
```

Notice it's much faster now (incremental compilation)!

### 6. Add a Dependency

```bash
jolt add com.google.code.gson:gson:2.10.1
```

Update `src/main/java/Main.java` to use it:
```java
import com.google.gson.Gson;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Gson gson = new Gson();
        var data = Map.of("message", "Hello from Jolt!", "awesome", true);
        System.out.println(gson.toJson(data));
    }
}
```

Build and run:
```bash
jolt build
jolt run
```

Expected output:
```
{"message":"Hello from Jolt!","awesome":true}
```

## Try the Examples

The `examples/` directory contains three demo projects:

### Hello World
```bash
cd examples/hello-world
../../jolt.sh build
../../jolt.sh run
```

### With Dependencies
```bash
cd examples/with-dependencies
../../jolt.sh build
../../jolt.sh run
```

### Workspace Demo
```bash
cd examples/workspace-demo
../../jolt.sh build
```

## All Available Commands

```bash
jolt new <name>         # Create new project
jolt init               # Initialize existing directory
jolt build              # Compile project
jolt build --release    # Optimized build
jolt run                # Build and run
jolt run -- arg1 arg2   # Run with arguments
jolt test               # Run tests
jolt clean              # Remove build artifacts
jolt add <dependency>   # Add dependency
jolt add --dev <dep>    # Add dev dependency
jolt update             # Update dependencies
jolt --help             # Show help
jolt <command> --help   # Command-specific help
```

## Troubleshooting

### Problem: "Java compiler not available"
**Solution**: Install JDK (not JRE). Verify with `javac -version`.

### Problem: "Command not found: jolt"
**Solution**: Use full path or set up alias/script as described above.

### Problem: Build fails with dependency errors
**Solution**: 
1. Check internet connection
2. Try `jolt update`
3. Delete `~/.jolt/cache/` and retry

### Problem: Slow builds
**Solution**: 
1. First build is always slower (downloads dependencies)
2. Subsequent builds should be fast
3. Use `jolt clean` if something seems cached incorrectly

### Problem: "Jolt.toml not found"
**Solution**: Make sure you're in a Jolt project directory, or run `jolt init` to create one.

## Performance Tips

1. **Keep build cache**: Don't delete `.jolt/cache/` unless necessary
2. **Use incremental builds**: They're automatic and very fast
3. **Lock dependencies**: Commit `Jolt.lock` to version control
4. **Use workspaces**: For related projects, build them together

## Next Steps

1. ✅ Read [README.md](README.md) - Full documentation
2. ✅ Read [QUICKSTART.md](QUICKSTART.md) - Quick reference
3. ✅ Read [FEATURES.md](FEATURES.md) - Feature comparison
4. ✅ Read [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) - Code overview
5. ✅ Try building a real project!

## Getting Help

- View help: `jolt --help`
- Command help: `jolt <command> --help`
- Check examples: `examples/*/`
- Read docs: `*.md` files

## Project Status

Jolt is a **proof of concept** demonstrating how Cargo's excellent developer experience could be brought to Java. It's functional for basic projects but not production-ready for enterprise use.

Current status:
- ✅ Core features working
- ✅ Dependency resolution
- ✅ Incremental builds
- ✅ Workspace support
- ⚠️ Test runner (basic)
- ❌ Plugin system (not yet)
- ❌ Publishing (not yet)
- ❌ IDE integration (not yet)

## Contributing

Want to improve Jolt? Great! Key areas:
1. Better test runner integration
2. Version range resolution
3. Parallel workspace builds
4. Publishing support
5. IDE plugins

## License

MIT License - See LICENSE file for details.

Happy coding with Jolt! 🎉
