package com.jolt.commands;

import com.jolt.core.ManifestParser;
import com.jolt.model.JoltManifest;
import com.jolt.templates.QuarkusTemplate;
import com.jolt.templates.SpringBootTemplate;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Command(
    name = "new",
    description = "Create a new Jolt package"
)
public class NewCommand implements Runnable {

    @Parameters(index = "0", description = "The name of the package to create")
    private String packageName;

    @Option(names = {"--spring-boot"}, description = "Create a Spring Boot project")
    private boolean springBoot;

    @Option(names = {"--quarkus"}, description = "Create a Quarkus project")
    private boolean quarkus;

    @Option(names = {"--package"}, description = "Java package name (default: com.example)")
    private String javaPackage = "com.example";

    @Override
    public void run() {
        try {
            Path projectPath = Paths.get(packageName);

            if (Files.exists(projectPath)) {
                System.err.println(TerminalColors.error("Error", "Directory '" + packageName + "' already exists"));
                System.exit(1);
            }

            // Create project directory
            Files.createDirectories(projectPath);

            // Determine which template to use
            if (springBoot && quarkus) {
                System.err.println(TerminalColors.error("Error", "Cannot specify both --spring-boot and --quarkus"));
                System.exit(1);
            }

            if (springBoot) {
                createSpringBootProject(projectPath);
            } else if (quarkus) {
                createQuarkusProject(projectPath);
            } else {
                createBasicProject(projectPath);
            }

            // Success message
            System.out.println(TerminalColors.brightGreen("     Created") + " " +
                TerminalColors.bold(packageName) + " package");
            System.out.println();
            System.out.println("Next steps:");
            System.out.println("  " + TerminalColors.cyan("cd " + packageName));
            System.out.println("  " + TerminalColors.cyan("jolt build"));
            System.out.println("  " + TerminalColors.cyan("jolt run"));

        } catch (IOException e) {
            System.err.println(TerminalColors.error("Error", "Failed to create project: " + e.getMessage()));
            e.printStackTrace();
            System.exit(1);
        }
    }

    private void createSpringBootProject(Path projectPath) throws IOException {
        System.out.println(TerminalColors.status("Creating", "Spring Boot project"));
        SpringBootTemplate template = new SpringBootTemplate();
        template.generate(projectPath, packageName, javaPackage);
    }

    private void createQuarkusProject(Path projectPath) throws IOException {
        System.out.println(TerminalColors.status("Creating", "Quarkus project"));
        QuarkusTemplate template = new QuarkusTemplate();
        template.generate(projectPath, packageName, javaPackage);
    }

    private void createBasicProject(Path projectPath) throws IOException {
        System.out.println(TerminalColors.status("Creating", "basic Java project"));

        // Create directory structure
        Files.createDirectories(projectPath.resolve("src/main/java"));
        Files.createDirectories(projectPath.resolve("src/main/resources"));
        Files.createDirectories(projectPath.resolve("src/test/java"));

        // Create Jolt.toml
        JoltManifest manifest = new JoltManifest();
        JoltManifest.PackageInfo packageInfo = new JoltManifest.PackageInfo();
        packageInfo.setName(packageName);
        packageInfo.setVersion("0.1.0");
        packageInfo.setAuthors(List.of(System.getProperty("user.name")));
        packageInfo.setMainClass("Main");

        manifest.setPackageInfo(packageInfo);
        manifest.setBuild(new JoltManifest.BuildConfig());

        Path manifestPath = projectPath.resolve("Jolt.toml");
        ManifestParser.write(manifestPath, manifest);

        // Create a simple Main.java file
        String mainClass = """
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello from %s!");
        System.out.println("Built with Jolt - the lightning-fast Java build tool!");
    }
}
""".formatted(packageName);

        Files.writeString(projectPath.resolve("src/main/java/Main.java"), mainClass);

        // Create .gitignore
        String gitignore = """
target/
*.class
*.jar
*.log
.jolt/
Jolt.lock

# IDE files
.idea/
*.iml
.vscode/
.settings/
.project
.classpath

# OS files
.DS_Store
Thumbs.db
""";
        Files.writeString(projectPath.resolve(".gitignore"), gitignore);
    }
}
