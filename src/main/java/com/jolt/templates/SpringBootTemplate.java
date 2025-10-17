package com.jolt.templates;

import com.jolt.core.ManifestParser;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Template for creating Spring Boot projects
 */
public class SpringBootTemplate {

    private static final String SPRING_BOOT_VERSION = "3.2.0";

    public void generate(Path projectRoot, String projectName, String packageName) throws IOException {
        // Create directory structure
        String packagePath = packageName.replace('.', '/');
        Path javaDir = projectRoot.resolve("src/main/java").resolve(packagePath);
        Path resourcesDir = projectRoot.resolve("src/main/resources");
        Path testDir = projectRoot.resolve("src/test/java").resolve(packagePath);

        Files.createDirectories(javaDir);
        Files.createDirectories(resourcesDir);
        Files.createDirectories(testDir);

        // Create Jolt.toml with Spring Boot dependencies
        createManifest(projectRoot, projectName, packageName);

        // Create main Application class
        createApplicationClass(javaDir, packageName);

        // Create a sample REST controller
        Path controllerDir = javaDir.resolve("controller");
        Files.createDirectories(controllerDir);
        createRestController(controllerDir, packageName);

        // Create application.properties
        createApplicationProperties(resourcesDir);

        // Create test class
        createTestClass(testDir, packageName);

        // Create .gitignore
        createGitignore(projectRoot);
    }

    private void createManifest(Path projectRoot, String projectName, String packageName) throws IOException {
        JoltManifest manifest = new JoltManifest();

        // Package info
        JoltManifest.PackageInfo packageInfo = new JoltManifest.PackageInfo();
        packageInfo.setName(projectName);
        packageInfo.setVersion("0.1.0");
        packageInfo.setAuthors(List.of(System.getProperty("user.name")));
        packageInfo.setDescription("A Spring Boot application built with Jolt");
        packageInfo.setMainClass(packageName + ".Application");
        manifest.setPackageInfo(packageInfo);

        // Build config
        JoltManifest.BuildConfig buildConfig = new JoltManifest.BuildConfig();
        buildConfig.setJavaVersion(21);
        manifest.setBuild(buildConfig);

        // Spring Boot dependencies
        Map<String, Dependency> dependencies = new HashMap<>();
        dependencies.put("org.springframework.boot:spring-boot-starter-web",
            new Dependency("org.springframework.boot", "spring-boot-starter-web", SPRING_BOOT_VERSION));

        manifest.setDependencies(dependencies);

        // Dev dependencies (for testing)
        Map<String, Dependency> devDependencies = new HashMap<>();
        devDependencies.put("org.springframework.boot:spring-boot-starter-test",
            new Dependency("org.springframework.boot", "spring-boot-starter-test", SPRING_BOOT_VERSION));
        manifest.setDevDependencies(devDependencies);

        // Write manifest
        Path manifestPath = projectRoot.resolve("Jolt.toml");
        ManifestParser.write(manifestPath, manifest);
    }

    private void createApplicationClass(Path javaDir, String packageName) throws IOException {
        String content = """
package %s;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
""".formatted(packageName);

        Files.writeString(javaDir.resolve("Application.java"), content);
    }

    private void createRestController(Path controllerDir, String packageName) throws IOException {
        String content = """
package %s.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HelloController {

    @GetMapping("/hello")
    public HelloResponse hello(@RequestParam(defaultValue = "World") String name) {
        return new HelloResponse("Hello, " + name + "!");
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("UP", System.currentTimeMillis());
    }

    record HelloResponse(String message) {}
    record HealthResponse(String status, long timestamp) {}
}
""".formatted(packageName);

        Files.writeString(controllerDir.resolve("HelloController.java"), content);
    }

    private void createApplicationProperties(Path resourcesDir) throws IOException {
        String content = """
# Server Configuration
server.port=8080

# Application Name
spring.application.name=spring-boot-app

# Logging
logging.level.root=INFO
logging.level.com.example=DEBUG

# Actuator (if enabled)
management.endpoints.web.exposure.include=health,info
""";

        Files.writeString(resourcesDir.resolve("application.properties"), content);
    }

    private void createTestClass(Path testDir, String packageName) throws IOException {
        String content = """
package %s;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTests {

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
    }
}
""".formatted(packageName);

        Files.writeString(testDir.resolve("ApplicationTests.java"), content);
    }

    private void createGitignore(Path projectRoot) throws IOException {
        String content = """
target/
*.class
*.jar
*.log
.jolt/
Jolt.lock

# IDE files
.idea/
*.iml
.vscode/
.settings/
.project
.classpath

# OS files
.DS_Store
Thumbs.db
""";

        Files.writeString(projectRoot.resolve(".gitignore"), content);
    }
}
