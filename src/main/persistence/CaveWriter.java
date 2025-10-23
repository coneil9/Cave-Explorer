package persistence;

import model.Cave;
import org.json.JSONObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Writes a Cave state to a JSON file under ./data.
 */
public final class CaveWriter {
    private final String path;

    /** REQUIRES: path starts with "./data/" */
    public CaveWriter(String path) {
        this.path = path; 
    }

    /** EFFECTS: returns the target path string */
    public String getPath() { 
        return path; 
    }

    /**
     * REQUIRES: cave != null
     * MODIFIES: filesystem
     * EFFECTS: serializes cave to JSON and writes it to 'path', overwriting if it exists
     */
    public void write(Cave cave) throws IOException {
        JSONObject json = cave.toJson();
        Files.createDirectories(Path.of("./data"));
        Files.writeString(Path.of(path), json.toString(2)); // pretty print
    }
}
