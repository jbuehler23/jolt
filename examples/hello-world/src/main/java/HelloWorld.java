public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello from Jolt!");
        System.out.println("This is a Cargo-inspired build tool for Java.");

        if (args.length > 0) {
            System.out.println("\nArguments received:");
            for (int i = 0; i < args.length; i++) {
                System.out.println("  [" + i + "] " + args[i]);
            }
        }
    }
}
