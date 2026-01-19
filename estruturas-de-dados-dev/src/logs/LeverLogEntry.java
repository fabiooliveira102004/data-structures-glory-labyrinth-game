package logs;

/**
 * Stores information about a lever activation.
 */
public class LeverLogEntry {
    private String roomName;

    /**
     * Creates a new lever log entry.
     *
     * @param roomName name of the room where the lever was used
     */
    public LeverLogEntry(String roomName) {
        this.roomName = roomName;
    }

    /**
     * @return room name
     */
    public String getRoomName() {
        return roomName;
    }

    /**
     * @param roomName room name
     */
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
}