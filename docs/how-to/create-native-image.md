# How to Create Native Images

This guide shows you how to compile your Java application to a native executable using GraalVM.

## What is a Native Image?

A native image is a standalone executable compiled ahead-of-time from Java bytecode. Benefits:

- **Fast Startup**: 10-100x faster startup (milliseconds instead of seconds)
- **Low Memory**: 3-5x less memory usage
- **No JVM**: No need for JRE installation
- **Instant Peak Performance**: No warm-up time

## Prerequisites

### Install GraalVM

#### Option 1: SDKMAN (Recommended)

```bash
# Install SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Install GraalVM
sdk install java 21.0.1-graal

# Install native-image
gu install native-image
```

#### Option 2: Manual Installation

Download from [GraalVM Releases](https://www.graalvm.org/downloads/)

```bash
# Linux/macOS
export GRAALVM_HOME=/path/to/graalvm
export PATH=$GRAALVM_HOME/bin:$PATH

# Install native-image
gu install native-image
```

#### Option 3: Package Manager

```bash
# macOS (Homebrew)
brew install --cask graalvm/tap/graalvm-ce-java21
gu install native-image

# Linux (Ubuntu/Debian) - requires manual setup
# Download from graalvm.org and follow instructions
```

### Verify Installation

```bash
java -version
# Should show: Java 21.0.1 (GraalVM CE 21.0.1+...)

native-image --version
# Should show: GraalVM Native Image
```

## Quick Start

Compile your application to native executable:

```bash
jolt native-build
```

This creates a native executable in `target/<project-name>`.

Run the native executable:

```bash
./target/my-app
```

Startup is typically 10-100x faster than the JAR!

## Build Process

### Standard Native Build

Build with standard configuration:

```bash
jolt native-build
```

This:
1. Compiles Java source to bytecode
2. Resolves all dependencies
3. Analyzes reachability
4. Compiles to native code
5. Links everything into executable

**Build time**: 2-5 minutes (first build), 1-2 minutes (incremental)

### Build with Tracing Agent

For applications with reflection, use the tracing agent:

```bash
jolt native-build --agent
```

This:
1. Builds a regular JAR
2. Runs the application with tracing agent
3. Agent records all reflection/resource access
4. Generates configuration files
5. Builds native image with generated config

**Build time**: 3-6 minutes

## Configuration

### Automatic Configuration

Jolt automatically handles most configuration. Your `Jolt.toml` stays simple:

```toml
[package]
name = "my-app"
version = "0.1.0"
main-class = "com.example.Main"
```

### Manual Reflection Configuration

For complex reflection, create `src/main/resources/META-INF/native-image/reflect-config.json`:

```json
[
  {
    "name": "com.example.MyClass",
    "allDeclaredFields": true,
    "allDeclaredMethods": true,
    "allDeclaredConstructors": true
  },
  {
    "name": "com.example.AnotherClass",
    "methods": [
      {"name": "specificMethod", "parameterTypes": ["java.lang.String"]}
    ]
  }
]
```

### Resource Configuration

Include resources in native image, create `resource-config.json`:

```json
{
  "resources": {
    "includes": [
      {"pattern": "application\\.properties"},
      {"pattern": "templates/.*\\.html"},
      {"pattern": "static/.*\\.(css|js|png)"}
    ]
  }
}
```

### JNI Configuration

For JNI usage, create `jni-config.json`:

```json
[
  {
    "name": "com.example.NativeLib",
    "methods": [
      {"name": "nativeMethod", "parameterTypes": ["int", "java.lang.String"]}
    ]
  }
]
```

### Proxy Configuration

For dynamic proxies, create `proxy-config.json`:

```json
[
  ["com.example.Interface1", "com.example.Interface2"],
  ["java.lang.Runnable"]
]
```

## Framework-Specific Guides

### Spring Boot Native

Spring Boot has excellent native image support:

```bash
# Create Spring Boot project
jolt new my-api --spring-boot
cd my-api

# Build native image
jolt native-build
```

Spring Boot automatically provides most configuration. For custom needs, add to `application.properties`:

```properties
spring.native.remove-unused-autoconfig=true
spring.native.remove-yaml-support=true
```

**Typical results:**
- Startup: 50-80ms (vs 2-3s for JVM)
- Memory: 50-70MB (vs 200-300MB for JVM)
- Build time: 3-5 minutes

### Quarkus Native

Quarkus is designed for native images:

```bash
# Create Quarkus project
jolt new my-service --quarkus
cd my-service

# Build native image
jolt native-build
```

**Typical results:**
- Startup: 15-30ms (vs 1s for JVM)
- Memory: 20-40MB (vs 100-150MB for JVM)
- Build time: 2-4 minutes

Quarkus provides the best native image experience!

### Plain Java Application

For plain Java apps, some manual configuration may be needed:

```bash
# Build with tracing agent
jolt native-build --agent

# This generates configuration automatically
```

Then run your application through typical usage scenarios during agent mode.

## Optimization

### Build Time Optimization

#### Use Quick Build Mode

For development, use quick build:

```bash
native-image -Ob -jar my-app.jar my-app
```

This skips some optimizations for faster builds (30-50% faster).

#### Use Cached Builds

GraalVM caches analysis results. Subsequent builds are faster:

```
First build:  3-5 minutes
Second build: 1-2 minutes
```

### Runtime Optimization

#### Enable PGO (Profile-Guided Optimization)

Collect profiling data:

```bash
# Build with instrumentation
native-image --pgo-instrument -jar my-app.jar my-app-instrumented

# Run with typical workload
./my-app-instrumented
# This generates default.iprof

# Build optimized native image
native-image --pgo=default.iprof -jar my-app.jar my-app-optimized
```

PGO can improve performance by 10-30%.

#### Memory Configuration

Configure heap size at build time:

```bash
native-image -R:MaxHeapSize=256m -jar my-app.jar my-app
```

Or at runtime:

```bash
./my-app -Xmx256m
```

### Binary Size Optimization

Reduce binary size:

```bash
# Enable compression
native-image -H:+CompressedReferences -jar my-app.jar my-app

# Remove debug info
strip target/my-app

# Use UPX compression (Linux/macOS)
upx --best --lzma target/my-app
```

Typical sizes:
- Without optimization: 50-100MB
- With compression: 30-60MB
- After strip: 25-50MB
- After UPX: 15-30MB

## Common Issues and Solutions

### Issue 1: ClassNotFoundException at Runtime

**Symptom**: Class not found in native image

**Solution**: Add to `reflect-config.json`:

```json
[
  {
    "name": "com.example.MissingClass",
    "allDeclaredFields": true,
    "allDeclaredMethods": true,
    "allDeclaredConstructors": true
  }
]
```

Or use tracing agent:

```bash
jolt native-build --agent
```

### Issue 2: Missing Resources

**Symptom**: Resource files not found

**Solution**: Add to `resource-config.json`:

```json
{
  "resources": {
    "includes": [
      {"pattern": "path/to/resource\\.txt"}
    ]
  }
}
```

### Issue 3: Reflection Errors

**Symptom**: IllegalAccessException or NoSuchMethodException

**Solution**: Enable full reflection for the class:

```json
[
  {
    "name": "com.example.ReflectiveClass",
    "allPublicMethods": true,
    "allDeclaredFields": true
  }
]
```

### Issue 4: Slow Build Times

**Solutions**:

1. **Use more memory**:
   ```bash
   export NATIVE_IMAGE_MEMORY=8g
   jolt native-build
   ```

2. **Use more CPU cores**:
   ```bash
   native-image -J-XX:ActiveProcessorCount=8 -jar my-app.jar my-app
   ```

3. **Use quick build mode** (development):
   ```bash
   native-image -Ob -jar my-app.jar my-app
   ```

### Issue 5: Static Initializers

**Symptom**: Code runs during build instead of runtime

**Solution**: Delay initialization:

```java
// Add to build config
@NativeImageBuildTimeInitialization(MyClass.class)
```

Or configure in `native-image.properties`:

```properties
Args = --initialize-at-build-time=com.example.SafeClass
Args = --initialize-at-run-time=com.example.RuntimeClass
```

## Testing Native Images

### Unit Tests

Regular unit tests work the same:

```bash
jolt test
```

### Native Image Tests

Test the native executable specifically:

```bash
# Build native image
jolt native-build

# Run integration tests against native binary
./target/my-app --test-mode
```

### Performance Testing

Compare JVM vs Native:

```bash
# JVM startup
time java -jar target/my-app-0.1.0-jar-with-dependencies.jar --version

# Native startup
time ./target/my-app --version
```

Measure memory:

```bash
# JVM memory
java -XX:+PrintFlagsFinal -jar my-app.jar | grep MaxHeapSize

# Native memory (Linux)
pmap $(pgrep my-app) | tail -1
```

## Platform-Specific Considerations

### Linux

Works best on Linux. No special configuration needed.

```bash
jolt native-build
./target/my-app
```

### macOS

May require developer signature:

```bash
jolt native-build
codesign -s - target/my-app
./target/my-app
```

On Apple Silicon (M1/M2), ensure you're using GraalVM for ARM64.

### Windows

Requires Visual Studio Build Tools:

1. Install [Visual Studio Build Tools](https://visualstudio.microsoft.com/downloads/)
2. Open "x64 Native Tools Command Prompt"
3. Run build:

```bash
jolt native-build
target\my-app.exe
```

### Cross-Compilation

Native images are platform-specific. To target multiple platforms:

```bash
# Build for current platform
jolt native-build

# For other platforms, use Docker
docker run --rm -v "$PWD":/app -w /app \
  ghcr.io/graalvm/graalvm-ce:java21 \
  bash -c "jolt native-build"
```

## Deployment

### Standalone Binary

Native images are standalone executables:

```bash
# Copy binary to server
scp target/my-app user@server:/usr/local/bin/

# Run directly
ssh user@server /usr/local/bin/my-app
```

No JVM required on the target system!

### Container Image

Create minimal container:

```dockerfile
FROM scratch

COPY target/my-app /app
ENTRYPOINT ["/app"]
```

Build and run:

```bash
docker build -t my-app:native .
docker run my-app:native
```

**Image size**: 15-50MB (vs 150-300MB for JVM-based)

### Serverless

Native images are ideal for serverless:

```bash
# AWS Lambda
# Create native image
jolt native-build

# Package for Lambda
zip function.zip target/my-app

# Deploy
aws lambda create-function \
  --function-name my-function \
  --runtime provided.al2 \
  --handler my-app \
  --zip-file fileb://function.zip
```

**Cold start**: 100-200ms (vs 3-10s for JVM)

## Best Practices

1. **Start with tracing agent**: Use `--agent` flag to generate configuration automatically

2. **Test thoroughly**: Native images have different behavior than JVM

3. **Minimize reflection**: Use direct method calls when possible

4. **Use framework support**: Spring Boot and Quarkus provide excellent native support

5. **Cache builds**: Subsequent builds are much faster

6. **Profile in production**: Use PGO for production builds

7. **Monitor binary size**: Use compression and stripping

8. **Test on target platform**: Native images are platform-specific

## Comparison: JVM vs Native

| Metric           | JVM Mode        | Native Mode     |
|------------------|-----------------|-----------------|
| Startup Time     | 2-5s            | 0.02-0.1s       |
| Memory Usage     | 150-300MB       | 20-80MB         |
| Build Time       | 5-30s           | 2-5 min         |
| Peak Performance | Better (JIT)    | Good (AOT)      |
| Binary Size      | 15MB JAR        | 30-80MB native  |
| Platform         | Portable        | Platform-specific|

## When to Use Native Images

**Use native images when:**
- Fast startup is critical (microservices, CLI tools)
- Low memory footprint is important (cloud, containers)
- No JVM installation desired (desktop apps, utilities)
- Predictable performance is needed (no warm-up)

**Use JVM when:**
- Build time is critical
- Maximum throughput is needed
- Dynamic class loading required
- Portability across platforms is essential

## What's Next?

- **[Packaging for Deployment](package-for-deployment.md)** - Deploy native images
- **[Build Spring Boot App](build-spring-boot-app.md)** - Spring Boot native images
- **[Build Quarkus Microservice](build-quarkus-microservice.md)** - Quarkus native images
- **[Tutorial: Production Deployment](../tutorials/05-production-deployment.md)** - Complete deployment guide

## Additional Resources

- [GraalVM Documentation](https://www.graalvm.org/latest/docs/)
- [GraalVM Native Image Reference](https://www.graalvm.org/latest/reference-manual/native-image/)
- [Spring Native Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/native-image.html)
- [Quarkus Native Guide](https://quarkus.io/guides/building-native-image)
