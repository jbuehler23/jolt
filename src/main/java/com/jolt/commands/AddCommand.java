package com.jolt.commands;

import com.jolt.core.DependencyResolver;
import com.jolt.core.ManifestParser;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Command(
    name = "add",
    description = "Add a dependency to Jolt.toml"
)
public class AddCommand implements Runnable {

    @Parameters(index = "0", description = "Dependency to add (format: group:artifact or group:artifact:version)")
    private String dependencySpec;

    @Option(names = {"--dev"}, description = "Add as a dev dependency")
    private boolean dev;

    @Option(names = {"--build"}, description = "Add as a build dependency")
    private boolean build;

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            // Parse dependency specification
            String[] parts = dependencySpec.split(":");
            if (parts.length < 2) {
                System.err.println("Error: Invalid dependency format. Use group:artifact or group:artifact:version");
                System.exit(1);
            }

            String groupId = parts[0];
            String artifactId = parts[1];
            String version = null;

            if (parts.length >= 3) {
                version = parts[2];
            } else {
                // Search for latest version
                System.out.println("    Searching for " + groupId + ":" + artifactId);
                DependencyResolver resolver = new DependencyResolver();
                List<Dependency> results = resolver.search("g:" + groupId + " AND a:" + artifactId);

                if (results.isEmpty()) {
                    System.err.println("Error: Could not find artifact " + groupId + ":" + artifactId);
                    System.exit(1);
                }

                version = results.get(0).getVersion();
                System.out.println("    Found version: " + version);
            }

            Dependency dependency = new Dependency(groupId, artifactId, version);

            // Add to manifest
            String key = groupId + ":" + artifactId;
            if (build) {
                manifest.getBuildDependencies().put(key, dependency);
                System.out.println("      Adding " + dependency + " to build-dependencies");
            } else if (dev) {
                manifest.getDevDependencies().put(key, dependency);
                System.out.println("      Adding " + dependency + " to dev-dependencies");
            } else {
                manifest.getDependencies().put(key, dependency);
                System.out.println("      Adding " + dependency + " to dependencies");
            }

            // Write updated manifest
            ManifestParser.write(manifestPath, manifest);

            System.out.println("    Updated Jolt.toml");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
