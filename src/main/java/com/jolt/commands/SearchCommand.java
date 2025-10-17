package com.jolt.commands;

import com.jolt.core.DependencyResolver;
import com.jolt.model.Dependency;
import com.jolt.util.TerminalColors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.List;

@Command(
    name = "search",
    description = "Search for packages in Maven Central"
)
public class SearchCommand implements Runnable {

    @Parameters(index = "0", description = "Search query")
    private String query;

    @Option(names = {"-l", "--limit"}, description = "Maximum number of results to show (default: 10)")
    private int limit = 10;

    @Override
    public void run() {
        try {
            System.out.println(TerminalColors.status("Searching", "Maven Central for '" + query + "'"));
            System.out.println();

            DependencyResolver resolver = new DependencyResolver();
            List<Dependency> results = resolver.search(query);

            if (results.isEmpty()) {
                System.out.println(TerminalColors.dim("No results found"));
                return;
            }

            int count = Math.min(results.size(), limit);
            for (int i = 0; i < count; i++) {
                Dependency dep = results.get(i);
                printResult(dep, i + 1);
            }

            if (results.size() > limit) {
                System.out.println();
                System.out.println(TerminalColors.dim(
                    "... and " + (results.size() - limit) + " more results (use --limit to show more)"));
            }

            System.out.println();
            System.out.println(TerminalColors.dim("To add a dependency, use: ") +
                TerminalColors.bold("jolt add <group>:<artifact>"));

        } catch (Exception e) {
            System.err.println(TerminalColors.error("Error", e.getMessage()));
            System.exit(1);
        }
    }

    private void printResult(Dependency dep, int index) {
        System.out.println(TerminalColors.brightGreen(String.format("[%d]", index)) + " " +
            TerminalColors.cyan(dep.getGroupId() + ":" + dep.getArtifactId()));
        System.out.println("    " + TerminalColors.dim("Latest version: ") +
            TerminalColors.green("v" + dep.getVersion()));
        System.out.println();
    }
}
