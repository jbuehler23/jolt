package com.jolt.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jolt.model.Dependency;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Resolves and downloads dependencies from Maven Central
 */
public class DependencyResolver {

    private static final String MAVEN_CENTRAL_URL = "https://repo1.maven.org/maven2";
    private static final String MAVEN_SEARCH_API = "https://search.maven.org/solrsearch/select";
    private final OkHttpClient httpClient;
    private final Path cacheDir;

    public DependencyResolver() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

        // Cache directory in user's home
        this.cacheDir = Paths.get(System.getProperty("user.home"), ".jolt", "cache");
        try {
            Files.createDirectories(cacheDir);
        } catch (IOException e) {
            System.err.println("Warning: Could not create cache directory: " + e.getMessage());
        }
    }

    /**
     * Resolve all transitive dependencies
     */
    public Set<Dependency> resolveAll(Collection<Dependency> dependencies) throws IOException {
        Set<Dependency> resolved = new LinkedHashSet<>();
        Set<String> visited = new HashSet<>();

        for (Dependency dep : dependencies) {
            resolveDependency(dep, resolved, visited);
        }

        return resolved;
    }

    private void resolveDependency(Dependency dep, Set<Dependency> resolved, Set<String> visited) throws IOException {
        String key = dep.getGroupId() + ":" + dep.getArtifactId();

        if (visited.contains(key)) {
            return;
        }

        visited.add(key);
        resolved.add(dep);

        // Fetch and parse POM to get transitive dependencies
        List<Dependency> transitive = getTransitiveDependencies(dep);
        for (Dependency transDep : transitive) {
            resolveDependency(transDep, resolved, visited);
        }
    }

    /**
     * Get transitive dependencies by parsing the POM file
     */
    private List<Dependency> getTransitiveDependencies(Dependency dep) {
        try {
            String pomUrl = String.format("%s/%s/%s/%s/%s-%s.pom",
                MAVEN_CENTRAL_URL,
                dep.getGroupId().replace('.', '/'),
                dep.getArtifactId(),
                dep.getVersion(),
                dep.getArtifactId(),
                dep.getVersion()
            );

            Request request = new Request.Builder()
                .url(pomUrl)
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String pomContent = response.body().string();
                    return parsePomDependencies(pomContent);
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not fetch transitive dependencies for " + dep + ": " + e.getMessage());
        }

        return Collections.emptyList();
    }

    /**
     * Simple POM parser to extract dependencies
     */
    private List<Dependency> parsePomDependencies(String pomContent) {
        List<Dependency> deps = new ArrayList<>();

        try {
            // Very basic XML parsing - in production, use proper XML parser
            int dependenciesStart = pomContent.indexOf("<dependencies>");
            int dependenciesEnd = pomContent.indexOf("</dependencies>");

            if (dependenciesStart != -1 && dependenciesEnd != -1) {
                String depsSection = pomContent.substring(dependenciesStart, dependenciesEnd);

                // Extract each dependency block
                int pos = 0;
                while ((pos = depsSection.indexOf("<dependency>", pos)) != -1) {
                    int endPos = depsSection.indexOf("</dependency>", pos);
                    if (endPos == -1) break;

                    String depBlock = depsSection.substring(pos, endPos);

                    String groupId = extractXmlValue(depBlock, "groupId");
                    String artifactId = extractXmlValue(depBlock, "artifactId");
                    String version = extractXmlValue(depBlock, "version");
                    String scope = extractXmlValue(depBlock, "scope");

                    // Only include compile scope (default) dependencies
                    if (groupId != null && artifactId != null && version != null) {
                        if (scope == null || scope.equals("compile")) {
                            Dependency dep = new Dependency(groupId, artifactId, version);
                            deps.add(dep);
                        }
                    }

                    pos = endPos;
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Error parsing POM: " + e.getMessage());
        }

        return deps;
    }

    private String extractXmlValue(String xml, String tag) {
        String startTag = "<" + tag + ">";
        String endTag = "</" + tag + ">";

        int start = xml.indexOf(startTag);
        int end = xml.indexOf(endTag);

        if (start != -1 && end != -1 && start < end) {
            return xml.substring(start + startTag.length(), end).trim();
        }

        return null;
    }

    /**
     * Download a JAR file to the cache
     */
    public Path downloadJar(Dependency dep) throws IOException {
        Path jarPath = getCachedJarPath(dep);

        if (Files.exists(jarPath)) {
            return jarPath; // Already cached
        }

        String jarUrl = String.format("%s/%s/%s/%s/%s-%s.jar",
            MAVEN_CENTRAL_URL,
            dep.getGroupId().replace('.', '/'),
            dep.getArtifactId(),
            dep.getVersion(),
            dep.getArtifactId(),
            dep.getVersion()
        );

        Request request = new Request.Builder()
            .url(jarUrl)
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to download " + dep + ": " + response.code());
            }

            if (response.body() != null) {
                Files.createDirectories(jarPath.getParent());
                Files.write(jarPath, response.body().bytes());
                return jarPath;
            }
        }

        throw new IOException("Failed to download " + dep);
    }

    /**
     * Search for artifacts in Maven Central
     */
    public List<Dependency> search(String query) throws IOException {
        String searchUrl = MAVEN_SEARCH_API + "?q=" + query + "&rows=20&wt=json";

        Request request = new Request.Builder()
            .url(searchUrl)
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Search failed: " + response.code());
            }

            String jsonResponse = response.body().string();
            JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
            JsonObject responseObj = root.getAsJsonObject("response");
            JsonArray docs = responseObj.getAsJsonArray("docs");

            List<Dependency> results = new ArrayList<>();
            for (JsonElement doc : docs) {
                JsonObject artifact = doc.getAsJsonObject();
                String groupId = artifact.get("g").getAsString();
                String artifactId = artifact.get("a").getAsString();
                String version = artifact.get("latestVersion").getAsString();

                results.add(new Dependency(groupId, artifactId, version));
            }

            return results;
        }
    }

    public Path getCachedJarPath(Dependency dep) {
        return cacheDir
            .resolve(dep.getGroupId().replace('.', '/'))
            .resolve(dep.getArtifactId())
            .resolve(dep.getVersion())
            .resolve(dep.getArtifactId() + "-" + dep.getVersion() + ".jar");
    }

    public Path getCacheDir() {
        return cacheDir;
    }
}
