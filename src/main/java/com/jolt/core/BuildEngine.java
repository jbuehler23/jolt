package com.jolt.core;

import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Incremental compilation engine with caching
 */
public class BuildEngine {

    private final Path projectRoot;
    private final JoltManifest manifest;
    private final Path buildCacheDir;
    private final Map<Path, String> fileHashes = new HashMap<>();

    public BuildEngine(Path projectRoot, JoltManifest manifest) {
        this.projectRoot = projectRoot;
        this.manifest = manifest;
        this.buildCacheDir = projectRoot.resolve(".jolt").resolve("cache");
    }

    public boolean build(Set<Dependency> dependencies, boolean release) throws IOException {
        System.out.println(TerminalColors.status("Compiling",
            manifest.getPackageInfo().getName() + " v" + manifest.getPackageInfo().getVersion()));

        // Create output directories
        JoltManifest.BuildConfig buildConfig = manifest.getBuild();
        Path outputDir = projectRoot.resolve(buildConfig.getOutputDir());
        Path classesDir = outputDir.resolve("classes");
        Files.createDirectories(classesDir);
        Files.createDirectories(buildCacheDir);

        // Find all Java source files
        Path sourceDir = projectRoot.resolve(buildConfig.getSourceDir());
        if (!Files.exists(sourceDir)) {
            System.err.println("Error: Source directory not found: " + sourceDir);
            return false;
        }

        List<Path> sourceFiles = findJavaFiles(sourceDir);
        if (sourceFiles.isEmpty()) {
            System.out.println(TerminalColors.warning("Warning", "No Java source files found"));
            return true;
        }

        // Determine which files need recompilation
        List<Path> filesToCompile = getFilesToCompile(sourceFiles, classesDir);

        if (filesToCompile.isEmpty()) {
            System.out.println(TerminalColors.status("Finished",
                manifest.getPackageInfo().getName() + " " + TerminalColors.dim("(up to date)")));
            return true;
        }

        long startTime = System.currentTimeMillis();

        // Build classpath
        String classpath = buildClasspath(dependencies);

        // Compile
        boolean success = compile(filesToCompile, classesDir, classpath, buildConfig);

        if (success) {
            // Copy resources
            Path resourceDir = projectRoot.resolve(buildConfig.getResourceDir());
            if (Files.exists(resourceDir)) {
                copyResources(resourceDir, classesDir);
            }

            // Update build cache
            updateBuildCache(sourceFiles);

            long duration = System.currentTimeMillis() - startTime;
            System.out.println(TerminalColors.status("Finished",
                manifest.getPackageInfo().getName() + " in " + String.format("%.2f", duration / 1000.0) + "s"));
        }

        return success;
    }

    private List<Path> findJavaFiles(Path sourceDir) throws IOException {
        List<Path> javaFiles = new ArrayList<>();

        Files.walkFileTree(sourceDir, new SimpleFileVisitor<Path>() {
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

    private List<Path> getFilesToCompile(List<Path> sourceFiles, Path classesDir) throws IOException {
        List<Path> filesToCompile = new ArrayList<>();
        Path cacheFile = buildCacheDir.resolve("source-hashes.txt");

        // Load previous hashes
        Map<String, String> previousHashes = new HashMap<>();
        if (Files.exists(cacheFile)) {
            Files.readAllLines(cacheFile).forEach(line -> {
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    previousHashes.put(parts[0], parts[1]);
                }
            });
        }

        // Check each file
        for (Path sourceFile : sourceFiles) {
            String relativePath = projectRoot.relativize(sourceFile).toString();
            String currentHash = computeHash(sourceFile);

            fileHashes.put(sourceFile, currentHash);

            // Check if file changed or class file doesn't exist
            String previousHash = previousHashes.get(relativePath);
            boolean changed = !currentHash.equals(previousHash);

            // Check if corresponding class file exists
            String className = sourceFile.getFileName().toString().replace(".java", ".class");
            Path classFile = classesDir.resolve(className);
            boolean classExists = Files.exists(classFile);

            if (changed || !classExists) {
                filesToCompile.add(sourceFile);
            }
        }

        return filesToCompile;
    }

    private String computeHash(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(Files.readAllBytes(file));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 not available", e);
        }
    }

    private void updateBuildCache(List<Path> sourceFiles) throws IOException {
        Path cacheFile = buildCacheDir.resolve("source-hashes.txt");
        List<String> lines = new ArrayList<>();

        for (Path sourceFile : sourceFiles) {
            String relativePath = projectRoot.relativize(sourceFile).toString();
            String hash = fileHashes.get(sourceFile);
            if (hash != null) {
                lines.add(relativePath + "=" + hash);
            }
        }

        Files.write(cacheFile, lines);
    }

    private String buildClasspath(Set<Dependency> dependencies) throws IOException {
        DependencyResolver resolver = new DependencyResolver();
        List<String> classpathEntries = new ArrayList<>();

        for (Dependency dep : dependencies) {
            Path jarPath = resolver.downloadJar(dep);
            classpathEntries.add(jarPath.toString());
        }

        return String.join(File.pathSeparator, classpathEntries);
    }

    private boolean compile(List<Path> sourceFiles, Path outputDir, String classpath, JoltManifest.BuildConfig buildConfig) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.err.println("Error: Java compiler not available. Make sure you're using a JDK, not a JRE.");
            return false;
        }

        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);

        List<File> files = sourceFiles.stream()
            .map(Path::toFile)
            .collect(Collectors.toList());

        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(files);

        List<String> options = new ArrayList<>();
        options.add("-d");
        options.add(outputDir.toString());

        if (!classpath.isEmpty()) {
            options.add("-cp");
            options.add(classpath);
        }

        options.add("-source");
        options.add(String.valueOf(buildConfig.getJavaVersion()));
        options.add("-target");
        options.add(String.valueOf(buildConfig.getJavaVersion()));

        // Annotation processor support
        if (buildConfig.getAnnotationProcessors() != null && !buildConfig.getAnnotationProcessors().isEmpty()) {
            // Create generated sources directory
            Path generatedSourcesDir = projectRoot.resolve(buildConfig.getGenerateSourcesDir());
            try {
                Files.createDirectories(generatedSourcesDir);
            } catch (IOException e) {
                System.err.println("Warning: Could not create generated sources directory: " + e.getMessage());
            }

            // Enable annotation processing
            options.add("-s");
            options.add(generatedSourcesDir.toString());

            // Specify processors
            String processors = String.join(",", buildConfig.getAnnotationProcessors());
            options.add("-processor");
            options.add(processors);

            System.out.println(TerminalColors.dim("   Processing annotations with: " + processors));
        }

        // Add any custom compiler args
        options.addAll(buildConfig.getCompilerArgs());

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
        } catch (IOException e) {
            System.err.println("Warning: Could not close file manager: " + e.getMessage());
        }

        return success;
    }

    private void copyResources(Path resourceDir, Path outputDir) throws IOException {
        Files.walkFileTree(resourceDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path relativePath = resourceDir.relativize(file);
                Path targetPath = outputDir.resolve(relativePath);
                Files.createDirectories(targetPath.getParent());
                Files.copy(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public void clean() throws IOException {
        Path outputDir = projectRoot.resolve(manifest.getBuild().getOutputDir());
        if (Files.exists(outputDir)) {
            deleteDirectory(outputDir);
            System.out.println("   Removed " + outputDir);
        }

        if (Files.exists(buildCacheDir)) {
            deleteDirectory(buildCacheDir);
        }
    }

    private void deleteDirectory(Path directory) throws IOException {
        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
