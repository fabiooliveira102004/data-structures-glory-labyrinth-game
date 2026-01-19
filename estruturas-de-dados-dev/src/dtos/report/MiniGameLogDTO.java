package dtos.report;

/**
 * Data Transfer Object that stores information
 * about a mini-game result.
 */
public class MiniGameLogDTO {

    /** Name of the room where the mini-game was played. */
    private String roomName;

    /** Name of the mini-game. */
    private String miniGameName;

    /** Indicates if the mini-game was won or not. */
    private boolean won;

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

    /**
     * Returns the mini-game name.
     *
     * @return the mini-game name
     */
    public String getMiniGameName() {
        return miniGameName;
    }

    /**
     * Sets the mini-game name.
     *
     * @param miniGameName the mini-game name
     */
    public void setMiniGameName(String miniGameName) {
        this.miniGameName = miniGameName;
    }

    /**
     * Returns whether the mini-game was won.
     *
     * @return true if won, false otherwise
     */
    public boolean isWon() {
        return won;
    }

    /**
     * Sets the mini-game result.
     *
     * @param won true if won, false otherwise
     */
    public void setWon(boolean won) {
        this.won = won;
    }
}