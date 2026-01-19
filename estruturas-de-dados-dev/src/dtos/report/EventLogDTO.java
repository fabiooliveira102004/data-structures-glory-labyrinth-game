package dtos.report;

import enums.EventType;

/**
 * Data Transfer Object that stores information
 * about an event triggered in a corridor.
 */
public class EventLogDTO {

    /** Name of the room where the event started. */
    private String fromRoom;

    /** Name of the room where the event ended. */
    private String toRoom;

    /** Type of the event. */
    private EventType type;

    /** Optional value associated with the event. */
    private int value;

    /**
     * Returns the starting room name.
     *
     * @return the source room
     */
    public String getFromRoom() {
        return fromRoom;
    }

    /**
     * Sets the starting room name.
     *
     * @param fromRoom the source room
     */
    public void setFromRoom(String fromRoom) {
        this.fromRoom = fromRoom;
    }

    /**
     * Returns the destination room name.
     *
     * @return the destination room
     */
    public String getToRoom() {
        return toRoom;
    }

    /**
     * Sets the destination room name.
     *
     * @param toRoom the destination room
     */
    public void setToRoom(String toRoom) {
        this.toRoom = toRoom;
    }

    /**
     * Returns the event type.
     *
     * @return the event type
     */
    public EventType getType() {
        return type;
    }

    /**
     * Sets the event type.
     *
     * @param type the event type
     */
    public void setType(EventType type) {
        this.type = type;
    }

    /**
     * Returns the event value.
     *
     * @return the event value
     */
    public int getValue() {
        return value;
    }

    /**
     * Sets the event value.
     *
     * @param value the event value
     */
    public void setValue(int value) {
        this.value = value;
    }
}