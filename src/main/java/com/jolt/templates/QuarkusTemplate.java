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
 * Template for creating Quarkus projects
 */
public class QuarkusTemplate {

    private static final String QUARKUS_VERSION = "3.20.0";

    public void generate(Path projectRoot, String projectName, String packageName) throws IOException {
        // Create directory structure
        String packagePath = packageName.replace('.', '/');
        Path javaDir = projectRoot.resolve("src/main/java").resolve(packagePath);
        Path resourcesDir = projectRoot.resolve("src/main/resources");
        Path testDir = projectRoot.resolve("src/test/java").resolve(packagePath);

        Files.createDirectories(javaDir);
        Files.createDirectories(resourcesDir);
        Files.createDirectories(testDir);

        // Create Jolt.toml with Quarkus dependencies
        createManifest(projectRoot, projectName, packageName);

        // Create REST resource
        createGreetingResource(javaDir, packageName);

        // Create application.properties
        createApplicationProperties(resourcesDir);

        // Create test class
        createTestClass(testDir, packageName);

        // Create native configuration directory
        Path nativeConfigDir = resourcesDir.resolve("META-INF").resolve("native-image");
        Files.createDirectories(nativeConfigDir);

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
        packageInfo.setDescription("A Quarkus application built with Jolt");
        packageInfo.setMainClass("io.quarkus.runner.GeneratedMain");
        manifest.setPackageInfo(packageInfo);

        // Build config
        JoltManifest.BuildConfig buildConfig = new JoltManifest.BuildConfig();
        buildConfig.setJavaVersion(21);
        manifest.setBuild(buildConfig);

        // Quarkus dependencies
        Map<String, Dependency> dependencies = new HashMap<>();
        dependencies.put("io.quarkus:quarkus-resteasy-reactive",
            new Dependency("io.quarkus", "quarkus-resteasy-reactive", QUARKUS_VERSION));
        dependencies.put("io.quarkus:quarkus-arc",
            new Dependency("io.quarkus", "quarkus-arc", QUARKUS_VERSION));
        dependencies.put("io.quarkus:quarkus-resteasy-reactive-jackson",
            new Dependency("io.quarkus", "quarkus-resteasy-reactive-jackson", QUARKUS_VERSION));

        manifest.setDependencies(dependencies);

        // Dev dependencies (for testing)
        Map<String, Dependency> devDependencies = new HashMap<>();
        devDependencies.put("io.quarkus:quarkus-junit5",
            new Dependency("io.quarkus", "quarkus-junit5", QUARKUS_VERSION));
        devDependencies.put("io.rest-assured:rest-assured",
            new Dependency("io.rest-assured", "rest-assured", "5.3.0"));
        manifest.setDevDependencies(devDependencies);

        // Write manifest
        Path manifestPath = projectRoot.resolve("Jolt.toml");
        ManifestParser.write(manifestPath, manifest);
    }

    private void createGreetingResource(Path javaDir, String packageName) throws IOException {
        String content = """
package %s;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api")
public class GreetingResource {

    @GET
    @Path("/hello")
    @Produces(MediaType.APPLICATION_JSON)
    public HelloResponse hello(@QueryParam("name") String name) {
        if (name == null || name.isEmpty()) {
            name = "World";
        }
        return new HelloResponse("Hello, " + name + " from Quarkus!");
    }

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public HealthResponse health() {
        return new HealthResponse("UP", System.currentTimeMillis());
    }

    public record HelloResponse(String message) {}
    public record HealthResponse(String status, long timestamp) {}
}
""".formatted(packageName);

        Files.writeString(javaDir.resolve("GreetingResource.java"), content);
    }

    private void createApplicationProperties(Path resourcesDir) throws IOException {
        String content = """
# HTTP Configuration
quarkus.http.port=8080

# Application Name
quarkus.application.name=quarkus-app

# Logging
quarkus.log.level=INFO
quarkus.log.category."com.example".level=DEBUG

# Native Image Configuration
quarkus.native.additional-build-args=--initialize-at-run-time=org.slf4j.LoggerFactory

# Development Mode
%dev.quarkus.log.console.format=%d{HH:mm:ss} %-5p [%c{2.}] (%t) %s%e%n
""";

        Files.writeString(resourcesDir.resolve("application.properties"), content);
    }

    private void createTestClass(Path testDir, String packageName) throws IOException {
        String content = """
package %s;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;

@QuarkusTest
class GreetingResourceTest {

    @Test
    void testHelloEndpoint() {
        RestAssured.given()
            .when().get("/api/hello")
            .then()
            .statusCode(200)
            .body(containsString("Hello"));
    }

    @Test
    void testHealthEndpoint() {
        RestAssured.given()
            .when().get("/api/health")
            .then()
            .statusCode(200)
            .body(containsString("UP"));
    }
}
""".formatted(packageName);

        Files.writeString(testDir.resolve("GreetingResourceTest.java"), content);
    }

    private void createGitignore(Path projectRoot) throws IOException {
        String content = """
target/
*.class
*.jar
*.log
.jolt/
Jolt.lock

# Quarkus
.quarkus/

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
