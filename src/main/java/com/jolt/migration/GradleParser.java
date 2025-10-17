package com.jolt.migration;

import com.jolt.model.Dependency;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses Gradle build.gradle files using regex patterns
 * Supports both Groovy DSL and Kotlin DSL
 */
public class GradleParser {

    // Patterns for Groovy DSL
    private static final Pattern GROUP_PATTERN = Pattern.compile("group\\s*=\\s*['\"]([^'\"]+)['\"]");
    private static final Pattern VERSION_PATTERN = Pattern.compile("version\\s*=\\s*['\"]([^'\"]+)['\"]");

    // Dependency patterns (Groovy)
    private static final Pattern GROOVY_DEP_PATTERN = Pattern.compile(
        "(implementation|api|compileOnly|runtimeOnly|testImplementation|testCompileOnly|testRuntimeOnly)\\s+['\"]([^:]+):([^:]+):([^'\"]+)['\"]"
    );

    // Dependency patterns (Kotlin)
    private static final Pattern KOTLIN_DEP_PATTERN = Pattern.compile(
        "(implementation|api|compileOnly|runtimeOnly|testImplementation|testCompileOnly|testRuntimeOnly)\\(\"([^:]+):([^:]+):([^\"]+)\"\\)"
    );

    // Java version patterns
    private static final Pattern JAVA_VERSION_GROOVY = Pattern.compile(
        "sourceCompatibility\\s*=\\s*JavaVersion\\.VERSION_(\\d+)"
    );
    private static final Pattern JAVA_VERSION_KOTLIN = Pattern.compile(
        "sourceCompatibility\\s*=\\s*JavaVersion\\.VERSION_(\\d+)"
    );
    private static final Pattern JAVA_TOOLCHAIN = Pattern.compile(
        "languageVersion\\.set\\(JavaLanguageVersion\\.of\\((\\d+)\\)\\)"
    );

    // Compiler args pattern
    private static final Pattern COMPILER_ARGS = Pattern.compile(
        "options\\.compilerArgs\\.add(?:All)?\\(['\"]([^'\"]+)['\"]\\)"
    );

    public MigrationData parseBuildGradle(Path buildGradlePath) throws IOException {
        if (!Files.exists(buildGradlePath)) {
            throw new IllegalArgumentException("build.gradle not found at: " + buildGradlePath);
        }

        String content = Files.readString(buildGradlePath);
        boolean isKotlin = buildGradlePath.getFileName().toString().endsWith(".kts");

        MigrationData data = new MigrationData();

        // Extract basic info
        extractProjectInfo(content, data);

        // Extract dependencies
        extractDependencies(content, data, isKotlin);

        // Extract build configuration
        extractBuildConfig(content, data);

        // Check for multi-project build
        extractMultiProject(buildGradlePath.getParent(), data);

        // Add warnings for unsupported features
        detectUnsupportedFeatures(content, data);

        return data;
    }

    private void extractProjectInfo(String content, MigrationData data) {
        // Extract group
        Matcher groupMatcher = GROUP_PATTERN.matcher(content);
        if (groupMatcher.find()) {
            String group = groupMatcher.group(1);
            // Use last part of group as name if not found elsewhere
            String[] parts = group.split("\\.");
            data.setName(parts[parts.length - 1]);
        }

        // Extract version
        Matcher versionMatcher = VERSION_PATTERN.matcher(content);
        if (versionMatcher.find()) {
            String version = versionMatcher.group(1);
            // Remove -SNAPSHOT suffix
            version = version.replace("-SNAPSHOT", "");
            data.setVersion(version);
        } else {
            data.setVersion("0.1.0");
            data.addWarning("No version found, using default: 0.1.0");
        }

        // Try to find project name from rootProject.name or project.name
        Pattern namePattern = Pattern.compile("(?:rootProject\\.name|project\\.name)\\s*=\\s*['\"]([^'\"]+)['\"]");
        Matcher nameMatcher = namePattern.matcher(content);
        if (nameMatcher.find()) {
            data.setName(nameMatcher.group(1));
        }

        // Detect Spring Boot
        if (content.contains("org.springframework.boot") && content.contains("spring-boot")) {
            data.addNote("Detected Spring Boot project");
        }

        // Detect Quarkus
        if (content.contains("io.quarkus")) {
            data.addNote("Detected Quarkus project");
        }
    }

    private void extractDependencies(String content, MigrationData data, boolean isKotlin) {
        Pattern pattern = isKotlin ? KOTLIN_DEP_PATTERN : GROOVY_DEP_PATTERN;
        Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            String configuration = matcher.group(1);
            String groupId = matcher.group(2);
            String artifactId = matcher.group(3);
            String version = matcher.group(4);

            String key = groupId + ":" + artifactId;
            Dependency dep = new Dependency(groupId, artifactId, version);

            // Map Gradle configuration to Jolt scope
            if (configuration.startsWith("test")) {
                data.getTestDependencies().put(key, dep);
            } else {
                // implementation, api, compileOnly, runtimeOnly all go to main dependencies
                data.getDependencies().put(key, dep);
            }
        }

        // Detect annotation processors
        detectAnnotationProcessors(data);
    }

    private void extractBuildConfig(String content, MigrationData data) {
        // Extract Java version
        Matcher javaVersionMatcher = JAVA_VERSION_GROOVY.matcher(content);
        if (javaVersionMatcher.find()) {
            try {
                int javaVersion = Integer.parseInt(javaVersionMatcher.group(1));
                data.setJavaVersion(javaVersion);
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        // Try Java toolchain (modern Gradle)
        Matcher toolchainMatcher = JAVA_TOOLCHAIN.matcher(content);
        if (toolchainMatcher.find()) {
            try {
                int javaVersion = Integer.parseInt(toolchainMatcher.group(1));
                data.setJavaVersion(javaVersion);
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        // Extract compiler args
        Matcher compilerArgsMatcher = COMPILER_ARGS.matcher(content);
        while (compilerArgsMatcher.find()) {
            String arg = compilerArgsMatcher.group(1);
            if (!data.getCompilerArgs().contains(arg)) {
                data.getCompilerArgs().add(arg);
            }
        }
    }

    private void detectAnnotationProcessors(MigrationData data) {
        // Check for Lombok
        if (data.getDependencies().containsKey("org.projectlombok:lombok")) {
            data.getAnnotationProcessors().add("lombok.launch.AnnotationProcessorHider$AnnotationProcessor");
            data.addNote("Auto-detected Lombok annotation processor");
        }

        // Check for MapStruct
        if (data.getDependencies().containsKey("org.mapstruct:mapstruct")) {
            data.getAnnotationProcessors().add("org.mapstruct.ap.MappingProcessor");
            data.addNote("Auto-detected MapStruct annotation processor");
        }
    }

    private void extractMultiProject(Path projectDir, MigrationData data) throws IOException {
        Path settingsGradle = projectDir.resolve("settings.gradle");
        Path settingsGradleKts = projectDir.resolve("settings.gradle.kts");

        Path settingsFile = Files.exists(settingsGradle) ? settingsGradle :
                          Files.exists(settingsGradleKts) ? settingsGradleKts : null;

        if (settingsFile != null) {
            String content = Files.readString(settingsFile);

            // Look for include statements
            Pattern includePattern = Pattern.compile("include\\s*\\(?['\"]([^'\"]+)['\"]\\)?");
            Matcher includeMatcher = includePattern.matcher(content);

            List<String> modules = new ArrayList<>();
            while (includeMatcher.find()) {
                String module = includeMatcher.group(1);
                // Remove leading :
                if (module.startsWith(":")) {
                    module = module.substring(1);
                }
                modules.add(module);
            }

            if (!modules.isEmpty()) {
                data.setWorkspace(true);
                data.setWorkspaceMembers(modules);
                data.addNote("Detected multi-project build - converted to workspace");
            }
        }
    }

    private void detectUnsupportedFeatures(String content, MigrationData data) {
        // Check for custom tasks
        if (content.contains("task ") || content.contains("tasks.register")) {
            data.addWarning("Custom Gradle tasks detected - consider using shell scripts instead");
        }

        // Check for buildSrc
        if (content.contains("buildSrc")) {
            data.addWarning("buildSrc usage detected - may need manual migration");
        }

        // Check for plugins with custom configuration
        if (content.matches("(?s).*plugins\\s*\\{.*\\}.*")) {
            data.addNote("Gradle plugins detected - only standard Java plugin features migrated");
        }

        // Check for complex DSL
        if (content.contains("configure<") || content.contains("project.ext")) {
            data.addWarning("Complex Gradle DSL detected - review generated Jolt.toml carefully");
        }
    }
}
