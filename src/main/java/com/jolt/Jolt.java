package com.jolt;

import com.jolt.commands.*;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
    name = "jolt",
    mixinStandardHelpOptions = true,
    version = "jolt 0.2.0",
    description = "⚡ A lightning-fast, Cargo-inspired build tool and dependency manager for Java",
    subcommands = {
        NewCommand.class,
        InitCommand.class,
        BuildCommand.class,
        CheckCommand.class,
        RunCommand.class,
        TestCommand.class,
        CleanCommand.class,
        AddCommand.class,
        RemoveCommand.class,
        UpdateCommand.class,
        TreeCommand.class,
        SearchCommand.class,
        PackageCommand.class,
        NativeBuildCommand.class,
        MigrateCommand.class
    }
)
public class Jolt implements Runnable {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Jolt()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        // Show help when no command is provided
        CommandLine.usage(this, System.out);
    }
}
