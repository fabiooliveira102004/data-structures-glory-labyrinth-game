package logs;

/**
 * Stores the result of a riddle attempt.
 */
public class RiddleLogEntry {
    private String roomName;
    private int riddleId;
    private String question;
    private boolean solved;

    /**
     * Creates a new riddle log entry.
     *
     * @param roomName name of the room
     * @param riddleId identifier of the riddle
     * @param question riddle question
     * @param solved true if the riddle was solved
     */
    public RiddleLogEntry(String roomName, int riddleId, String question, boolean solved) {
        this.roomName = roomName;
        this.riddleId = riddleId;
        this.question = question;
        this.solved = solved;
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
     * @return riddle id
     */
    public int getRiddleId() {
        return riddleId;
    }

    /**
     * @param riddleId riddle id
     */
    public void setRiddleId(int riddleId) {
        this.riddleId = riddleId;
    }

    /**
     * @return riddle question
     */
    public String getQuestion() {
        return question;
    }

    /**
     * @param question riddle question
     */
    public void setQuestion(String question) {
        this.question = question;
    }

    /**
     * @return true if the riddle was solved
     */
    public boolean isSolved() {return solved; }
}
