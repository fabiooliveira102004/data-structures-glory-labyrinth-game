package dtos.report;

/**
 * Data Transfer Object that stores information
 * about a lever activation.
 */
public class LeverLogDTO {

    /** Name of the room where the lever was used. */
    private String roomName;

    /**
     * Returns the room name.
     *
     * @return the room name
     */
    public String getRoomName() {
        return roomName;
    }

    /**
     * Sets the room name.
     *
     * @param roomName the room name
     */
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
}