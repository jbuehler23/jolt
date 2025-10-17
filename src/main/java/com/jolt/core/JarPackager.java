package com.jolt.core;

import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.jolt.util.TerminalColors;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.jar.*;
import java.util.zip.ZipEntry;

/**
 * Creates JAR files from compiled classes
 */
public class JarPackager {

    private final Path projectRoot;
    private final JoltManifest manifest;

    public JarPackager(Path projectRoot, JoltManifest manifest) {
        this.projectRoot = projectRoot;
        this.manifest = manifest;
    }

    /**
     * Create an executable uber-JAR with all dependencies
     */
    public Path createUberJar(Set<Dependency> dependencies, DependencyResolver resolver) throws IOException {
        System.out.println(TerminalColors.status("Packaging", "Creating uber-JAR"));

        Path outputDir = projectRoot.resolve(manifest.getBuild().getOutputDir());
        Path classesDir = outputDir.resolve("classes");

        String jarName = manifest.getPackageInfo().getName() + "-" +
                        manifest.getPackageInfo().getVersion() + "-jar-with-dependencies.jar";
        Path jarPath = outputDir.resolve(jarName);

        // Create manifest
        Manifest jarManifest = createManifest(true);

        try (JarOutputStream jos = new JarOutputStream(
                new BufferedOutputStream(Files.newOutputStream(jarPath)), jarManifest)) {

            // Add compiled classes
            addDirectoryToJar(classesDir, "", jos);

            // Add dependencies
            for (Dependency dep : dependencies) {
                Path depJar = resolver.getCachedJarPath(dep);
                if (Files.exists(depJar)) {
                    extractJarToJar(depJar, jos);
                }
            }
        }

        System.out.println(TerminalColors.status("Finished", "JAR created at " + jarPath));
        return jarPath;
    }

    /**
     * Create a slim JAR with classpath manifest
     */
    public Path createSlimJar(Set<Dependency> dependencies, DependencyResolver resolver) throws IOException {
        System.out.println(TerminalColors.status("Packaging", "Creating slim JAR"));

        Path outputDir = projectRoot.resolve(manifest.getBuild().getOutputDir());
        Path classesDir = outputDir.resolve("classes");
        Path libDir = outputDir.resolve("lib");

        // Create lib directory and copy dependencies
        Files.createDirectories(libDir);
        List<String> classpathEntries = new ArrayList<>();

        for (Dependency dep : dependencies) {
            Path depJar = resolver.getCachedJarPath(dep);
            if (Files.exists(depJar)) {
                Path libJar = libDir.resolve(depJar.getFileName());
                Files.copy(depJar, libJar, StandardCopyOption.REPLACE_EXISTING);
                classpathEntries.add("lib/" + depJar.getFileName());
            }
        }

        String jarName = manifest.getPackageInfo().getName() + "-" +
                        manifest.getPackageInfo().getVersion() + ".jar";
        Path jarPath = outputDir.resolve(jarName);

        // Create manifest with classpath
        Manifest jarManifest = createManifest(false);
        if (!classpathEntries.isEmpty()) {
            jarManifest.getMainAttributes().putValue("Class-Path", String.join(" ", classpathEntries));
        }

        try (JarOutputStream jos = new JarOutputStream(
                new BufferedOutputStream(Files.newOutputStream(jarPath)), jarManifest)) {

            // Add compiled classes only
            addDirectoryToJar(classesDir, "", jos);
        }

        System.out.println(TerminalColors.status("Finished", "JAR created at " + jarPath));
        return jarPath;
    }

    private Manifest createManifest(boolean uberJar) {
        Manifest manifest = new Manifest();
        Attributes mainAttributes = manifest.getMainAttributes();

        mainAttributes.put(Attributes.Name.MANIFEST_VERSION, "1.0");

        if (this.manifest.getPackageInfo().getMainClass() != null) {
            mainAttributes.put(Attributes.Name.MAIN_CLASS, this.manifest.getPackageInfo().getMainClass());
        }

        mainAttributes.putValue("Implementation-Title", this.manifest.getPackageInfo().getName());
        mainAttributes.putValue("Implementation-Version", this.manifest.getPackageInfo().getVersion());
        mainAttributes.putValue("Built-By", System.getProperty("user.name"));
        mainAttributes.putValue("Build-Jdk", System.getProperty("java.version"));
        mainAttributes.putValue("Created-By", "Jolt 0.2.0");

        return manifest;
    }

    private void addDirectoryToJar(Path directory, String prefix, JarOutputStream jos) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }

        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String entryName = prefix + directory.relativize(file).toString().replace('\\', '/');

                // Skip META-INF/MANIFEST.MF (we create our own)
                if (entryName.equals("META-INF/MANIFEST.MF")) {
                    return FileVisitResult.CONTINUE;
                }

                addFileToJar(file, entryName, jos);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                if (!dir.equals(directory)) {
                    String entryName = prefix + directory.relativize(dir).toString().replace('\\', '/') + "/";
                    JarEntry entry = new JarEntry(entryName);
                    entry.setTime(Files.getLastModifiedTime(dir).toMillis());
                    jos.putNextEntry(entry);
                    jos.closeEntry();
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void addFileToJar(Path file, String entryName, JarOutputStream jos) throws IOException {
        JarEntry entry = new JarEntry(entryName);
        entry.setTime(Files.getLastModifiedTime(file).toMillis());
        jos.putNextEntry(entry);
        Files.copy(file, jos);
        jos.closeEntry();
    }

    private void extractJarToJar(Path sourceJar, JarOutputStream jos) throws IOException {
        Set<String> addedEntries = new HashSet<>();

        try (JarFile jarFile = new JarFile(sourceJar.toFile())) {
            Enumeration<JarEntry> entries = jarFile.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();

                // Skip META-INF files from dependencies (except services)
                if (name.startsWith("META-INF/") && !name.startsWith("META-INF/services/")) {
                    continue;
                }

                // Avoid duplicate entries
                if (addedEntries.contains(name)) {
                    continue;
                }
                addedEntries.add(name);

                JarEntry newEntry = new JarEntry(name);
                newEntry.setTime(entry.getTime());
                jos.putNextEntry(newEntry);

                if (!entry.isDirectory()) {
                    try (InputStream is = jarFile.getInputStream(entry)) {
                        is.transferTo(jos);
                    }
                }

                jos.closeEntry();
            }
        }
    }
}
