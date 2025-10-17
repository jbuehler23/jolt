package com.jolt.commands;

import com.jolt.commands.migrate.MigrateGradleCommand;
import com.jolt.commands.migrate.MigrateMavenCommand;
import picocli.CommandLine.Command;

/**
 * Parent command for migration subcommands
 */
@Command(
    name = "migrate",
    description = "Migrate existing Maven or Gradle projects to Jolt",
    subcommands = {
        MigrateMavenCommand.class,
        MigrateGradleCommand.class
    }
)
public class MigrateCommand implements Runnable {

    @Override
    public void run() {
        // Show help when no subcommand is provided
        System.out.println("Usage: jolt migrate <subcommand>");
        System.out.println();
        System.out.println("Available subcommands:");
        System.out.println("  maven    Migrate from Maven (pom.xml) to Jolt");
        System.out.println("  gradle   Migrate from Gradle (build.gradle) to Jolt");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  jolt migrate maven              # Migrate Maven project in current directory");
        System.out.println("  jolt migrate maven --dry-run    # Preview migration without creating files");
        System.out.println("  jolt migrate gradle             # Migrate Gradle project in current directory");
        System.out.println();
        System.out.println("For more information, use: jolt migrate <subcommand> --help");
    }
}
