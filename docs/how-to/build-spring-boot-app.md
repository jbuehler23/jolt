# How to Build a Spring Boot Application

This guide shows you how to create and build a Spring Boot REST API with Jolt.

## Quick Start

Create a new Spring Boot project:

```bash
jolt new my-api --spring-boot
cd my-api
```

Build and run:

```bash
jolt build
jolt run
```

Your Spring Boot application starts on `http://localhost:8080`.

## Project Structure

Jolt generates a complete Spring Boot project:

```
my-api/
├── Jolt.toml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/
│   │   │       ├── Application.java           # @SpringBootApplication
│   │   │       └── controller/
│   │   │           └── HelloController.java   # REST Controller
│   │   └── resources/
│   │       └── application.properties         # Spring configuration
│   └── test/
│       └── java/
│           └── com/example/
│               └── ApplicationTests.java       # Context load test
└── target/
```

## Understanding the Generated Files

### Application.java

The main Spring Boot application class:

```java
package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### HelloController.java

A simple REST controller with example endpoints:

```java
package com.example.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HelloController {

    @GetMapping("/hello")
    public HelloResponse hello(@RequestParam(defaultValue = "World") String name) {
        return new HelloResponse("Hello, " + name + "!");
    }

    @PostMapping("/greet")
    public HelloResponse greet(@RequestBody GreetRequest request) {
        return new HelloResponse("Hello, " + request.name() + "!");
    }
}

record HelloResponse(String message) {}
record GreetRequest(String name) {}
```

### application.properties

Spring Boot configuration:

```properties
server.port=8080
spring.application.name=my-api
```

## Building Your Application

### Development Build

Build the application:

```bash
jolt build
```

This compiles your Java code and prepares it for running.

### Running the Application

Start the Spring Boot server:

```bash
jolt run
```

The server starts and listens on port 8080. You'll see Spring Boot's banner and startup logs.

### Testing the API

Test the endpoints with curl:

```bash
# GET request
curl http://localhost:8080/api/hello
# {"message":"Hello, World!"}

curl http://localhost:8080/api/hello?name=Jolt
# {"message":"Hello, Jolt!"}

# POST request
curl -X POST http://localhost:8080/api/greet \
  -H "Content-Type: application/json" \
  -d '{"name":"Developer"}'
# {"message":"Hello, Developer!"}
```

## Adding Dependencies

Spring Boot applications often need additional dependencies. Add them to `Jolt.toml`:

### Spring Data JPA

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-data-jpa" = "3.2.0"
"com.h2database:h2" = "2.2.224"

[dependencies.test]
"org.springframework.boot:spring-boot-starter-test" = "3.2.0"
```

### Spring Security

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-security" = "3.2.0"
```

### Spring Validation

```toml
[dependencies]
"org.springframework.boot:spring-boot-starter-web" = "3.2.0"
"org.springframework.boot:spring-boot-starter-validation" = "3.2.0"
```

## Creating a REST API

Let's create a more complete REST API for managing tasks.

### 1. Create the Task Entity

Create `src/main/java/com/example/model/Task.java`:

```java
package com.example.model;

import java.time.LocalDateTime;

public class Task {
    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;

    // Constructors, getters, setters
}
```

### 2. Create the Task Service

Create `src/main/java/com/example/service/TaskService.java`:

```java
package com.example.service;

import com.example.model.Task;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public Optional<Task> getTask(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task createTask(Task task) {
        task.setId(idCounter.incrementAndGet());
        tasks.put(task.getId(), task);
        return task;
    }

    public Optional<Task> updateTask(Long id, Task task) {
        if (!tasks.containsKey(id)) {
            return Optional.empty();
        }
        task.setId(id);
        tasks.put(id, task);
        return Optional.of(task);
    }

    public boolean deleteTask(Long id) {
        return tasks.remove(id) != null;
    }
}
```

### 3. Create the Task Controller

Create `src/main/java/com/example/controller/TaskController.java`:

```java
package com.example.controller;

import com.example.model.Task;
import com.example.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTask(@PathVariable Long id) {
        return taskService.getTask(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Task createTask(@RequestBody Task task) {
        return taskService.createTask(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task task) {
        return taskService.updateTask(id, task)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        return taskService.deleteTask(id)
            ? ResponseEntity.ok().build()
            : ResponseEntity.notFound().build();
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
# Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn Jolt",
    "description": "Build a Spring Boot app with Jolt",
    "completed": false
  }'

# Get all tasks
curl http://localhost:8080/api/tasks

# Get specific task
curl http://localhost:8080/api/tasks/1

# Update task
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn Jolt",
    "description": "Build a Spring Boot app with Jolt",
    "completed": true
  }'

# Delete task
curl -X DELETE http://localhost:8080/api/tasks/1
```

## Configuration

### Custom Port

Edit `src/main/resources/application.properties`:

```properties
server.port=3000
```

### Development Profile

Create `src/main/resources/application-dev.properties`:

```properties
server.port=8080
logging.level.com.example=DEBUG
spring.devtools.restart.enabled=true
```

Run with profile:

```bash
jolt run -- --spring.profiles.active=dev
```

### External Configuration

Override properties via environment variables:

```bash
export SERVER_PORT=9000
jolt run
```

Or via command line:

```bash
jolt run -- --server.port=9000
```

## Packaging for Deployment

Create an executable JAR:

```bash
jolt package
```

This creates `target/my-api-0.1.0-jar-with-dependencies.jar`.

Run the JAR:

```bash
java -jar target/my-api-0.1.0-jar-with-dependencies.jar
```

## Testing

### Unit Tests

Create `src/test/java/com/example/service/TaskServiceTest.java`:

```java
package com.example.service;

import com.example.model.Task;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @Test
    void testCreateTask() {
        TaskService service = new TaskService();
        Task task = new Task();
        task.setTitle("Test Task");

        Task created = service.createTask(task);

        assertNotNull(created.getId());
        assertEquals("Test Task", created.getTitle());
    }
}
```

### Integration Tests

Spring Boot starter-test includes everything you need:

```java
package com.example.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testGetAllTasks() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/tasks", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}
```

Run tests:

```bash
jolt test
```

## What's Next?

- **[Creating Native Images](create-native-image.md)** - Compile to native executable
- **[Packaging for Deployment](package-for-deployment.md)** - Create production-ready JARs
- **[Managing Dependencies](manage-dependencies.md)** - Advanced dependency management
- **[Tutorial: REST API](../tutorials/03-rest-api-tutorial.md)** - Complete REST API tutorial
- **[Tutorial: Database Integration](../tutorials/04-database-integration.md)** - Add database persistence

## Troubleshooting

### Port Already in Use

Change the port in `application.properties`:

```properties
server.port=8081
```

### Dependencies Not Resolving

Check that you're using compatible Spring Boot versions:

```bash
jolt clean
jolt build
```

### Hot Reload Not Working

Add Spring DevTools:

```toml
[dependencies]
"org.springframework.boot:spring-boot-devtools" = "3.2.0"
```

Restart the application after code changes.
