package dtos.report;

/**
 * Data Transfer Object that represents the final game report.
 */
public class GameReportDTO {

    /** Name of the room that contains the treasure. */
    private String treasureRoom;

    /** Name of the winning player. */
    private String winner;

    /** List of player reports. */
    private PlayerReportDTO[] players;

    /**
     * Returns the treasure room name.
     *
     * @return the treasure room
     */
    public String getTreasureRoom() {
        return treasureRoom;
    }

    /**
     * Sets the treasure room name.
     *
     * @param treasureRoom the treasure room
     */
    public void setTreasureRoom(String treasureRoom) {
        this.treasureRoom = treasureRoom;
    }

    /**
     * Returns the winner name.
     *
     * @return the winner
     */
    public String getWinner() {
        return winner;
    }

    /**
     * Sets the winner name.
     *
     * @param winner the winner
     */
    public void setWinner(String winner) {
        this.winner = winner;
    }

    /**
     * Returns the list of player reports.
     *
     * @return the players report list
     */
    public PlayerReportDTO[] getPlayers() {
        return players;
    }

    /**
     * Sets the list of player reports.
     *
     * @param players the players report list
     */
    public void setPlayers(PlayerReportDTO[] players) {
        this.players = players;
    }
}