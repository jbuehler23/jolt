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
 * Migrates Gradle projects to Jolt
 */
@Command(
    name = "gradle",
    description = "Migrate from Gradle (build.gradle) to Jolt"
)
public class MigrateGradleCommand implements Runnable {

    @Parameters(index = "0", description = "Project directory (default: current directory)", defaultValue = ".")
    private String projectPath;

    @Option(names = {"--dry-run"}, description = "Preview migration without creating files")
    private boolean dryRun;

    @Option(names = {"--keep-gradle"}, description = "Keep build.gradle after migration")
    private boolean keepGradle;

    @Option(names = {"--kotlin"}, description = "Parse build.gradle.kts (Kotlin DSL)")
    private boolean kotlin;

    @Override
    public void run() {
        try {
            Path project = Paths.get(projectPath).toAbsolutePath().normalize();

            // Determine which build file to use
            String buildFileName = kotlin ? "build.gradle.kts" : "build.gradle";
            Path buildGradlePath = project.resolve(buildFileName);

            // Auto-detect if not explicitly specified
            if (!kotlin && !Files.exists(buildGradlePath)) {
                buildGradlePath = project.resolve("build.gradle.kts");
                if (Files.exists(buildGradlePath)) {
                    kotlin = true;
                    buildFileName = "build.gradle.kts";
                }
            }

            if (!Files.exists(buildGradlePath)) {
                System.err.println(TerminalColors.error("Error",
                    "build.gradle or build.gradle.kts not found in: " + project));
                System.exit(1);
            }

            System.out.println(TerminalColors.status("Analyzing", buildFileName));

            // Parse build.gradle
            GradleParser parser = new GradleParser();
            MigrationData data = parser.parseBuildGradle(buildGradlePath);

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

                // Optionally backup/remove build.gradle
                if (!keepGradle) {
                    Path gradleBackup = project.resolve(buildFileName + ".bak");
                    Files.move(buildGradlePath, gradleBackup);
                    System.out.println(TerminalColors.dim("   Backed up " + buildFileName + " to " + buildFileName + ".bak"));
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
