package persistence;

import org.json.JSONObject;

/** An object that knows how to represent itself as JSON. */
public interface Writable {
    /** EFFECTS: returns this object as a JSONObject */
    JSONObject toJson();
}
