package com.jolt.core;

import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Builds GraalVM native images from Java applications
 */
public class NativeImageBuilder {

    private final Path projectRoot;
    private final JoltManifest manifest;

    public NativeImageBuilder(Path projectRoot, JoltManifest manifest) {
        this.projectRoot = projectRoot;
        this.manifest = manifest;
    }

    /**
     * Build a native image using GraalVM's native-image tool
     */
    public boolean buildNativeImage(Set<Dependency> dependencies, DependencyResolver resolver) throws IOException {
        System.out.println(TerminalColors.status("Building", "native image with GraalVM"));

        // Check if native-image is available
        if (!isNativeImageAvailable()) {
            System.err.println(TerminalColors.error("Error", "native-image command not found"));
            System.err.println();
            System.err.println("Please install GraalVM and native-image:");
            System.err.println("  1. Download GraalVM: https://www.graalvm.org/downloads/");
            System.err.println("  2. Set JAVA_HOME to GraalVM");
            System.err.println("  3. Install native-image: gu install native-image");
            return false;
        }

        // Get paths
        Path outputDir = projectRoot.resolve(manifest.getBuild().getOutputDir());
        Path classesDir = outputDir.resolve("classes");

        if (!Files.exists(classesDir)) {
            System.err.println(TerminalColors.error("Error", "Project not built. Run 'jolt build' first"));
            return false;
        }

        // Build classpath
        String classpath = buildClasspath(classesDir, dependencies, resolver);

        // Prepare native-image command
        List<String> command = new ArrayList<>();
        command.add("native-image");

        // Add classpath
        command.add("-cp");
        command.add(classpath);

        // Add main class
        String mainClass = manifest.getPackageInfo().getMainClass();
        if (mainClass == null) {
            System.err.println(TerminalColors.error("Error", "main-class not specified in Jolt.toml"));
            return false;
        }

        // Common native-image options
        command.add("--no-fallback");
        command.add("--initialize-at-build-time=");
        command.add("--enable-url-protocols=http,https");
        command.add("--allow-incomplete-classpath");

        // Add reflection configuration if exists
        Path reflectConfig = projectRoot.resolve("src/main/resources/META-INF/native-image/reflect-config.json");
        if (Files.exists(reflectConfig)) {
            command.add("-H:ReflectionConfigurationFiles=" + reflectConfig.toAbsolutePath());
            System.out.println(TerminalColors.dim("    Using reflection configuration: " + reflectConfig));
        }

        // Add resource configuration if exists
        Path resourceConfig = projectRoot.resolve("src/main/resources/META-INF/native-image/resource-config.json");
        if (Files.exists(resourceConfig)) {
            command.add("-H:ResourceConfigurationFiles=" + resourceConfig.toAbsolutePath());
        }

        // Output name
        String outputName = manifest.getPackageInfo().getName() + "-native";
        Path outputPath = outputDir.resolve(outputName);
        command.add("-o");
        command.add(outputPath.toAbsolutePath().toString());

        // Main class (last argument)
        command.add(mainClass);

        // Build native image
        System.out.println(TerminalColors.dim("    Running: " + String.join(" ", command)));
        System.out.println();
        System.out.println(TerminalColors.yellow("    Note") + ": Native image compilation can take several minutes...");
        System.out.println();

        long startTime = System.currentTimeMillis();

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(projectRoot.toFile());
        pb.redirectErrorStream(true);

        try {
            Process process = pb.start();

            // Stream output in real-time
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("    " + line);
                }
            }

            int exitCode = process.waitFor();
            long duration = System.currentTimeMillis() - startTime;

            if (exitCode == 0) {
                System.out.println();
                System.out.println(TerminalColors.status("Finished",
                    "native image in " + String.format("%.2f", duration / 1000.0) + "s"));
                System.out.println();
                System.out.println(TerminalColors.brightGreen("    Native executable created!"));
                System.out.println(TerminalColors.dim("    Location: " + outputPath));

                // Show file size
                if (Files.exists(outputPath)) {
                    long sizeInMB = Files.size(outputPath) / (1024 * 1024);
                    System.out.println(TerminalColors.dim("    Size: " + sizeInMB + " MB"));
                }

                System.out.println();
                System.out.println("Run with: " + TerminalColors.cyan("./" + outputPath.getFileName()));
                return true;
            } else {
                System.err.println();
                System.err.println(TerminalColors.error("Error", "Native image build failed with exit code " + exitCode));
                return false;
            }

        } catch (InterruptedException e) {
            System.err.println(TerminalColors.error("Error", "Build interrupted: " + e.getMessage()));
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Build native image with tracing agent to generate reflection configuration
     */
    public boolean buildWithTracingAgent(Set<Dependency> dependencies, DependencyResolver resolver) throws IOException {
        System.out.println(TerminalColors.status("Running", "with native-image tracing agent"));
        System.out.println();
        System.out.println("This will run your application with the GraalVM agent to capture");
        System.out.println("reflection usage. Exercise all code paths, then stop the application.");
        System.out.println("Configuration files will be saved to: src/main/resources/META-INF/native-image/");
        System.out.println();

        // Create output directory for agent
        Path configOutputDir = projectRoot.resolve("src/main/resources/META-INF/native-image");
        Files.createDirectories(configOutputDir);

        // Get paths
        Path outputDir = projectRoot.resolve(manifest.getBuild().getOutputDir());
        Path classesDir = outputDir.resolve("classes");

        // Build classpath
        String classpath = buildClasspath(classesDir, dependencies, resolver);

        // Run with agent
        List<String> command = new ArrayList<>();
        command.add("java");
        command.add("-agentlib:native-image-agent=config-output-dir=" + configOutputDir.toAbsolutePath());
        command.add("-cp");
        command.add(classpath);
        command.add(manifest.getPackageInfo().getMainClass());

        System.out.println(TerminalColors.cyan("    Press Ctrl+C when done exercising the application"));
        System.out.println();

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(projectRoot.toFile());
        pb.inheritIO(); // Allow user interaction

        try {
            Process process = pb.start();
            int exitCode = process.waitFor();

            System.out.println();
            if (exitCode == 0 || exitCode == 130) { // 130 = Ctrl+C
                System.out.println(TerminalColors.status("Finished", "configuration files generated"));
                System.out.println();
                System.out.println("Now run: " + TerminalColors.cyan("jolt native-build"));
                return true;
            } else {
                System.err.println(TerminalColors.error("Error", "Agent run failed"));
                return false;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private boolean isNativeImageAvailable() {
        try {
            ProcessBuilder pb = new ProcessBuilder("native-image", "--version");
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }

    private String buildClasspath(Path classesDir, Set<Dependency> dependencies, DependencyResolver resolver) {
        List<String> classpathEntries = new ArrayList<>();

        // Add classes directory
        classpathEntries.add(classesDir.toAbsolutePath().toString());

        // Add dependency JARs
        for (Dependency dep : dependencies) {
            Path jarPath = resolver.getCachedJarPath(dep);
            if (Files.exists(jarPath)) {
                classpathEntries.add(jarPath.toAbsolutePath().toString());
            }
        }

        return String.join(System.getProperty("path.separator"), classpathEntries);
    }
}
