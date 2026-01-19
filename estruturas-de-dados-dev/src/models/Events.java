package models;

import enums.EventType;

/**
 * Represents an event that affects a player.
 */
public class Events {

    private final EventType type;
    private final int value;

    /**
     * Creates a new event.
     *
     * @param type event type
     * @param value event value
     */
    public Events(EventType type, int value) {
        this.type = type;
        this.value = value;
    }

    /**
     * @return event type
     */
    public EventType getType() {
        return type;
    }

    /**
     * @return event value
     */
    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return "Events{" +
                "type=" + type +
                ", value=" + value +
                '}';
    }
}
