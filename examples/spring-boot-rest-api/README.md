# Spring Boot REST API Example

This example demonstrates how to create a Spring Boot REST API using Jolt.

## Features

- RESTful API with Spring Boot 3.2
- Simple Hello World endpoint
- Health check endpoint
- JUnit 5 tests

## Building and Running

```bash
# Build the project
jolt build

# Run the application
jolt run

# Run tests
jolt test

# Package as executable JAR
jolt package --uber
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
curl http://localhost:8080/api/hello?name=Jolt
curl http://localhost:8080/api/health
```

## Project Structure

```
spring-boot-rest-api/
├── Jolt.toml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       ├── Application.java
│   │   │       └── controller/
│   │   │           └── HelloController.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/example/
│               └── ApplicationTests.java
```

## Creating Your Own

To create a new Spring Boot project with Jolt:

```bash
jolt new my-spring-app --spring-boot --package com.mycompany
cd my-spring-app
jolt build
jolt run
```
