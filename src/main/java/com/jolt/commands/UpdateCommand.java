package com.jolt.commands;

import com.jolt.core.DependencyResolver;
import com.jolt.core.LockFileManager;
import com.jolt.core.ManifestParser;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import picocli.CommandLine.Command;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.Set;

@Command(
    name = "update",
    description = "Update dependencies as recorded in the lock file"
)
public class UpdateCommand implements Runnable {

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");
            Path lockFilePath = currentPath.resolve("Jolt.lock");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            System.out.println("    Updating dependencies");

            // Collect all dependencies
            Set<Dependency> allDependencies = new LinkedHashSet<>();
            allDependencies.addAll(manifest.getDependencies().values());
            allDependencies.addAll(manifest.getDevDependencies().values());
            allDependencies.addAll(manifest.getBuildDependencies().values());

            // Resolve
            DependencyResolver resolver = new DependencyResolver();
            Set<Dependency> resolved = resolver.resolveAll(allDependencies);

            System.out.println("    Resolved " + resolved.size() + " dependencies");

            // Write lock file
            LockFileManager.write(lockFilePath, resolved);

            System.out.println("    Updated Jolt.lock");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
