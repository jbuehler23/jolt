package com.jolt.core;

import com.jolt.model.Dependency;
import com.jolt.model.JoltManifest;
import com.moandjiezana.toml.Toml;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Parser for Jolt.toml manifest files
 */
public class ManifestParser {

    public static JoltManifest parse(Path manifestPath) throws IOException {
        if (!Files.exists(manifestPath)) {
            throw new IOException("Jolt.toml not found at: " + manifestPath);
        }

        Toml toml = new Toml().read(manifestPath.toFile());
        JoltManifest manifest = new JoltManifest();

        // Parse package section
        Toml packageToml = toml.getTable("package");
        if (packageToml != null) {
            JoltManifest.PackageInfo packageInfo = new JoltManifest.PackageInfo();
            packageInfo.setName(packageToml.getString("name"));
            packageInfo.setVersion(packageToml.getString("version"));
            packageInfo.setDescription(packageToml.getString("description"));
            packageInfo.setLicense(packageToml.getString("license"));
            packageInfo.setMainClass(packageToml.getString("main-class"));

            List<String> authors = packageToml.getList("authors");
            if (authors != null) {
                packageInfo.setAuthors(authors);
            }

            manifest.setPackageInfo(packageInfo);
        }

        // Parse dependencies
        Map<String, Object> deps = toml.getTable("dependencies");
        if (deps != null) {
            manifest.setDependencies(parseDependencies(deps));
        }

        // Parse dev-dependencies
        Map<String, Object> devDeps = toml.getTable("dev-dependencies");
        if (devDeps != null) {
            manifest.setDevDependencies(parseDependencies(devDeps));
        }

        // Parse build-dependencies
        Map<String, Object> buildDeps = toml.getTable("build-dependencies");
        if (buildDeps != null) {
            manifest.setBuildDependencies(parseDependencies(buildDeps));
        }

        // Parse build configuration
        Toml buildToml = toml.getTable("build");
        if (buildToml != null) {
            JoltManifest.BuildConfig buildConfig = new JoltManifest.BuildConfig();
            if (buildToml.getString("source-dir") != null) {
                buildConfig.setSourceDir(buildToml.getString("source-dir"));
            }
            if (buildToml.getString("test-dir") != null) {
                buildConfig.setTestDir(buildToml.getString("test-dir"));
            }
            if (buildToml.getString("resource-dir") != null) {
                buildConfig.setResourceDir(buildToml.getString("resource-dir"));
            }
            if (buildToml.getString("output-dir") != null) {
                buildConfig.setOutputDir(buildToml.getString("output-dir"));
            }
            if (buildToml.getLong("java-version") != null) {
                buildConfig.setJavaVersion(buildToml.getLong("java-version").intValue());
            }
            List<String> compilerArgs = buildToml.getList("compiler-args");
            if (compilerArgs != null) {
                buildConfig.setCompilerArgs(compilerArgs);
            }
            manifest.setBuild(buildConfig);
        } else {
            // Use defaults
            manifest.setBuild(new JoltManifest.BuildConfig());
        }

        // Parse workspace configuration
        Toml workspaceToml = toml.getTable("workspace");
        if (workspaceToml != null) {
            JoltManifest.WorkspaceConfig workspaceConfig = new JoltManifest.WorkspaceConfig();
            List<String> members = workspaceToml.getList("members");
            if (members != null) {
                workspaceConfig.setMembers(members);
            }
            List<String> exclude = workspaceToml.getList("exclude");
            if (exclude != null) {
                workspaceConfig.setExclude(exclude);
            }
            Map<String, Object> wsDeps = workspaceToml.getTable("dependencies");
            if (wsDeps != null) {
                workspaceConfig.setDependencies(parseDependencies(wsDeps));
            }
            manifest.setWorkspace(workspaceConfig);
        }

        return manifest;
    }

    private static Map<String, Dependency> parseDependencies(Map<String, Object> depsMap) {
        Map<String, Dependency> dependencies = new HashMap<>();

        for (Map.Entry<String, Object> entry : depsMap.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            Dependency dep = new Dependency();

            if (value instanceof String) {
                // Simple version string: "com.google.guava:guava" = "32.1.3-jre"
                String[] parts = key.split(":");
                if (parts.length == 2) {
                    dep.setGroupId(parts[0]);
                    dep.setArtifactId(parts[1]);
                    dep.setVersion((String) value);
                    dependencies.put(key, dep);
                }
            } else if (value instanceof Map) {
                // Detailed dependency specification
                @SuppressWarnings("unchecked")
                Map<String, Object> depMap = (Map<String, Object>) value;

                dep.setGroupId((String) depMap.get("group"));
                dep.setArtifactId((String) depMap.get("artifact"));
                dep.setVersion((String) depMap.get("version"));

                if (depMap.containsKey("scope")) {
                    dep.setScope((String) depMap.get("scope"));
                }
                if (depMap.containsKey("optional")) {
                    dep.setOptional((Boolean) depMap.get("optional"));
                }

                dependencies.put(key, dep);
            }
        }

        return dependencies;
    }

    public static void write(Path manifestPath, JoltManifest manifest) throws IOException {
        StringBuilder toml = new StringBuilder();

        // Write package section
        JoltManifest.PackageInfo pkg = manifest.getPackageInfo();
        toml.append("[package]\n");
        toml.append("name = \"").append(pkg.getName()).append("\"\n");
        toml.append("version = \"").append(pkg.getVersion()).append("\"\n");

        if (pkg.getDescription() != null) {
            toml.append("description = \"").append(pkg.getDescription()).append("\"\n");
        }
        if (pkg.getMainClass() != null) {
            toml.append("main-class = \"").append(pkg.getMainClass()).append("\"\n");
        }
        if (pkg.getAuthors() != null && !pkg.getAuthors().isEmpty()) {
            toml.append("authors = [");
            for (int i = 0; i < pkg.getAuthors().size(); i++) {
                if (i > 0) toml.append(", ");
                toml.append("\"").append(pkg.getAuthors().get(i)).append("\"");
            }
            toml.append("]\n");
        }
        if (pkg.getLicense() != null) {
            toml.append("license = \"").append(pkg.getLicense()).append("\"\n");
        }

        toml.append("\n");

        // Write build section if non-default
        JoltManifest.BuildConfig build = manifest.getBuild();
        if (build != null && build.getJavaVersion() != 21) {
            toml.append("[build]\n");
            toml.append("java-version = ").append(build.getJavaVersion()).append("\n\n");
        }

        // Write dependencies
        if (!manifest.getDependencies().isEmpty()) {
            toml.append("[dependencies]\n");
            for (Map.Entry<String, Dependency> entry : manifest.getDependencies().entrySet()) {
                Dependency dep = entry.getValue();
                String key = dep.getGroupId() + ":" + dep.getArtifactId();
                toml.append("\"").append(key).append("\" = \"").append(dep.getVersion()).append("\"\n");
            }
            toml.append("\n");
        }

        // Write dev-dependencies
        if (!manifest.getDevDependencies().isEmpty()) {
            toml.append("[dev-dependencies]\n");
            for (Map.Entry<String, Dependency> entry : manifest.getDevDependencies().entrySet()) {
                Dependency dep = entry.getValue();
                String key = dep.getGroupId() + ":" + dep.getArtifactId();
                toml.append("\"").append(key).append("\" = \"").append(dep.getVersion()).append("\"\n");
            }
            toml.append("\n");
        }

        Files.writeString(manifestPath, toml.toString());
    }
}
