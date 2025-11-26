package model;

import java.util.Calendar;
import java.util.Date;

// Represents a single event in the application (timestamp + description).

public class Event {
    private final Date dateLogged;
    private final String description;

    // REQUIRES: description != null
    // EFFECTS:  creates an event with current timestamp and given description
    public Event(String description) {
        this.dateLogged = Calendar.getInstance().getTime();
        this.description = description;
    }

    // EFFECTS: returns timestamp of the event
    public Date getDate() {
        return new Date(dateLogged.getTime());
    }

    // EFFECTS: returns the event description
    public String getDescription() {
        return description;
    }

    // EFFECTS: events print as "date\n\tdescription"
    @Override
    public String toString() {
        return getDate().toString() + "\n\t" + getDescription();
    }
}
