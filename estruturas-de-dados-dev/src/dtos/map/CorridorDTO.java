package dtos.map;

/**
 * Data Transfer Object that represents a corridor connection between two rooms.
 */
public class CorridorDTO {

    /** Name of the source room. */
    private String from;

    /** Name of the destination room. */
    private String to;

    /**
     * Returns the source room name.
     *
     * @return the source room
     */
    public String getFrom() {
        return from;
    }

    /**
     * Sets the source room name.
     *
     * @param from the source room
     */
    public void setFrom(String from) {
        this.from = from;
    }

    /**
     * Returns the destination room name.
     *
     * @return the destination room
     */
    public String getTo() {
        return to;
    }

    /**
     * Sets the destination room name.
     *
     * @param to the destination room
     */
    public void setTo(String to) {
        this.to = to;
    }
}