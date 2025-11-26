package model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

// A log of events. Uses Singleton so all model code logs to the same place.

 public class EventLog implements Iterable<Event> {
    private static EventLog theLog;
    private final Collection<Event> events;

    // EFFECTS: constructs empty log (private: Singleton)
    private EventLog() {
        events = new ArrayList<>();
    }

    // EFFECTS: returns the single global EventLog instance
    public static EventLog getInstance() {
        if (theLog == null) {
            theLog = new EventLog();
        }
        return theLog;
    }

    // MODIFIES: this
    // EFFECTS: adds an event to the log
    public void logEvent(Event e) {
        events.add(e);
    }

    // MODIFIES: this
    // EFFECTS: clears the log
    public void clear() {
        events.clear();
    }

    // EFFECTS: iterator over events in insertion order
    @Override
    public Iterator<Event> iterator() {
        return events.iterator();
    }
}
