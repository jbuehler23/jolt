import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.Map;

public class JsonProcessor {
    public static void main(String[] args) {
        System.out.println("JSON Processing Example with Jolt!");
        System.out.println("Using Gson library from Maven Central\n");

        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // Create a sample object
        var person = Map.of(
            "name", "John Doe",
            "age", 30,
            "city", "San Francisco",
            "languages", new String[]{"Java", "Rust", "Python"}
        );

        // Convert to JSON
        String json = gson.toJson(person);
        System.out.println("Serialized to JSON:");
        System.out.println(json);

        // Parse back
        System.out.println("\nParsed back:");
        var parsed = gson.fromJson(json, Map.class);
        parsed.forEach((key, value) ->
            System.out.println("  " + key + ": " + value)
        );

        System.out.println("\n✓ Dependency management works!");
    }
}
