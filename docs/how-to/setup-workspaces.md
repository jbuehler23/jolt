# How to Setup Workspaces

This guide shows you how to use Jolt workspaces to manage multiple related projects together.

## What is a Workspace?

A workspace is a collection of related projects (called "members") that:
- Share dependencies
- Build together
- Can reference each other
- Use a common configuration

Think of it like a monorepo for Java projects.

## When to Use Workspaces

Use workspaces when you have:
- Multiple services that work together (microservices)
- A library with multiple modules
- Shared code across multiple applications
- Common utilities used by several projects

## Quick Start

Create a workspace structure:

```bash
mkdir my-workspace
cd my-workspace

# Create workspace manifest
cat > Jolt.toml <<EOF
[workspace]
members = [
    "common",
    "service-a",
    "service-b"
]
EOF

# Create member projects
jolt new common --lib
jolt new service-a
jolt new service-b
```

Build all projects:

```bash
jolt build
```

## Workspace Structure

A typical workspace layout:

```
my-workspace/
├── Jolt.toml              # Workspace manifest
├── common/
│   ├── Jolt.toml         # Member project
│   └── src/
├── service-a/
│   ├── Jolt.toml         # Member project
│   └── src/
└── service-b/
    ├── Jolt.toml         # Member project
    └── src/
```

## Creating a Workspace

### 1. Root Workspace Manifest

Create `Jolt.toml` in the workspace root:

```toml
[workspace]
members = [
    "common",
    "service-a",
    "service-b"
]

# Optional: shared configuration
[workspace.dependencies]
"org.slf4j:slf4j-api" = "2.0.9"
"com.google.guava:guava" = "32.1.3-jre"

[workspace.dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
```

### 2. Member Projects

Each member has its own `Jolt.toml`:

**common/Jolt.toml**:
```toml
[package]
name = "common"
version = "0.1.0"

[dependencies]
# Inherits from workspace
workspace = true
```

**service-a/Jolt.toml**:
```toml
[package]
name = "service-a"
version = "0.1.0"
main-class = "com.example.ServiceA"

[dependencies]
# Reference another workspace member
"common" = { path = "../common" }

# Inherits from workspace
workspace = true

# Additional dependencies
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
```

## Building Workspaces

### Build All Members

From workspace root:

```bash
jolt build
```

This builds all member projects in dependency order.

### Build Specific Member

From workspace root:

```bash
jolt build --package service-a
```

Or from member directory:

```bash
cd service-a
jolt build
```

### Clean All Members

```bash
jolt clean
```

## Workspace Dependencies

### Shared Dependencies

Define dependencies once in workspace root:

```toml
[workspace]
members = ["common", "service-a", "service-b"]

[workspace.dependencies]
"org.slf4j:slf4j-api" = "2.0.9"
"com.google.guava:guava" = "32.1.3-jre"

[workspace.dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
"org.mockito:mockito-core" = "5.8.0"
```

Members inherit these dependencies:

```toml
[package]
name = "service-a"
version = "0.1.0"

[dependencies]
workspace = true  # Inherits workspace dependencies
```

### Member-Specific Dependencies

Add additional dependencies in member projects:

```toml
[package]
name = "service-a"
version = "0.1.0"

[dependencies]
workspace = true  # Inherits workspace dependencies

# Additional dependencies specific to service-a
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
```

### Inter-Member Dependencies

Reference other workspace members:

```toml
[package]
name = "service-a"
version = "0.1.0"

[dependencies]
"common" = { path = "../common" }  # Reference sibling project
workspace = true
```

## Example: Microservices Workspace

Let's build a complete microservices workspace:

### 1. Create Workspace

```bash
mkdir ecommerce
cd ecommerce
```

### 2. Create Workspace Manifest

**Jolt.toml**:
```toml
[workspace]
members = [
    "common",
    "user-service",
    "product-service",
    "order-service"
]

[workspace.dependencies]
"org.slf4j:slf4j-api" = "2.0.9"
"ch.qos.logback:logback-classic" = "1.4.14"
"com.google.code.gson:gson" = "2.10.1"

[workspace.dependencies.test]
"org.junit.jupiter:junit-jupiter" = "5.10.1"
"org.mockito:mockito-core" = "5.8.0"
```

### 3. Create Common Library

```bash
jolt new common --lib
```

**common/Jolt.toml**:
```toml
[package]
name = "common"
version = "0.1.0"
description = "Shared utilities and models"

[dependencies]
workspace = true
```

**common/src/main/java/com/ecommerce/common/User.java**:
```java
package com.ecommerce.common;

public class User {
    private Long id;
    private String email;
    private String name;

    // Constructors, getters, setters
}
```

### 4. Create User Service

```bash
jolt new user-service --spring-boot
```

**user-service/Jolt.toml**:
```toml
[package]
name = "user-service"
version = "0.1.0"
main-class = "com.ecommerce.users.Application"

[dependencies]
"common" = { path = "../common" }
workspace = true
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"
"com.h2database:h2" = "2.2.224"

[dependencies.test]
workspace = true
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### 5. Create Product Service

```bash
jolt new product-service --spring-boot
```

**product-service/Jolt.toml**:
```toml
[package]
name = "product-service"
version = "0.1.0"
main-class = "com.ecommerce.products.Application"

[dependencies]
"common" = { path = "../common" }
workspace = true
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"
"com.h2database:h2" = "2.2.224"

[dependencies.test]
workspace = true
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### 6. Create Order Service

```bash
jolt new order-service --spring-boot
```

**order-service/Jolt.toml**:
```toml
[package]
name = "order-service"
version = "0.1.0"
main-class = "com.ecommerce.orders.Application"

[dependencies]
"common" = { path = "../common" }
workspace = true
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"
"com.h2database:h2" = "2.2.224"

[dependencies.test]
workspace = true
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### 7. Build Everything

```bash
# From workspace root
jolt build
```

Output:

```
Building workspace with 4 members
   Compiling common v0.1.0
    Finished common in 1.2s
   Compiling user-service v0.1.0
    Finished user-service in 2.3s
   Compiling product-service v0.1.0
    Finished product-service in 2.1s
   Compiling order-service v0.1.0
    Finished order-service in 2.2s
```

## Running Workspace Services

### Run Individual Service

```bash
# From workspace root
cd user-service
jolt run

# Or from workspace root
jolt run --package user-service
```

### Run All Services

Use a script to run all services:

**start-all.sh**:
```bash
#!/bin/bash

cd user-service && jolt run &
USER_PID=$!

cd ../product-service && jolt run &
PRODUCT_PID=$!

cd ../order-service && jolt run &
ORDER_PID=$!

# Wait for all services
wait $USER_PID $PRODUCT_PID $ORDER_PID
```

Make executable and run:

```bash
chmod +x start-all.sh
./start-all.sh
```

## Testing Workspaces

### Test All Members

```bash
jolt test
```

### Test Specific Member

```bash
jolt test --package common
```

### Test with Dependencies

When testing a member, Jolt automatically builds its workspace dependencies:

```bash
cd user-service
jolt test
# Automatically builds 'common' first
```

## Workspace Configuration

### Shared Build Configuration

**Workspace root Jolt.toml**:
```toml
[workspace]
members = ["common", "service-a", "service-b"]

[workspace.build]
java-version = 21
compiler-args = ["-parameters", "-Xlint:unchecked"]
```

Members inherit this configuration unless they override it.

### Per-Member Configuration

**service-a/Jolt.toml**:
```toml
[package]
name = "service-a"
version = "0.1.0"

[build]
# Override workspace java-version
java-version = 17
```

## Advanced Patterns

### Conditional Member Inclusion

Include members based on environment:

```toml
[workspace]
members = [
    "common",
    "service-a",
    "service-b"
]

# Development only
[workspace.dev]
members = [
    "test-utilities",
    "mock-services"
]
```

### Exclude Members

Exclude specific members from builds:

```bash
jolt build --exclude test-utilities
```

### Build Order

Jolt automatically determines build order based on dependencies:

```
1. common (no dependencies)
2. service-a (depends on common)
3. service-b (depends on common)
4. api-gateway (depends on service-a, service-b)
```

## Version Management

### Synchronized Versions

Keep all members at the same version:

```toml
[workspace]
members = ["common", "service-a", "service-b"]
version = "0.1.0"  # Shared version
```

Members omit version:

```toml
[package]
name = "service-a"
# version inherited from workspace
```

### Independent Versions

Each member can have its own version:

```toml
[package]
name = "service-a"
version = "1.0.0"
```

## Packaging Workspaces

### Package All Members

```bash
jolt package
```

Creates JARs for all workspace members:

```
common/target/common-0.1.0-jar-with-dependencies.jar
service-a/target/service-a-0.1.0-jar-with-dependencies.jar
service-b/target/service-b-0.1.0-jar-with-dependencies.jar
```

### Package Specific Member

```bash
jolt package --package service-a
```

## Docker Compose

Run workspace services with Docker Compose:

**docker-compose.yml**:
```yaml
version: '3.8'

services:
  user-service:
    build:
      context: ./user-service
      dockerfile: Dockerfile
    ports:
      - "8081:8080"

  product-service:
    build:
      context: ./product-service
      dockerfile: Dockerfile
    ports:
      - "8082:8080"

  order-service:
    build:
      context: ./order-service
      dockerfile: Dockerfile
    ports:
      - "8083:8080"
    depends_on:
      - user-service
      - product-service
```

Start all services:

```bash
docker-compose up
```

## Best Practices

### 1. Keep Common Code in Shared Library

Extract shared code to a common library:

```
workspace/
├── common/          # Shared models, utilities
├── service-a/       # Uses common
└── service-b/       # Uses common
```

### 2. Use Consistent Versioning

Synchronize versions across workspace members:

```toml
[workspace]
version = "0.1.0"
```

### 3. Minimize Cross-Dependencies

Avoid circular dependencies between services:

```
✅ Good:
service-a → common
service-b → common

❌ Bad:
service-a → service-b → service-a
```

### 4. Use Workspace Dependencies

Define common dependencies once:

```toml
[workspace.dependencies]
"org.slf4j:slf4j-api" = "2.0.9"
```

### 5. Test Incrementally

Test individual members during development:

```bash
cd service-a
jolt test
```

### 6. Build from Root

Build entire workspace before deployment:

```bash
jolt build
jolt test
```

## What's Next?

- **[Creating Java Apps](create-java-app.md)** - Create new projects
- **[Managing Dependencies](manage-dependencies.md)** - Dependency management
- **[Packaging for Deployment](package-for-deployment.md)** - Package workspace members
- **[Reference: Jolt.toml](../reference/jolt-toml-reference.md)** - Complete configuration reference

## Additional Resources

- See `examples/workspace-demo/` for a complete example
- [Cargo Workspaces](https://doc.rust-lang.org/book/ch14-03-cargo-workspaces.html) - Similar concept in Rust
