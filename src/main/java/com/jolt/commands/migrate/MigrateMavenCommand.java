package com.jolt.commands.migrate;

import com.jolt.migration.*;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Migrates Maven projects to Jolt
 */
@Command(
    name = "maven",
    description = "Migrate from Maven (pom.xml) to Jolt"
)
public class MigrateMavenCommand implements Runnable {

    @Parameters(index = "0", description = "Project directory (default: current directory)", defaultValue = ".")
    private String projectPath;

    @Option(names = {"--dry-run"}, description = "Preview migration without creating files")
    private boolean dryRun;

    @Option(names = {"--keep-pom"}, description = "Keep pom.xml after migration")
    private boolean keepPom;

    @Override
    public void run() {
        try {
            Path project = Paths.get(projectPath).toAbsolutePath().normalize();
            Path pomPath = project.resolve("pom.xml");

            if (!Files.exists(pomPath)) {
                System.err.println(TerminalColors.error("Error", "pom.xml not found in: " + project));
                System.exit(1);
            }

            System.out.println(TerminalColors.status("Analyzing", "pom.xml"));

            // Parse pom.xml
            MavenParser parser = new MavenParser();
            MigrationData data = parser.parsePom(pomPath);

            System.out.println(TerminalColors.dim("   Found: ") + data.getName() + " v" + data.getVersion());
            System.out.println();

            // Build Jolt.toml content
            JoltManifestBuilder builder = new JoltManifestBuilder(data);
            String tomlContent = builder.build();

            if (dryRun) {
                // Dry run - just show preview
                MigrationReport.printDryRunReport(data, tomlContent);
            } else {
                // Write Jolt.toml
                Path joltTomlPath = project.resolve("Jolt.toml");

                if (Files.exists(joltTomlPath)) {
                    System.err.println(TerminalColors.error("Error",
                        "Jolt.toml already exists. Remove it first or use --dry-run to preview"));
                    System.exit(1);
                }

                System.out.println(TerminalColors.status("Creating", "Jolt.toml"));
                Files.writeString(joltTomlPath, tomlContent);
                System.out.println(TerminalColors.brightGreen("✓") + " Written to Jolt.toml");

                // Optionally backup/remove pom.xml
                if (!keepPom) {
                    Path pomBackup = project.resolve("pom.xml.bak");
                    Files.move(pomPath, pomBackup);
                    System.out.println(TerminalColors.dim("   Backed up pom.xml to pom.xml.bak"));
                }

                // Print report
                MigrationReport.printReport(data, true);
            }

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", "Migration failed: " + e.getMessage()));
            if (System.getenv("JOLT_DEBUG") != null) {
                e.printStackTrace();
            }
            System.exit(1);
        }
    }
}
