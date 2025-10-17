package com.jolt.commands;

import com.jolt.core.*;
import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;

import javax.tools.*;
import java.io.File;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;

@Command(
    name = "check",
    description = "Check the project for errors without producing binaries"
)
public class CheckCommand implements Runnable {

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            System.out.println(TerminalColors.status("Checking",
                manifest.getPackageInfo().getName() + " v" + manifest.getPackageInfo().getVersion()));

            // Resolve dependencies
            Set<Dependency> allDependencies = new LinkedHashSet<>();
            allDependencies.addAll(manifest.getDependencies().values());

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
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            }

            // Download dependencies silently
            for (Dependency dep : resolved) {
                resolver.downloadJar(dep);
            }

            // Find source files
            JoltManifest.BuildConfig buildConfig = manifest.getBuild();
            Path sourceDir = currentPath.resolve(buildConfig.getSourceDir());

            if (!Files.exists(sourceDir)) {
                System.err.println(TerminalColors.error("Error", "Source directory not found: " + sourceDir));
                System.exit(1);
            }

            List<Path> sourceFiles = findJavaFiles(sourceDir);
            if (sourceFiles.isEmpty()) {
                System.out.println(TerminalColors.warning("Warning", "No Java source files found"));
                return;
            }

            long startTime = System.currentTimeMillis();

            // Type-check (compile with -proc:none to skip annotation processing and don't write output)
            boolean success = checkSources(sourceFiles, resolved, buildConfig, resolver);

            long duration = System.currentTimeMillis() - startTime;

            if (success) {
                System.out.println(TerminalColors.status("Finished",
                    manifest.getPackageInfo().getName() + " in " + String.format("%.2f", duration / 1000.0) + "s"));
            } else {
                System.exit(1);
            }

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            System.exit(1);
        }
    }

    private List<Path> findJavaFiles(Path directory) throws java.io.IOException {
        List<Path> javaFiles = new ArrayList<>();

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

    private boolean checkSources(List<Path> sourceFiles, Set<Dependency> dependencies,
                                  JoltManifest.BuildConfig buildConfig, DependencyResolver resolver)
        throws java.io.IOException {

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.err.println(TerminalColors.error("Error",
                "Java compiler not available. Make sure you're using a JDK."));
            return false;
        }

        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);

        List<File> files = sourceFiles.stream()
            .map(Path::toFile)
            .collect(Collectors.toList());

        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(files);

        // Build classpath
        List<String> classpathEntries = new ArrayList<>();
        for (Dependency dep : dependencies) {
            Path jarPath = resolver.downloadJar(dep);
            classpathEntries.add(jarPath.toString());
        }
        String classpath = String.join(File.pathSeparator, classpathEntries);

        // Options for checking only (no code generation)
        List<String> options = new ArrayList<>();
        options.add("-proc:none");  // Skip annotation processing

        if (!classpath.isEmpty()) {
            options.add("-cp");
            options.add(classpath);
        }

        options.add("-source");
        options.add(String.valueOf(buildConfig.getJavaVersion()));
        options.add("-target");
        options.add(String.valueOf(buildConfig.getJavaVersion()));

        // Use a custom file manager that doesn't write any files
        StandardJavaFileManager noOutputFileManager = new NoOutputFileManager(fileManager);

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        JavaCompiler.CompilationTask task = compiler.getTask(
            null,
            noOutputFileManager,
            diagnostics,
            options,
            null,
            compilationUnits
        );

        boolean success = task.call();

        // Print diagnostics
        for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
            if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                System.err.println(TerminalColors.error("error", diagnostic.getMessage(null)));
                if (diagnostic.getSource() != null) {
                    System.err.println("  " + TerminalColors.dim("-->") + " " +
                        diagnostic.getSource().getName() + ":" + diagnostic.getLineNumber());
                }
            } else if (diagnostic.getKind() == Diagnostic.Kind.WARNING) {
                System.out.println(TerminalColors.warning("warning", diagnostic.getMessage(null)));
            }
        }

        try {
            fileManager.close();
        } catch (java.io.IOException e) {
            System.err.println(TerminalColors.warning("Warning", "Could not close file manager: " + e.getMessage()));
        }

        return success;
    }

    /**
     * File manager that doesn't write any output files
     */
    private static class NoOutputFileManager extends ForwardingStandardJavaFileManager {
        protected NoOutputFileManager(StandardJavaFileManager fileManager) {
            super(fileManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String className,
                                                   JavaFileObject.Kind kind, FileObject sibling) {
            // Return a dummy file object that doesn't write anything
            return new DummyJavaFileObject(className, kind);
        }
    }

    /**
     * Dummy JavaFileObject that discards all writes
     */
    private static class DummyJavaFileObject extends SimpleJavaFileObject {
        protected DummyJavaFileObject(String className, JavaFileObject.Kind kind) {
            super(java.net.URI.create("dummy:///" + className.replace('.', '/') + kind.extension), kind);
        }

        @Override
        public java.io.OutputStream openOutputStream() {
            return new java.io.OutputStream() {
                @Override
                public void write(int b) {
                    // Discard
                }
            };
        }
    }
}
