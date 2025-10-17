package com.jolt.model;

import java.util.*;

/**
 * Represents the Jolt.toml manifest file
 */
public class JoltManifest {
    private PackageInfo packageInfo;
    private Map<String, Dependency> dependencies = new HashMap<>();
    private Map<String, Dependency> devDependencies = new HashMap<>();
    private Map<String, Dependency> buildDependencies = new HashMap<>();
    private BuildConfig build;
    private WorkspaceConfig workspace;

    public static class PackageInfo {
        private String name;
        private String version;
        private List<String> authors;
        private String description;
        private String license;
        private String mainClass;

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }

        public List<String> getAuthors() { return authors; }
        public void setAuthors(List<String> authors) { this.authors = authors; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getLicense() { return license; }
        public void setLicense(String license) { this.license = license; }

        public String getMainClass() { return mainClass; }
        public void setMainClass(String mainClass) { this.mainClass = mainClass; }
    }

    public static class BuildConfig {
        private String sourceDir = "src/main/java";
        private String testDir = "src/test/java";
        private String resourceDir = "src/main/resources";
        private String outputDir = "target";
        private int javaVersion = 21;
        private List<String> compilerArgs = new ArrayList<>();
        private List<String> annotationProcessors = new ArrayList<>();
        private String generateSourcesDir = "target/generated-sources";

        // Getters and setters
        public String getSourceDir() { return sourceDir; }
        public void setSourceDir(String sourceDir) { this.sourceDir = sourceDir; }

        public String getTestDir() { return testDir; }
        public void setTestDir(String testDir) { this.testDir = testDir; }

        public String getResourceDir() { return resourceDir; }
        public void setResourceDir(String resourceDir) { this.resourceDir = resourceDir; }

        public String getOutputDir() { return outputDir; }
        public void setOutputDir(String outputDir) { this.outputDir = outputDir; }

        public int getJavaVersion() { return javaVersion; }
        public void setJavaVersion(int javaVersion) { this.javaVersion = javaVersion; }

        public List<String> getCompilerArgs() { return compilerArgs; }
        public void setCompilerArgs(List<String> compilerArgs) { this.compilerArgs = compilerArgs; }

        public List<String> getAnnotationProcessors() { return annotationProcessors; }
        public void setAnnotationProcessors(List<String> annotationProcessors) { this.annotationProcessors = annotationProcessors; }

        public String getGenerateSourcesDir() { return generateSourcesDir; }
        public void setGenerateSourcesDir(String generateSourcesDir) { this.generateSourcesDir = generateSourcesDir; }
    }

    public static class WorkspaceConfig {
        private List<String> members = new ArrayList<>();
        private List<String> exclude = new ArrayList<>();
        private Map<String, Dependency> dependencies = new HashMap<>();

        // Getters and setters
        public List<String> getMembers() { return members; }
        public void setMembers(List<String> members) { this.members = members; }

        public List<String> getExclude() { return exclude; }
        public void setExclude(List<String> exclude) { this.exclude = exclude; }

        public Map<String, Dependency> getDependencies() { return dependencies; }
        public void setDependencies(Map<String, Dependency> dependencies) { this.dependencies = dependencies; }
    }

    // Main getters and setters
    public PackageInfo getPackageInfo() { return packageInfo; }
    public void setPackageInfo(PackageInfo packageInfo) { this.packageInfo = packageInfo; }

    public Map<String, Dependency> getDependencies() { return dependencies; }
    public void setDependencies(Map<String, Dependency> dependencies) { this.dependencies = dependencies; }

    public Map<String, Dependency> getDevDependencies() { return devDependencies; }
    public void setDevDependencies(Map<String, Dependency> devDependencies) { this.devDependencies = devDependencies; }

    public Map<String, Dependency> getBuildDependencies() { return buildDependencies; }
    public void setBuildDependencies(Map<String, Dependency> buildDependencies) { this.buildDependencies = buildDependencies; }

    public BuildConfig getBuild() { return build; }
    public void setBuild(BuildConfig build) { this.build = build; }

    public WorkspaceConfig getWorkspace() { return workspace; }
    public void setWorkspace(WorkspaceConfig workspace) { this.workspace = workspace; }
}
