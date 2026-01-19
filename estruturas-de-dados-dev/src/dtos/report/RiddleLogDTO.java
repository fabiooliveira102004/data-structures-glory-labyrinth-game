package dtos.report;

/**
 * Data Transfer Object that stores information
 * about a riddle attempt.
 */
public class RiddleLogDTO {

    /** Name of the room where the riddle was found. */
    private String roomName;

    /** Riddle question text. */
    private String question;

    /** Indicates if the riddle was solved or not. */
    private boolean solved;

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
     * Returns the riddle question.
     *
     * @return the question
     */
    public String getQuestion() {
        return question;
    }

    /**
     * Sets the riddle question.
     *
     * @param question the question
     */
    public void setQuestion(String question) {
        this.question = question;
    }

    /**
     * Returns whether the riddle was solved.
     *
     * @return true if solved, false otherwise
     */
    public boolean isSolved() {
        return solved;
    }

    /**
     * Sets the riddle result.
     *
     * @param solved true if solved, false otherwise
     */
    public void setSolved(boolean solved) {
        this.solved = solved;
    }
}