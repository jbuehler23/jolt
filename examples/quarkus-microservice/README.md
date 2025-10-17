# Quarkus Microservice Example

This example demonstrates how to create a Quarkus microservice using Jolt.

## Features

- RESTful API with Quarkus 3.20
- Simple Hello World endpoint
- Health check endpoint
- JUnit 5 and REST Assured tests
- Native image compilation support

## Building and Running

```bash
# Build the project
jolt build

# Run the application
jolt run

# Run tests
jolt test

# Package as uber-JAR
jolt package --uber

# Build native image (requires GraalVM)
jolt native-build
```

## API Endpoints

Once running, the application is available at `http://localhost:8080`:

- `GET /api/hello?name=YourName` - Returns a greeting message
- `GET /api/health` - Returns application health status

## Testing the API

```bash
# Start the application
jolt run

# In another terminal:
curl http://localhost:8080/api/hello
curl http://localhost:8080/api/hello?name=Quarkus
curl http://localhost:8080/api/health
```

## Native Image Compilation

Quarkus has excellent native image support:

```bash
# Build native executable (requires GraalVM)
jolt native-build

# Run the native executable
./target/quarkus-microservice-native

# Compare startup times
time ./target/quarkus-microservice-native  # ~0.05s startup!
time java -jar target/quarkus-microservice-0.1.0-jar-with-dependencies.jar  # ~2-3s startup
```

## Project Structure

```
quarkus-microservice/
├── Jolt.toml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       └── GreetingResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/example/
│               └── GreetingResourceTest.java
```

## Creating Your Own

To create a new Quarkus project with Jolt:

```bash
jolt new my-quarkus-app --quarkus --package com.mycompany
cd my-quarkus-app
jolt build
jolt run
```

## Why Quarkus?

Quarkus is a Kubernetes-native Java framework tailored for GraalVM and HotSpot:

- **Supersonic Startup**: Millisecond startup times with native images
- **Low Memory Footprint**: Uses significantly less memory than traditional Java apps
- **Developer Joy**: Hot reload, unified configuration, zero config
- **Container-First**: Optimized for containerized environments

Perfect for microservices, serverless, and cloud-native applications!
