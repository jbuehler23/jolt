package com.jolt.commands;

import com.jolt.core.BuildEngine;
import com.jolt.core.ManifestParser;
import com.jolt.model.JoltManifest;
import picocli.CommandLine.Command;

import java.nio.file.Path;
import java.nio.file.Paths;

@Command(
    name = "clean",
    description = "Remove build artifacts"
)
public class CleanCommand implements Runnable {

    @Override
    public void run() {
        try {
            Path currentPath = Paths.get(".").toAbsolutePath().normalize();
            Path manifestPath = currentPath.resolve("Jolt.toml");

            JoltManifest manifest = ManifestParser.parse(manifestPath);

            BuildEngine engine = new BuildEngine(currentPath, manifest);
            engine.clean();

            System.out.println("    Finished cleaning");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
