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
import java.util.stream.Collectors;

@Command(
    name = "native-build",
    description = "Build a GraalVM native image"
)
public class NativeBuildCommand implements Runnable {

    @Option(names = {"--agent"}, description = "Run with tracing agent to generate reflection configuration")
    private boolean agent;

    @Option(names = {"--force"}, description = "Force rebuild even if native image exists")
    private boolean force;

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

            // Resolve dependencies
            DependencyResolver resolver = new DependencyResolver();
            Set<Dependency> dependencies = manifest.getDependencies().values().stream()
                .collect(Collectors.toSet());

            Set<Dependency> allDeps = resolver.resolveAll(dependencies);

            // Ensure project is built
            Path classesDir = projectRoot.resolve(manifest.getBuild().getOutputDir()).resolve("classes");
            if (!Files.exists(classesDir) || !Files.list(classesDir).findAny().isPresent()) {
                System.out.println(TerminalColors.status("Building", "project first"));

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
                System.out.println();
            }

            // Create native image builder
            NativeImageBuilder builder = new NativeImageBuilder(projectRoot, manifest);

            if (agent) {
                // Run with tracing agent
                boolean success = builder.buildWithTracingAgent(allDeps, resolver);
                System.exit(success ? 0 : 1);
            } else {
                // Build native image
                boolean success = builder.buildNativeImage(allDeps, resolver);
                System.exit(success ? 0 : 1);
            }

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            e.printStackTrace();
            System.exit(1);
        }
    }
}
