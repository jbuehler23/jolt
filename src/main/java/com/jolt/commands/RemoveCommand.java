package com.jolt.commands;

import com.jolt.core.ManifestParser;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@Command(
    name = "remove",
    description = "Remove a dependency from Jolt.toml",
    aliases = {"rm"}
)
public class RemoveCommand implements Runnable {

    @Parameters(index = "0", description = "Dependency to remove (format: group:artifact)")
    private String dependencySpec;

    @Option(names = {"--dev"}, description = "Remove from dev dependencies")
    private boolean dev;

    @Option(names = {"--build"}, description = "Remove from build dependencies")
    private boolean build;

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            // Parse dependency specification
            String[] parts = dependencySpec.split(":");
            if (parts.length != 2) {
                System.err.println(TerminalColors.error("Error",
                    "Invalid dependency format. Use group:artifact"));
                System.exit(1);
            }

            String key = dependencySpec;
            boolean removed = false;

            // Remove from appropriate dependency map
            if (build) {
                if (manifest.getBuildDependencies().containsKey(key)) {
                    Dependency dep = manifest.getBuildDependencies().remove(key);
                    System.out.println(TerminalColors.status("Removing",
                        dep.toString() + " from build-dependencies"));
                    removed = true;
                }
            } else if (dev) {
                if (manifest.getDevDependencies().containsKey(key)) {
                    Dependency dep = manifest.getDevDependencies().remove(key);
                    System.out.println(TerminalColors.status("Removing",
                        dep.toString() + " from dev-dependencies"));
                    removed = true;
                }
            } else {
                if (manifest.getDependencies().containsKey(key)) {
                    Dependency dep = manifest.getDependencies().remove(key);
                    System.out.println(TerminalColors.status("Removing",
                        dep.toString() + " from dependencies"));
                    removed = true;
                }
            }

            if (!removed) {
                // Try to find it in other dependency types
                Map<String, Dependency> allDeps = manifest.getDependencies();
                allDeps.putAll(manifest.getDevDependencies());
                allDeps.putAll(manifest.getBuildDependencies());

                if (allDeps.containsKey(key)) {
                    System.err.println(TerminalColors.error("Error",
                        "Dependency found in a different section. Try using --dev or --build"));
                } else {
                    System.err.println(TerminalColors.error("Error",
                        "Dependency not found: " + dependencySpec));
                }
                System.exit(1);
            }

            // Write updated manifest
            ManifestParser.write(manifestPath, manifest);

            System.out.println(TerminalColors.status("Updated", "Jolt.toml"));

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            System.exit(1);
        }
    }
}
