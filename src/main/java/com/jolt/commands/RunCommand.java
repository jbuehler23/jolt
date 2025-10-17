package com.jolt.commands;

import com.jolt.core.*;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Command(
    name = "run",
    description = "Run the main class of a binary package"
)
public class RunCommand implements Runnable {

    @Parameters(arity = "0..*", description = "Arguments to pass to the program")
    private List<String> programArgs = new ArrayList<>();

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            // Parse manifest
            JoltManifest manifest = ManifestParser.parse(manifestPath);

            if (manifest.getPackageInfo().getMainClass() == null) {
                System.err.println("Error: No main-class specified in Jolt.toml");
                System.exit(1);
            }

            // First, build the project
            System.out.println("   Compiling " + manifest.getPackageInfo().getName() + " v" + manifest.getPackageInfo().getVersion());

            // Resolve and build
            Path lockFilePath = currentPath.resolve("Jolt.lock");
            Set<Dependency> allDependencies = new LinkedHashSet<>();
            allDependencies.addAll(manifest.getDependencies().values());

            DependencyResolver resolver = new DependencyResolver();

            if (!LockFileManager.isUpToDate(lockFilePath, manifestPath)) {
                Set<Dependency> resolved = resolver.resolveAll(allDependencies);
                LockFileManager.write(lockFilePath, resolved);
                allDependencies = resolved;
            } else {
                LockFileManager.LockFile lockFile = LockFileManager.read(lockFilePath);
                allDependencies = lockFile.getDependencies().values().stream()
                    .map(LockFileManager.LockedDependency::toDependency)
                    .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
            }

            // Download dependencies silently
            for (Dependency dep : allDependencies) {
                resolver.downloadJar(dep);
            }

            BuildEngine engine = new BuildEngine(currentPath, manifest);
            boolean success = engine.build(allDependencies, false);

            if (!success) {
                System.err.println("Error: Build failed");
                System.exit(1);
            }

            // Run the program
            System.out.println("    Finished " + manifest.getPackageInfo().getName());
            System.out.println("     Running `" + manifest.getPackageInfo().getMainClass() + "`");
            System.out.println();

            // Build classpath
            Path classesDir = currentPath.resolve(manifest.getBuild().getOutputDir()).resolve("classes");
            List<String> classpathEntries = new ArrayList<>();
            classpathEntries.add(classesDir.toString());

            for (Dependency dep : allDependencies) {
                Path jarPath = resolver.downloadJar(dep);
                classpathEntries.add(jarPath.toString());
            }

            String classpath = String.join(File.pathSeparator, classpathEntries);

            // Execute
            List<String> command = new ArrayList<>();
            command.add("java");
            command.add("-cp");
            command.add(classpath);
            command.add(manifest.getPackageInfo().getMainClass());
            command.addAll(programArgs);

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.inheritIO();
            Process process = pb.start();
            int exitCode = process.waitFor();

            System.exit(exitCode);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
