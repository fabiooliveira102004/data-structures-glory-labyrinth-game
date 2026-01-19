package logs;

/**
 * Stores the result of a mini-game played by a player.
 */
public class MiniGameLogEntry {
    private String roomName;
    private String miniGameName;
    private boolean won;

    /**
     * Creates a new mini-game log entry.
     *
     * @param roomName name of the room
     * @param miniGameName name of the mini-game
     * @param won true if the player won the mini-game
     */
    public MiniGameLogEntry(String roomName, String miniGameName, boolean won) {
        this.roomName = roomName;
        this.miniGameName = miniGameName;
        this.won = won;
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

    /**
     * @return mini-game name
     */
    public String getMiniGameName() {
        return miniGameName;
    }

    /**
     * @param miniGameName mini-game name
     */
    public void setMiniGameName(String miniGameName) {
        this.miniGameName = miniGameName;
    }

    /**
     * @return true if the mini-game was won
     */
    public boolean isWon() {
        return won;
    }

    /**
     * @param won true if the mini-game was won
     */
    public void setWon(boolean won) {
        this.won = won;
    }
}
