package persistence;

import model.*;
import org.json.*;
import java.awt.Point;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

//
// Reads a Cave state from a JSON file under ./data.
// No printing or keyboard input. Throws IOException on failure.
//
public final class CaveReader {
    private final String path;

    // REQUIRES: path starts with "./data/" //
    public CaveReader(String path) {
        this.path = path;
    }

    // EFFECTS: returns the source path string //
    public String getPath() {
        return path;
    }

    // EFFECTS: reads JSON from 'path' and reconstructs the entire Cave:
    //          tiles, player+lantern, inventory, torches, checkpoints, discovered, time.
    //          Throws IOException if file cannot be read.
    //
    public Cave read() throws IOException {
        JSONObject root = new JSONObject(Files.readString(Path.of(path)));

        TileKind[][] tiles = parseTiles(root);
        Inventory inv = parseInventory(root.getJSONObject("inventory"));
        Player player = parsePlayer(root.getJSONObject("player"), inv);

        Cave cave = new Cave(tiles, player);
        loadTorches(root.optJSONArray("torches"), cave);
        loadCheckpoints(root.optJSONArray("checkpoints"), cave);
        loadDiscovered(root.optJSONArray("discovered"), cave);
        setTime(root, cave);
        return cave;
    }

    // ---------- helpers (each well under 25 lines) ----------

    /// EFFECTS: builds the tile array from root["tiles"] //
    private TileKind[][] parseTiles(JSONObject root) {
        int h = root.getInt("height");
        int w = root.getInt("width");
        JSONArray rows = root.getJSONArray("tiles");

        TileKind[][] tiles = new TileKind[h][w];
        for (int y = 0; y < h; y++) {
            String row = rows.getString(y);
            for (int x = 0; x < w; x++) {
                tiles[y][x] = (row.charAt(x) == 'W') ? TileKind.WALL : TileKind.FLOOR;
            }
        }
        return tiles;
    }

    /// EFFECTS: builds an Inventory from {"fuel","torches"} //
    private Inventory parseInventory(JSONObject invJson) {
        Inventory inv = new Inventory();
        inv.addFuel(invJson.getInt("fuel"));
        inv.addTorch(invJson.getInt("torches"));
        return inv;
    }

    /// EFFECTS: builds Player (with lantern) from playerJson; does not touch Cave //
    private Player parsePlayer(JSONObject playerJson, Inventory inv) {
        Point pos = parsePoint(playerJson.getJSONObject("pos"));

        JSONObject lanternJson = playerJson.getJSONObject("lantern");
        LightSource lantern = new LightSource(
                true,                          // isLantern
                null,                          // position ignored
                lanternJson.getInt("max"),
                lanternJson.getInt("intensity"),
                lanternJson.getInt("decay"),
                lanternJson.getBoolean("lit")
        );
        return new Player(pos, lantern, inv);
    }

    /// MODIFIES: cave; EFFECTS: adds torches via raw path (no inventory use) //
    private void loadTorches(JSONArray torchesArr, Cave cave) {
        if (torchesArr == null) {
            return;
        }
        for (int i = 0; i < torchesArr.length(); i++) {
            JSONObject torchJson = torchesArr.getJSONObject(i);
            Point tpos = parsePoint(torchJson.getJSONObject("pos"));
            LightSource torch = new LightSource(
                    false, tpos,
                    torchJson.getInt("max"),
                    torchJson.getInt("intensity"),
                    torchJson.getInt("decay"),
                    torchJson.getBoolean("lit")
            );
            CaveLoadSupport.addTorchRaw(cave, torch);
        }
    }

    /// MODIFIES: cave; EFFECTS: adds checkpoints via raw path (bypass rules) //
    private void loadCheckpoints(JSONArray cps, Cave cave) {
        if (cps == null) {
            return;
        }
        for (int i = 0; i < cps.length(); i++) {
            JSONObject cpJson = cps.getJSONObject(i);
            String name = cpJson.getString("name");
            Point cpPos = parsePoint(cpJson.getJSONObject("pos"));
            long tick = cpJson.getLong("tick");
            CaveLoadSupport.addCheckpointRaw(cave, new Checkpoint(name, cpPos, tick));
        }
    }

    /// MODIFIES: cave; EFFECTS: adds discovered points via raw path //
    private void loadDiscovered(JSONArray arr, Cave cave) {
        if (arr == null) {
            return;
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject pt = arr.getJSONObject(i);
            CaveLoadSupport.addDiscoveredRaw(
                    cave, new Point(pt.getInt("x"), pt.getInt("y")));
        }
    }

    /// MODIFIES: cave; EFFECTS: sets time directly (no ticking) //
    private void setTime(JSONObject root, Cave cave) {
        long t = root.getLong("time");
        CaveLoadSupport.setTimeRaw(cave, t);
    }

    /// EFFECTS: helper to read a Point {x,y} //
    private static Point parsePoint(JSONObject p) {
        return new Point(p.getInt("x"), p.getInt("y"));
    }
}
