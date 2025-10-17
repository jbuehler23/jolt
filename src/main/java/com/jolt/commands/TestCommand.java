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
    name = "test",
    description = "Run the tests"
)
public class TestCommand implements Runnable {

    @Option(names = {"-v", "--verbose"}, description = "Show verbose test output")
    private boolean verbose;

    @Option(names = {"--test"}, description = "Run only tests matching this name")
    private String testName;

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            // Resolve dependencies (including dev dependencies)
            Set<Dependency> allDependencies = new LinkedHashSet<>();
            allDependencies.addAll(manifest.getDependencies().values());
            allDependencies.addAll(manifest.getDevDependencies().values());

            // Add JUnit 5 as a default test dependency if not present
            boolean hasJUnit = allDependencies.stream()
                .anyMatch(d -> d.getArtifactId().contains("junit"));

            if (!hasJUnit) {
                allDependencies.add(new Dependency("org.junit.jupiter", "junit-jupiter-api", "5.10.1"));
                allDependencies.add(new Dependency("org.junit.jupiter", "junit-jupiter-engine", "5.10.1"));
                allDependencies.add(new Dependency("org.junit.platform", "junit-platform-launcher", "1.10.1"));
            }

            // Resolve all dependencies
            DependencyResolver resolver = new DependencyResolver();

            Path lockFilePath = currentPath.resolve("Jolt.lock");
            Set<Dependency> resolved;

            if (!LockFileManager.isUpToDate(lockFilePath, manifestPath)) {
                resolved = resolver.resolveAll(allDependencies);
                LockFileManager.write(lockFilePath, resolved);
            } else {
                LockFileManager.LockFile lockFile = LockFileManager.read(lockFilePath);
                resolved = lockFile.getDependencies().values().stream()
                    .map(LockFileManager.LockedDependency::toDependency)
                    .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

                // Add any missing test dependencies
                resolved.addAll(allDependencies);
            }

            // Download dependencies silently
            for (Dependency dep : resolved) {
                resolver.downloadJar(dep);
            }

            // First build main sources
            System.out.println(TerminalColors.status("Compiling",
                manifest.getPackageInfo().getName() + " v" + manifest.getPackageInfo().getVersion()));

            BuildEngine engine = new BuildEngine(currentPath, manifest);
            boolean buildSuccess = engine.build(allDependencies, false);

            if (!buildSuccess) {
                System.err.println(TerminalColors.error("Error", "Build failed"));
                System.exit(1);
            }

            // Run tests
            TestRunner testRunner = new TestRunner(currentPath, manifest, resolved);
            boolean testSuccess = testRunner.runTests(verbose);

            if (!testSuccess) {
                System.exit(1);
            }

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            if (verbose) {
                e.printStackTrace();
            }
            System.exit(1);
        }
    }
}
