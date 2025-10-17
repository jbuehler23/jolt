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
    name = "build",
    description = "Compile the current package"
)
public class BuildCommand implements Runnable {

    @Option(names = {"--release"}, description = "Build artifacts in release mode, with optimizations")
    private boolean release;

    @Option(names = {"-p", "--package"}, description = "Package to build (for workspaces)")
    private String packageName;

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            // Parse manifest
            JoltManifest manifest = ManifestParser.parse(manifestPath);

            // Check if this is a workspace
            if (manifest.getWorkspace() != null && packageName == null) {
                buildWorkspace(currentPath, manifest);
                return;
            }

            // Build single package
            buildPackage(currentPath, manifest);

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            System.exit(1);
        }
    }

    private void buildPackage(Path projectRoot, JoltManifest manifest) throws Exception {
        Path lockFilePath = projectRoot.resolve("Jolt.lock");
        Path manifestPath = projectRoot.resolve("Jolt.toml");

        // Resolve dependencies
        Set<Dependency> allDependencies = new LinkedHashSet<>();
        allDependencies.addAll(manifest.getDependencies().values());
        allDependencies.addAll(manifest.getBuildDependencies().values());

        DependencyResolver resolver = new DependencyResolver();

        // Check if we need to update lock file
        if (!LockFileManager.isUpToDate(lockFilePath, manifestPath)) {
            System.out.println("    Updating dependencies");
            Set<Dependency> resolved = resolver.resolveAll(allDependencies);
            LockFileManager.write(lockFilePath, resolved);
            allDependencies = resolved;
        } else {
            // Read from lock file
            LockFileManager.LockFile lockFile = LockFileManager.read(lockFilePath);
            allDependencies = lockFile.getDependencies().values().stream()
                .map(LockFileManager.LockedDependency::toDependency)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        }

        // Download dependencies
        if (!allDependencies.isEmpty()) {
            System.out.println("  Downloading " + allDependencies.size() + " dependencies");
            for (Dependency dep : allDependencies) {
                Path jarPath = resolver.downloadJar(dep);
                System.out.println("   Downloaded " + dep);
            }
        }

        // Build
        BuildEngine engine = new BuildEngine(projectRoot, manifest);
        boolean success = engine.build(allDependencies, release);

        if (!success) {
            System.exit(1);
        }
    }

    private void buildWorkspace(Path workspaceRoot, JoltManifest workspaceManifest) throws Exception {
        System.out.println("   Building workspace with " + workspaceManifest.getWorkspace().getMembers().size() + " members");

        for (String member : workspaceManifest.getWorkspace().getMembers()) {
            Path memberPath = workspaceRoot.resolve(member);
            Path memberManifestPath = memberPath.resolve("Jolt.toml");

            System.out.println("\n   Building member: " + member);
            JoltManifest memberManifest = ManifestParser.parse(memberManifestPath);
            buildPackage(memberPath, memberManifest);
        }

        System.out.println("\n    Finished workspace build");
    }
}
