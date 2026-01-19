package logs;

import enums.EventType;

/**
 * Stores information about an event triggered on a corridor.
 */
public class EventLogEntry {
    private String fromRoom;
    private String toRoom;
    private EventType type;
    private int value;

    /**
     * Creates a new event log entry.
     *
     * @param fromRoom name of the room where the event started
     * @param toRoom name of the destination room
     * @param type type of the event
     * @param value value associated with the event
     */
    public EventLogEntry(String fromRoom, String toRoom, EventType type, int value) {
        this.fromRoom = fromRoom;
        this.toRoom = toRoom;
        this.type = type;
        this.value = value;
    }

    /**
     * @return name of the origin room
     */
    public String getFromRoom() {
        return fromRoom;
    }

    /**
     * @param fromRoom name of the origin room
     */
    public void setFromRoom(String fromRoom) {
        this.fromRoom = fromRoom;
    }

    /**
     * @return name of the destination room
     */
    public String getToRoom() {
        return toRoom;
    }

    /**
     * @param toRoom name of the destination room
     */
    public void setToRoom(String toRoom) {
        this.toRoom = toRoom;
    }

    /**
     * @return event type
     */
    public EventType getType() {
        return type;
    }

    /**
     * @param type event type
     */
    public void setType(EventType type) {
        this.type = type;
    }

    /**
     * @return event value
     */
    public int getValue() {
        return value;
    }

    /**
     * @param value event value
     */
    public void setValue(int value) {
        this.value = value;
    }
}