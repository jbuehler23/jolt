package com.jolt.core;

import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Compiles and runs JUnit 5 tests
 */
public class TestRunner {

    private final Path projectRoot;
    private final JoltManifest manifest;
    private final Set<Dependency> dependencies;

    public TestRunner(Path projectRoot, JoltManifest manifest, Set<Dependency> dependencies) {
        this.projectRoot = projectRoot;
        this.manifest = manifest;
        this.dependencies = dependencies;
    }

    /**
     * Compile and run all tests
     */
    public boolean runTests(boolean verbose) throws IOException {
        JoltManifest.BuildConfig buildConfig = manifest.getBuild();
        Path testDir = projectRoot.resolve(buildConfig.getTestDir());

        if (!Files.exists(testDir)) {
            System.out.println("   " + TerminalColors.dim("No tests to run"));
            return true;
        }

        // Find test files
        List<Path> testFiles = findJavaFiles(testDir);
        if (testFiles.isEmpty()) {
            System.out.println("   " + TerminalColors.dim("No tests to run"));
            return true;
        }

        System.out.println(TerminalColors.status("Compiling", "tests"));

        // Compile test sources
        Path outputDir = projectRoot.resolve(buildConfig.getOutputDir());
        Path testClassesDir = outputDir.resolve("test-classes");
        Files.createDirectories(testClassesDir);

        boolean compileSuccess = compileTests(testFiles, testClassesDir, buildConfig);
        if (!compileSuccess) {
            return false;
        }

        // Run tests
        System.out.println(TerminalColors.status("Running", testFiles.size() + " test file(s)"));
        return executeTests(testClassesDir, verbose);
    }

    private List<Path> findJavaFiles(Path directory) throws IOException {
        List<Path> javaFiles = new ArrayList<>();

        if (!Files.exists(directory)) {
            return javaFiles;
        }

        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) {
                    javaFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });

        return javaFiles;
    }

    private boolean compileTests(List<Path> testFiles, Path outputDir, JoltManifest.BuildConfig buildConfig) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.err.println(TerminalColors.error("Error", "Java compiler not available. Make sure you're using a JDK."));
            return false;
        }

        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);

        List<File> files = testFiles.stream()
            .map(Path::toFile)
            .collect(Collectors.toList());

        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(files);

        // Build classpath: main classes + test classes + dependencies
        Path classesDir = projectRoot.resolve(buildConfig.getOutputDir()).resolve("classes");
        List<String> classpathEntries = new ArrayList<>();
        classpathEntries.add(classesDir.toString());
        classpathEntries.add(outputDir.toString());

        DependencyResolver resolver = new DependencyResolver();
        for (Dependency dep : dependencies) {
            Path jarPath = resolver.downloadJar(dep);
            classpathEntries.add(jarPath.toString());
        }

        String classpath = String.join(File.pathSeparator, classpathEntries);

        List<String> options = new ArrayList<>();
        options.add("-d");
        options.add(outputDir.toString());
        options.add("-cp");
        options.add(classpath);
        options.add("-source");
        options.add(String.valueOf(buildConfig.getJavaVersion()));
        options.add("-target");
        options.add(String.valueOf(buildConfig.getJavaVersion()));

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        JavaCompiler.CompilationTask task = compiler.getTask(
            null,
            fileManager,
            diagnostics,
            options,
            null,
            compilationUnits
        );

        boolean success = task.call();

        if (!success) {
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                    System.err.println(TerminalColors.error("Error", diagnostic.getMessage(null)));
                    if (diagnostic.getSource() != null) {
                        System.err.println("  " + TerminalColors.dim("at " + diagnostic.getSource().getName() + ":" + diagnostic.getLineNumber()));
                    }
                }
            }
        }

        try {
            fileManager.close();
        } catch (IOException e) {
            System.err.println(TerminalColors.warning("Warning", "Could not close file manager: " + e.getMessage()));
        }

        return success;
    }

    private boolean executeTests(Path testClassesDir, boolean verbose) throws IOException {
        try {
            // Build classpath for test execution
            Path classesDir = projectRoot.resolve(manifest.getBuild().getOutputDir()).resolve("classes");
            List<URL> urls = new ArrayList<>();
            urls.add(testClassesDir.toUri().toURL());
            urls.add(classesDir.toUri().toURL());

            DependencyResolver resolver = new DependencyResolver();
            for (Dependency dep : dependencies) {
                Path jarPath = resolver.downloadJar(dep);
                urls.add(jarPath.toUri().toURL());
            }

            // Create custom classloader
            URLClassLoader classLoader = new URLClassLoader(
                urls.toArray(new URL[0]),
                Thread.currentThread().getContextClassLoader()
            );

            // Set context classloader
            Thread.currentThread().setContextClassLoader(classLoader);

            // Create JUnit launcher
            LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectDirectory(testClassesDir.toFile()))
                .build();

            Launcher launcher = LauncherFactory.create();

            // Create listener
            SummaryGeneratingListener listener = new SummaryGeneratingListener();

            if (verbose) {
                launcher.registerTestExecutionListeners(listener, new VerboseTestListener());
            } else {
                launcher.registerTestExecutionListeners(listener);
            }

            // Execute tests
            launcher.execute(request);

            // Print summary
            TestExecutionSummary summary = listener.getSummary();
            printSummary(summary);

            return summary.getFailures().isEmpty();

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", "Failed to execute tests: " + e.getMessage()));
            if (verbose) {
                e.printStackTrace();
            }
            return false;
        }
    }

    private void printSummary(TestExecutionSummary summary) {
        long total = summary.getTestsFoundCount();
        long passed = summary.getTestsSucceededCount();
        long failed = summary.getTestsFailedCount();
        long skipped = summary.getTestsSkippedCount();

        System.out.println();

        if (failed == 0) {
            System.out.println(TerminalColors.status("Finished",
                "test [" + TerminalColors.green("passed") + "]"));
        } else {
            System.out.println(TerminalColors.status("Finished",
                "test [" + TerminalColors.red("FAILED") + "]"));
        }

        System.out.println();
        System.out.println("test result: " +
            (failed == 0 ? TerminalColors.green("ok") : TerminalColors.red("FAILED")) +
            ". " + TerminalColors.green(passed + " passed") +
            (failed > 0 ? "; " + TerminalColors.red(failed + " failed") : "") +
            (skipped > 0 ? "; " + TerminalColors.yellow(skipped + " skipped") : "") +
            "; " + total + " total");

        System.out.println();

        // Print failures
        if (!summary.getFailures().isEmpty()) {
            System.out.println(TerminalColors.bold("failures:"));
            System.out.println();

            for (TestExecutionSummary.Failure failure : summary.getFailures()) {
                System.out.println("---- " + failure.getTestIdentifier().getDisplayName() + " ----");
                System.out.println(TerminalColors.red(failure.getException().getMessage()));
                if (failure.getException().getCause() != null) {
                    System.out.println();
                    failure.getException().printStackTrace(System.out);
                }
                System.out.println();
            }
        }
    }

    /**
     * Verbose test execution listener
     */
    private static class VerboseTestListener implements TestExecutionListener {
        @Override
        public void executionStarted(org.junit.platform.launcher.TestIdentifier testIdentifier) {
            if (testIdentifier.isTest()) {
                System.out.print("   test " + testIdentifier.getDisplayName() + " ... ");
            }
        }

        @Override
        public void executionFinished(org.junit.platform.launcher.TestIdentifier testIdentifier,
                                     org.junit.platform.engine.TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                switch (testExecutionResult.getStatus()) {
                    case SUCCESSFUL:
                        System.out.println(TerminalColors.green("ok"));
                        break;
                    case FAILED:
                        System.out.println(TerminalColors.red("FAILED"));
                        break;
                    case ABORTED:
                        System.out.println(TerminalColors.yellow("ignored"));
                        break;
                }
            }
        }
    }
}
