package com.jolt.migration;

import com.jolt.util.TerminalColors;

/**
 * Prints migration report to console
 */
public class MigrationReport {

    public static void printReport(MigrationData data, boolean success) {
        System.out.println();
        System.out.println(TerminalColors.bold("Migration Summary"));
        System.out.println(TerminalColors.dim("─".repeat(50)));

        // Project info
        System.out.println(TerminalColors.brightGreen("✓") + " Project: " +
            TerminalColors.bold(data.getName()) + " v" + data.getVersion());

        // Dependencies
        int depCount = data.getDependencies().size();
        int testDepCount = data.getTestDependencies().size();

        if (depCount > 0) {
            System.out.println(TerminalColors.brightGreen("✓") + " " + depCount + " dependencies");
        }
        if (testDepCount > 0) {
            System.out.println(TerminalColors.brightGreen("✓") + " " + testDepCount + " test dependencies");
        }

        // Build configuration
        if (data.getJavaVersion() != 21) {
            System.out.println(TerminalColors.brightGreen("✓") + " Java version: " + data.getJavaVersion());
        }

        if (!data.getCompilerArgs().isEmpty()) {
            System.out.println(TerminalColors.brightGreen("✓") + " " +
                data.getCompilerArgs().size() + " compiler args");
        }

        if (!data.getAnnotationProcessors().isEmpty()) {
            System.out.println(TerminalColors.brightGreen("✓") + " " +
                data.getAnnotationProcessors().size() + " annotation processors");
        }

        // Workspace
        if (data.isWorkspace()) {
            System.out.println(TerminalColors.brightGreen("✓") + " Workspace with " +
                data.getWorkspaceMembers().size() + " members");
        }

        // Notes
        if (!data.getNotes().isEmpty()) {
            System.out.println();
            for (String note : data.getNotes()) {
                System.out.println(TerminalColors.cyan("ℹ") + " " + note);
            }
        }

        // Warnings
        if (!data.getWarnings().isEmpty()) {
            System.out.println();
            for (String warning : data.getWarnings()) {
                System.out.println(TerminalColors.yellow("⚠") + " " + warning);
            }
        }

        // Final status
        System.out.println();
        if (success) {
            System.out.println(TerminalColors.brightGreen("✓ Migration complete!"));
            System.out.println();
            System.out.println("Next steps:");
            System.out.println("  " + TerminalColors.cyan("jolt build"));
            System.out.println("  " + TerminalColors.cyan("jolt test"));
            if (data.getMainClass() != null) {
                System.out.println("  " + TerminalColors.cyan("jolt run"));
            }
        } else {
            System.out.println(TerminalColors.red("✗ Migration failed"));
        }
    }

    public static void printDryRunReport(MigrationData data, String tomlContent) {
        System.out.println();
        System.out.println(TerminalColors.bold("Dry Run - Preview of Jolt.toml"));
        System.out.println(TerminalColors.dim("─".repeat(50)));
        System.out.println();
        System.out.println(tomlContent);
        System.out.println(TerminalColors.dim("─".repeat(50)));

        printReport(data, true);

        System.out.println();
        System.out.println(TerminalColors.yellow("No files were modified (dry-run mode)"));
        System.out.println("Run without --dry-run to perform migration");
    }
}
