package com.jolt.migration;

import com.jolt.model.Dependency;
import org.apache.maven.model.Model;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * Parses Maven pom.xml files and extracts project information
 */
public class MavenParser {

    public MigrationData parsePom(Path pomPath) throws Exception {
        if (!Files.exists(pomPath)) {
            throw new IllegalArgumentException("pom.xml not found at: " + pomPath);
        }

        MavenXpp3Reader reader = new MavenXpp3Reader();
        Model model;

        try (FileReader fileReader = new FileReader(pomPath.toFile())) {
            model = reader.read(fileReader);
        }

        MigrationData data = new MigrationData();

        // Extract package info
        extractPackageInfo(model, data);

        // Extract dependencies
        extractDependencies(model, data);

        // Extract build configuration
        extractBuildConfig(model, data);

        // Check for multi-module project
        extractModules(model, data);

        return data;
    }

    private void extractPackageInfo(Model model, MigrationData data) {
        // Project name (use artifactId)
        String name = model.getArtifactId();
        if (name != null) {
            data.setName(name);
        }

        // Version
        String version = model.getVersion();
        if (version == null && model.getParent() != null) {
            version = model.getParent().getVersion();
        }
        if (version != null) {
            // Remove -SNAPSHOT suffix
            version = version.replace("-SNAPSHOT", "");
            data.setVersion(version);
        } else {
            data.setVersion("0.1.0");
            data.addWarning("No version found, using default: 0.1.0");
        }

        // Description
        if (model.getDescription() != null && !model.getDescription().isEmpty()) {
            data.setDescription(model.getDescription());
        }

        // License
        if (model.getLicenses() != null && !model.getLicenses().isEmpty()) {
            String license = model.getLicenses().get(0).getName();
            data.setLicense(license);
        }

        // Developers as authors
        if (model.getDevelopers() != null && !model.getDevelopers().isEmpty()) {
            model.getDevelopers().forEach(dev -> {
                String author = dev.getName();
                if (dev.getEmail() != null) {
                    author += " <" + dev.getEmail() + ">";
                }
                data.getAuthors().add(author);
            });
        }

        // Check for Spring Boot (common case)
        if (model.getParent() != null &&
            model.getParent().getGroupId() != null &&
            model.getParent().getGroupId().equals("org.springframework.boot")) {
            data.addNote("Detected Spring Boot project");
        }
    }

    private void extractDependencies(Model model, MigrationData data) {
        if (model.getDependencies() == null) {
            return;
        }

        for (org.apache.maven.model.Dependency mavenDep : model.getDependencies()) {
            String groupId = mavenDep.getGroupId();
            String artifactId = mavenDep.getArtifactId();
            String version = mavenDep.getVersion();
            String scope = mavenDep.getScope();

            // Skip if version is a property (can't resolve without full Maven execution)
            if (version != null && version.startsWith("${")) {
                // Try to resolve from properties
                version = resolveProperty(version, model.getProperties());
                if (version.startsWith("${")) {
                    data.addWarning("Could not resolve version property for " + groupId + ":" + artifactId);
                    continue;
                }
            }

            String key = groupId + ":" + artifactId;
            Dependency dep = new Dependency(groupId, artifactId, version);

            // Map scope to Jolt dependency type
            if ("test".equals(scope)) {
                data.getTestDependencies().put(key, dep);
            } else {
                // compile, runtime, provided, system all go to main dependencies
                data.getDependencies().put(key, dep);
            }
        }
    }

    private void extractBuildConfig(Model model, MigrationData data) {
        if (model.getBuild() == null) {
            return;
        }

        // Extract Java version from maven-compiler-plugin
        Plugin compilerPlugin = findPlugin(model, "maven-compiler-plugin");
        if (compilerPlugin != null && compilerPlugin.getConfiguration() != null) {
            Xpp3Dom config = (Xpp3Dom) compilerPlugin.getConfiguration();

            // Try source/target first
            Xpp3Dom source = config.getChild("source");
            if (source != null) {
                try {
                    int javaVersion = Integer.parseInt(source.getValue());
                    data.setJavaVersion(javaVersion);
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }

            // Try release (preferred in newer Maven)
            Xpp3Dom release = config.getChild("release");
            if (release != null) {
                try {
                    int javaVersion = Integer.parseInt(release.getValue());
                    data.setJavaVersion(javaVersion);
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }

            // Extract compiler args
            Xpp3Dom compilerArgs = config.getChild("compilerArgs");
            if (compilerArgs != null) {
                for (Xpp3Dom arg : compilerArgs.getChildren("arg")) {
                    String argValue = arg.getValue();
                    if (argValue != null && !argValue.isEmpty()) {
                        data.getCompilerArgs().add(argValue);
                    }
                }
            }
        }

        // Check for annotation processors
        if (compilerPlugin != null) {
            // Check if annotation processing is enabled
            Xpp3Dom config = (Xpp3Dom) compilerPlugin.getConfiguration();
            if (config != null) {
                Xpp3Dom annotationProcessors = config.getChild("annotationProcessors");
                if (annotationProcessors != null) {
                    for (Xpp3Dom processor : annotationProcessors.getChildren("annotationProcessor")) {
                        String processorClass = processor.getValue();
                        if (processorClass != null) {
                            data.getAnnotationProcessors().add(processorClass);
                        }
                    }
                }
            }
        }

        // Detect common annotation processors from dependencies
        detectAnnotationProcessors(data);
    }

    private void detectAnnotationProcessors(MigrationData data) {
        // Check for Lombok
        if (data.getDependencies().containsKey("org.projectlombok:lombok")) {
            if (!data.getAnnotationProcessors().contains("lombok.launch.AnnotationProcessorHider$AnnotationProcessor")) {
                data.getAnnotationProcessors().add("lombok.launch.AnnotationProcessorHider$AnnotationProcessor");
                data.addNote("Auto-detected Lombok annotation processor");
            }
        }

        // Check for MapStruct
        if (data.getDependencies().containsKey("org.mapstruct:mapstruct")) {
            if (!data.getAnnotationProcessors().contains("org.mapstruct.ap.MappingProcessor")) {
                data.getAnnotationProcessors().add("org.mapstruct.ap.MappingProcessor");
                data.addNote("Auto-detected MapStruct annotation processor");
            }
        }
    }

    private void extractModules(Model model, MigrationData data) {
        if (model.getModules() != null && !model.getModules().isEmpty()) {
            data.setWorkspace(true);
            data.setWorkspaceMembers(model.getModules());
            data.addNote("Detected multi-module project - converted to workspace");
        }
    }

    private Plugin findPlugin(Model model, String artifactId) {
        if (model.getBuild() == null || model.getBuild().getPlugins() == null) {
            return null;
        }

        for (Plugin plugin : model.getBuild().getPlugins()) {
            if (artifactId.equals(plugin.getArtifactId())) {
                return plugin;
            }
        }
        return null;
    }

    private String resolveProperty(String value, Properties properties) {
        if (!value.startsWith("${") || !value.endsWith("}")) {
            return value;
        }

        String propertyName = value.substring(2, value.length() - 1);
        String resolved = properties.getProperty(propertyName);
        return resolved != null ? resolved : value;
    }
}
