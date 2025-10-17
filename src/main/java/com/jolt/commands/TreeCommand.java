package com.jolt.commands;

import com.jolt.core.*;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Command(
    name = "tree",
    description = "Display the dependency tree"
)
public class TreeCommand implements Runnable {

    @Option(names = {"-d", "--depth"}, description = "Maximum depth to display (default: unlimited)")
    private Integer maxDepth;

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            System.out.println(TerminalColors.bold(manifest.getPackageInfo().getName()) +
                " v" + manifest.getPackageInfo().getVersion());

            // Get all dependencies
            Map<String, Dependency> allDeps = new LinkedHashMap<>();
            allDeps.putAll(manifest.getDependencies());

            if (allDeps.isEmpty()) {
                System.out.println(TerminalColors.dim("(no dependencies)"));
                return;
            }

            // Resolve dependencies to build tree
            DependencyResolver resolver = new DependencyResolver();
            Set<Dependency> resolved = resolver.resolveAll(allDeps.values());

            // Build and display tree
            printTree(allDeps, resolved, maxDepth);

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            System.exit(1);
        }
    }

    private void printTree(Map<String, Dependency> directDeps, Set<Dependency> allDeps, Integer maxDepth) {
        Set<String> visited = new HashSet<>();
        int count = 0;

        for (Map.Entry<String, Dependency> entry : directDeps.entrySet()) {
            count++;
            boolean isLast = (count == directDeps.size());
            Dependency dep = entry.getValue();

            printDependency(dep, "", isLast, visited, maxDepth, 0);
        }

        System.out.println();
        System.out.println(TerminalColors.dim("Total dependencies: " + allDeps.size()));
    }

    private void printDependency(Dependency dep, String prefix, boolean isLast,
                                  Set<String> visited, Integer maxDepth, int currentDepth) {
        String connector = isLast ? "└── " : "├── ";
        String depKey = dep.getGroupId() + ":" + dep.getArtifactId();

        String line = prefix + connector + TerminalColors.cyan(dep.getGroupId() + ":" + dep.getArtifactId()) +
            " v" + TerminalColors.green(dep.getVersion());

        if (visited.contains(depKey)) {
            line += TerminalColors.dim(" (*)");
            System.out.println(line);
            return;
        }

        System.out.println(line);
        visited.add(depKey);

        // Check if we should continue deeper
        if (maxDepth != null && currentDepth >= maxDepth) {
            return;
        }

        // For now, we don't recursively show transitive dependencies
        // because our simple POM parser doesn't track the tree structure
        // In a full implementation, we would parse POMs more thoroughly
    }
}
