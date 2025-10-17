# How to Build a Quarkus Microservice

This guide shows you how to create and build a Quarkus microservice with Jolt.

## Quick Start

Create a new Quarkus project:

```bash
jolt new my-service --quarkus
cd my-service
```

Build and run:

```bash
jolt build
jolt run
```

Your Quarkus application starts on `http://localhost:8080` in just milliseconds!

## Why Quarkus?

Quarkus is designed for:
- **Fast Startup** - Starts in milliseconds
- **Low Memory** - Minimal memory footprint
- **Native Images** - GraalVM native compilation
- **Kubernetes-Native** - Built for cloud deployment
- **Developer Joy** - Live reload, unified configuration

## Project Structure

Jolt generates a complete Quarkus project:

```
my-service/
├── Jolt.toml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       └── GreetingResource.java    # JAX-RS Resource
│   │   └── resources/
│   │       └── application.properties       # Quarkus configuration
│   └── test/
│       └── java/
│           └── com/example/
│               └── GreetingResourceTest.java # REST Assured tests
└── target/
```

## Understanding the Generated Files

### GreetingResource.java

A JAX-RS REST resource:

```java
package com.example;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/hello")
public class GreetingResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public GreetingResponse hello(@QueryParam("name") @DefaultValue("World") String name) {
        return new GreetingResponse("Hello, " + name + "!");
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public GreetingResponse greet(GreetRequest request) {
        return new GreetingResponse("Hello, " + request.name() + "!");
    }
}

record GreetingResponse(String message) {}
record GreetRequest(String name) {}
```

### application.properties

Quarkus configuration:

```properties
quarkus.http.port=8080
```

## Building Your Application

### Development Build

Build the application:

```bash
jolt build
```

This compiles your Java code quickly.

### Running the Application

Start the Quarkus server:

```bash
jolt run
```

The server starts in milliseconds. You'll see:

```
__  ____  __  _____   ___  __ ____  ______
 --/ __ \/ / / / _ | / _ \/ //_/ / / / __/
 -/ /_/ / /_/ / __ |/ , _/ ,< / /_/ /\ \
--\___\_\____/_/ |_/_/|_/_/|_|\____/___/
INFO  [io.quarkus] (main) my-service 0.1.0 on JVM started in 0.912s.
```

### Testing the API

Test the endpoints:

```bash
# GET request
curl http://localhost:8080/hello
# {"message":"Hello, World!"}

curl http://localhost:8080/hello?name=Quarkus
# {"message":"Hello, Quarkus!"}

# POST request
curl -X POST http://localhost:8080/hello \
  -H "Content-Type: application/json" \
  -d '{"name":"Developer"}'
# {"message":"Hello, Developer!"}
```

## Adding Quarkus Extensions

Quarkus uses "extensions" for additional functionality. Add them to `Jolt.toml`:

### Hibernate ORM with Panache

Simplified JPA with Panache:

```toml
[dependencies]
"io.quarkus:quarkus-hibernate-orm-panache" = "3.20.0"
"io.quarkus:quarkus-jdbc-postgresql" = "3.20.0"
```

### RESTEasy Reactive with Jackson

Already included in the template, but here's how to add more serialization:

```toml
[dependencies]
"io.quarkus:quarkus-resteasy-reactive-jackson" = "3.20.0"
"io.quarkus:quarkus-resteasy-reactive-jsonb" = "3.20.0"
```

### SmallRye Health

Kubernetes health checks:

```toml
[dependencies]
"io.quarkus:quarkus-smallrye-health" = "3.20.0"
```

### Reactive Messaging

Event-driven architecture:

```toml
[dependencies]
"io.quarkus:quarkus-smallrye-reactive-messaging-kafka" = "3.20.0"
```

### Security

JWT authentication:

```toml
[dependencies]
"io.quarkus:quarkus-smallrye-jwt" = "3.20.0"
"io.quarkus:quarkus-security" = "3.20.0"
```

## Creating a REST API

Let's create a complete REST API for managing products.

### 1. Create the Product Entity

Create `src/main/java/com/example/model/Product.java`:

```java
package com.example.model;

public class Product {
    private Long id;
    private String name;
    private String description;
    private double price;

    // Constructors, getters, setters

    public Product() {}

    public Product(Long id, String name, String description, double price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
    }

    // Getters and setters
}
```

### 2. Create the Product Service

Create `src/main/java/com/example/service/ProductService.java`:

```java
package com.example.service;

import com.example.model.Product;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class ProductService {
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public List<Product> listAll() {
        return new ArrayList<>(products.values());
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product create(Product product) {
        product.setId(idCounter.incrementAndGet());
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> update(Long id, Product product) {
        if (!products.containsKey(id)) {
            return Optional.empty();
        }
        product.setId(id);
        products.put(id, product);
        return Optional.of(product);
    }

    public boolean delete(Long id) {
        return products.remove(id) != null;
    }
}
```

### 3. Create the Product Resource

Create `src/main/java/com/example/resource/ProductResource.java`:

```java
package com.example.resource;

import com.example.model.Product;
import com.example.service.ProductService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    ProductService productService;

    @GET
    public List<Product> list() {
        return productService.listAll();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        return productService.findById(id)
            .map(product -> Response.ok(product).build())
            .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response create(Product product) {
        Product created = productService.create(product);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Product product) {
        return productService.update(id, product)
            .map(updated -> Response.ok(updated).build())
            .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = productService.delete(id);
        return deleted
            ? Response.noContent().build()
            : Response.status(Response.Status.NOT_FOUND).build();
    }
}
```

### 4. Build and Test

```bash
jolt build
jolt run
```

Test the API:

```bash
# Create a product
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 1299.99
  }'

# List all products
curl http://localhost:8080/products

# Get specific product
curl http://localhost:8080/products/1

# Update product
curl -X PUT http://localhost:8080/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Pro",
    "description": "High-performance laptop with upgrades",
    "price": 1499.99
  }'

# Delete product
curl -X DELETE http://localhost:8080/products/1
```

## Configuration

### Custom Port

Edit `src/main/resources/application.properties`:

```properties
quarkus.http.port=3000
```

### Development Mode Configuration

Quarkus has special support for dev mode. Create different profiles:

```properties
# Default (production)
quarkus.http.port=8080

# Development profile
%dev.quarkus.http.port=8080
%dev.quarkus.log.level=DEBUG

# Test profile
%test.quarkus.http.port=8081
```

### CORS Configuration

Enable CORS for web frontends:

```properties
quarkus.http.cors=true
quarkus.http.cors.origins=http://localhost:3000
quarkus.http.cors.methods=GET,POST,PUT,DELETE
```

### Database Configuration

PostgreSQL configuration:

```properties
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=postgres
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/mydb

quarkus.hibernate-orm.database.generation=update
```

## Native Image Compilation

Quarkus excels at native image compilation:

```bash
jolt native-build
```

This creates a native executable in `target/my-service`.

Run the native executable:

```bash
./target/my-service
```

Startup time is typically under 20ms with memory usage around 20-30MB!

### Native Image Configuration

If you need reflection configuration, create `src/main/resources/reflection-config.json`:

```json
[
  {
    "name": "com.example.model.Product",
    "allDeclaredFields": true,
    "allDeclaredMethods": true
  }
]
```

### Automatic Configuration Generation

Use the tracing agent to automatically generate reflection configuration:

```bash
jolt native-build --agent
```

This runs your application with the agent, exercises the code paths, and generates configuration automatically.

## Testing

### Unit Tests

Create `src/test/java/com/example/service/ProductServiceTest.java`:

```java
package com.example.service;

import com.example.model.Product;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    @Test
    void testCreateProduct() {
        ProductService service = new ProductService();
        Product product = new Product(null, "Test", "Description", 99.99);

        Product created = service.create(product);

        assertNotNull(created.getId());
        assertEquals("Test", created.getName());
        assertEquals(99.99, created.getPrice());
    }
}
```

### REST Assured Tests

Quarkus includes REST Assured for API testing:

```java
package com.example.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class ProductResourceTest {

    @Test
    void testListEndpoint() {
        given()
          .when().get("/products")
          .then()
             .statusCode(200)
             .contentType("application/json");
    }

    @Test
    void testCreateProduct() {
        given()
          .contentType("application/json")
          .body("{\"name\":\"Test\",\"description\":\"Test product\",\"price\":99.99}")
          .when().post("/products")
          .then()
             .statusCode(201)
             .body("name", is("Test"))
             .body("price", is(99.99f));
    }
}
```

Run tests:

```bash
jolt test
```

## Packaging for Deployment

### Uber-JAR

Create an executable JAR:

```bash
jolt package
```

Run the JAR:

```bash
java -jar target/my-service-0.1.0-jar-with-dependencies.jar
```

### Container Image

Quarkus can generate optimized container images. Add Docker extension:

```toml
[dependencies]
"io.quarkus:quarkus-container-image-docker" = "3.20.0"
```

Then configure in `application.properties`:

```properties
quarkus.container-image.build=true
quarkus.container-image.group=mycompany
quarkus.container-image.name=my-service
quarkus.container-image.tag=1.0.0
```

Build and push:

```bash
jolt build
docker push mycompany/my-service:1.0.0
```

## Performance Comparison

Here's a typical comparison between JVM and native modes:

| Metric           | JVM Mode | Native Mode |
|------------------|----------|-------------|
| Startup Time     | ~1s      | ~0.02s      |
| Memory (RSS)     | ~150MB   | ~20MB       |
| Build Time       | ~5s      | ~2min       |
| Disk Size        | ~15MB    | ~35MB       |

Native mode is ideal for:
- Microservices
- Serverless functions
- Cloud deployments
- CLI tools

JVM mode is better for:
- Development (faster builds)
- Dynamic workloads
- Maximum throughput

## What's Next?

- **[Creating Native Images](create-native-image.md)** - Deep dive into native compilation
- **[Packaging for Deployment](package-for-deployment.md)** - Production deployment strategies
- **[Managing Dependencies](manage-dependencies.md)** - Advanced dependency management
- **[Tutorial: REST API](../tutorials/03-rest-api-tutorial.md)** - Complete REST API tutorial
- **[Tutorial: Database Integration](../tutorials/04-database-integration.md)** - Add database persistence

## Troubleshooting

### Port Already in Use

Change the port in `application.properties`:

```properties
quarkus.http.port=8081
```

### Native Build Fails

Ensure GraalVM is installed:

```bash
# Check GraalVM
java -version

# Install native-image
gu install native-image
```

### Reflection Issues in Native Mode

Use the tracing agent:

```bash
jolt native-build --agent
```

Or manually configure reflection in `reflection-config.json`.

### Dependencies Not Resolving

Clean and rebuild:

```bash
jolt clean
jolt build
```

## Additional Resources

- [Quarkus Guides](https://quarkus.io/guides/)
- [Quarkus Extensions](https://quarkus.io/extensions/)
- [GraalVM Documentation](https://www.graalvm.org/latest/docs/)
