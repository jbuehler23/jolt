package com.jolt.commands;

import com.jolt.core.*;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

@Command(
    name = "package",
    description = "Package the project into a JAR file"
)
public class PackageCommand implements Runnable {

    @Option(names = {"-u", "--uber"}, description = "Create an uber-JAR with all dependencies included")
    private boolean uber = false;

    @Option(names = {"-s", "--slim"}, description = "Create a slim JAR with external dependencies")
    private boolean slim = false;

    @Override
    public void run() {
        try {
            Path manifestPath = Paths.get("Jolt.toml");
            if (!Files.exists(manifestPath)) {
                System.err.println(TerminalColors.error("Error", "Jolt.toml not found in current directory"));
                System.exit(1);
            }

            // Parse manifest
            JoltManifest manifest = ManifestParser.parse(manifestPath);
            Path projectRoot = Paths.get(".").toAbsolutePath().normalize();

            // Check if project is built
            Path classesDir = projectRoot.resolve(manifest.getBuild().getOutputDir()).resolve("classes");
            if (!Files.exists(classesDir) || !Files.list(classesDir).findAny().isPresent()) {
                System.out.println(TerminalColors.status("Building", "Project needs to be built first"));

                // Build the project
                DependencyResolver resolver = new DependencyResolver();
                Set<Dependency> dependencies = manifest.getDependencies().values().stream()
                    .collect(java.util.stream.Collectors.toSet());
                dependencies.addAll(manifest.getDevDependencies().values());

                Set<Dependency> allDeps = resolver.resolveAll(dependencies);

                // Download dependencies
                for (Dependency dep : allDeps) {
                    resolver.downloadJar(dep);
                }

                // Build
                BuildEngine engine = new BuildEngine(projectRoot, manifest);
                boolean success = engine.build(allDeps, false);
                if (!success) {
                    System.err.println(TerminalColors.error("Error", "Build failed"));
                    System.exit(1);
                }
            }

            // Resolve dependencies for packaging
            DependencyResolver resolver = new DependencyResolver();
            Set<Dependency> dependencies = manifest.getDependencies().values().stream()
                .collect(java.util.stream.Collectors.toSet());

            Set<Dependency> allDeps = resolver.resolveAll(dependencies);

            // Create JAR
            JarPackager packager = new JarPackager(projectRoot, manifest);

            // Default to uber-JAR if neither option specified
            if (!uber && !slim) {
                uber = true;
            }

            Path jarPath;
            if (uber) {
                jarPath = packager.createUberJar(allDeps, resolver);
            } else {
                jarPath = packager.createSlimJar(allDeps, resolver);
            }

            long sizeInKB = Files.size(jarPath) / 1024;
            System.out.println();
            System.out.println(TerminalColors.brightGreen("    Package created successfully!"));
            System.out.println(TerminalColors.dim("    Size: " + sizeInKB + " KB"));
            System.out.println(TerminalColors.dim("    Location: " + jarPath));

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            e.printStackTrace();
            System.exit(1);
        }
    }
}
