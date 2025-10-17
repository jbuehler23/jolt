package com.jolt.commands;

import com.jolt.core.ManifestParser;
import com.jolt.model.JoltManifest;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Command(
    name = "init",
    description = "Create a new Jolt package in an existing directory"
)
public class InitCommand implements Runnable {

    @Option(names = {"-n", "--name"}, description = "Set the package name")
    private String packageName;

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();

            if (packageName == null) {
                packageName = currentPath.getFileName().toString();
            }

            // Check if Jolt.toml already exists
            Path manifestPath = currentPath.resolve("Jolt.toml");
            if (Files.exists(manifestPath)) {
                System.err.println("Error: Jolt.toml already exists");
                System.exit(1);
            }

            // Create directory structure if it doesn't exist
            Files.createDirectories(currentPath.resolve("src/main/java"));
            Files.createDirectories(currentPath.resolve("src/main/resources"));
            Files.createDirectories(currentPath.resolve("src/test/java"));

            // Create Jolt.toml
            JoltManifest manifest = new JoltManifest();
            JoltManifest.PackageInfo packageInfo = new JoltManifest.PackageInfo();
            packageInfo.setName(packageName);
            packageInfo.setVersion("0.1.0");
            packageInfo.setAuthors(List.of(System.getProperty("user.name")));

            manifest.setPackageInfo(packageInfo);
            manifest.setBuild(new JoltManifest.BuildConfig());

            ManifestParser.write(manifestPath, manifest);

            // Create .gitignore if it doesn't exist
            Path gitignorePath = currentPath.resolve(".gitignore");
            if (!Files.exists(gitignorePath)) {
                String gitignore = "target/\n" +
                                 "*.class\n" +
                                 "*.jar\n" +
                                 "*.log\n" +
                                 ".jolt/\n" +
                                 "Jolt.lock\n";
                Files.writeString(gitignorePath, gitignore);
            }

            System.out.println("     Created binary (application) `" + packageName + "` package");

        } catch (IOException e) {
            System.err.println("Error initializing project: " + e.getMessage());
            System.exit(1);
        }
    }
}
