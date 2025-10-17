package com.jolt.util;

/**
 * ANSI color codes for terminal output
 */
public class TerminalColors {

    // Colors
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    // Bright colors
    public static final String BRIGHT_BLACK = "\u001B[90m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_MAGENTA = "\u001B[95m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // Styles
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";
    public static final String ITALIC = "\u001B[3m";
    public static final String UNDERLINE = "\u001B[4m";

    private static boolean colorsEnabled = true;

    static {
        // Disable colors on Windows unless ANSICON or ConEmu is present
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            String ansicon = System.getenv("ANSICON");
            String term = System.getenv("TERM");
            colorsEnabled = ansicon != null || (term != null && !term.equals("dumb"));
        }

        // Check for NO_COLOR environment variable
        if (System.getenv("NO_COLOR") != null) {
            colorsEnabled = false;
        }
    }

    /**
     * Wrap text with color codes
     */
    public static String color(String text, String color) {
        if (!colorsEnabled) {
            return text;
        }
        return color + text + RESET;
    }

    public static String green(String text) {
        return color(text, GREEN);
    }

    public static String brightGreen(String text) {
        return color(text, BRIGHT_GREEN);
    }

    public static String red(String text) {
        return color(text, RED);
    }

    public static String brightRed(String text) {
        return color(text, BRIGHT_RED);
    }

    public static String yellow(String text) {
        return color(text, YELLOW);
    }

    public static String brightYellow(String text) {
        return color(text, BRIGHT_YELLOW);
    }

    public static String cyan(String text) {
        return color(text, CYAN);
    }

    public static String brightCyan(String text) {
        return color(text, BRIGHT_CYAN);
    }

    public static String bold(String text) {
        return color(text, BOLD);
    }

    public static String dim(String text) {
        return color(text, DIM);
    }

    /**
     * Cargo-style status messages
     */
    public static String status(String label, String message) {
        return brightGreen(String.format("%12s", label)) + " " + message;
    }

    public static String error(String label, String message) {
        return brightRed(String.format("%12s", label)) + " " + message;
    }

    public static String warning(String label, String message) {
        return brightYellow(String.format("%12s", label)) + " " + message;
    }

    /**
     * Enable or disable colors programmatically
     */
    public static void setColorsEnabled(boolean enabled) {
        colorsEnabled = enabled;
    }

    public static boolean areColorsEnabled() {
        return colorsEnabled;
    }
}
