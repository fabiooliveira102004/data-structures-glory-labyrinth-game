package dtos.report;

/**
 * Data Transfer Object that stores the game report
 * for a single player.
 */
public class PlayerReportDTO {

    /** Player name. */
    private String name;

    /** Number of lives remaining at the end of the game. */
    private int livesRemaining;

    /** Path followed by the player (room names). */
    private String[] path;

    /** Events triggered by the player. */
    private EventLogDTO[] events;

    /** Riddles attempted by the player. */
    private RiddleLogDTO[] riddles;

    /** Mini-games played by the player. */
    private MiniGameLogDTO[] miniGames;

    /** Levers activated by the player. */
    private LeverLogDTO[] levers;

    /**
     * Returns the player name.
     *
     * @return the player name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the player name.
     *
     * @param name the player name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the remaining lives.
     *
     * @return remaining lives
     */
    public int getLivesRemaining() {
        return livesRemaining;
    }

    /**
     * Sets the remaining lives.
     *
     * @param livesRemaining remaining lives
     */
    public void setLivesRemaining(int livesRemaining) {
        this.livesRemaining = livesRemaining;
    }

    /**
     * Returns the player path.
     *
     * @return path of room names
     */
    public String[] getPath() {
        return path;
    }

    /**
     * Sets the player path.
     *
     * @param path path of room names
     */
    public void setPath(String[] path) {
        this.path = path;
    }

    /**
     * Returns the event logs.
     *
     * @return event logs
     */
    public EventLogDTO[] getEvents() {
        return events;
    }

    /**
     * Sets the event logs.
     *
     * @param events event logs
     */
    public void setEvents(EventLogDTO[] events) {
        this.events = events;
    }

    /**
     * Returns the riddle logs.
     *
     * @return riddle logs
     */
    public RiddleLogDTO[] getRiddles() {
        return riddles;
    }

    /**
     * Sets the riddle logs.
     *
     * @param riddles riddle logs
     */
    public void setRiddles(RiddleLogDTO[] riddles) {
        this.riddles = riddles;
    }

    /**
     * Returns the mini-game logs.
     *
     * @return mini-game logs
     */
    public MiniGameLogDTO[] getMiniGames() {
        return miniGames;
    }

    /**
     * Sets the mini-game logs.
     *
     * @param miniGames mini-game logs
     */
    public void setMiniGames(MiniGameLogDTO[] miniGames) {
        this.miniGames = miniGames;
    }

    /**
     * Returns the lever logs.
     *
     * @return lever logs
     */
    public LeverLogDTO[] getLevers() {
        return levers;
    }

    /**
     * Sets the lever logs.
     *
     * @param levers lever logs
     */
    public void setLevers(LeverLogDTO[] levers) {
        this.levers = levers;
    }
}