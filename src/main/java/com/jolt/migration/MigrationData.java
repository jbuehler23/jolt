package com.jolt.migration;

import com.jolt.model.Dependency;

import java.util.*;

/**
 * Data extracted from Maven or Gradle build files
 */
public class MigrationData {
    private String name;
    private String version;
    private String description;
    private String mainClass;
    private List<String> authors = new ArrayList<>();
    private String license;

    private int javaVersion = 21;
    private List<String> compilerArgs = new ArrayList<>();
    private List<String> annotationProcessors = new ArrayList<>();

    private Map<String, Dependency> dependencies = new LinkedHashMap<>();
    private Map<String, Dependency> testDependencies = new LinkedHashMap<>();

    private List<String> workspaceMembers = new ArrayList<>();
    private boolean isWorkspace = false;

    private List<String> warnings = new ArrayList<>();
    private List<String> notes = new ArrayList<>();

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMainClass() { return mainClass; }
    public void setMainClass(String mainClass) { this.mainClass = mainClass; }

    public List<String> getAuthors() { return authors; }
    public void setAuthors(List<String> authors) { this.authors = authors; }

    public String getLicense() { return license; }
    public void setLicense(String license) { this.license = license; }

    public int getJavaVersion() { return javaVersion; }
    public void setJavaVersion(int javaVersion) { this.javaVersion = javaVersion; }

    public List<String> getCompilerArgs() { return compilerArgs; }
    public void setCompilerArgs(List<String> compilerArgs) { this.compilerArgs = compilerArgs; }

    public List<String> getAnnotationProcessors() { return annotationProcessors; }
    public void setAnnotationProcessors(List<String> annotationProcessors) { this.annotationProcessors = annotationProcessors; }

    public Map<String, Dependency> getDependencies() { return dependencies; }
    public void setDependencies(Map<String, Dependency> dependencies) { this.dependencies = dependencies; }

    public Map<String, Dependency> getTestDependencies() { return testDependencies; }
    public void setTestDependencies(Map<String, Dependency> testDependencies) { this.testDependencies = testDependencies; }

    public List<String> getWorkspaceMembers() { return workspaceMembers; }
    public void setWorkspaceMembers(List<String> workspaceMembers) { this.workspaceMembers = workspaceMembers; }

    public boolean isWorkspace() { return isWorkspace; }
    public void setWorkspace(boolean workspace) { isWorkspace = workspace; }

    public List<String> getWarnings() { return warnings; }
    public void addWarning(String warning) { this.warnings.add(warning); }

    public List<String> getNotes() { return notes; }
    public void addNote(String note) { this.notes.add(note); }
}
