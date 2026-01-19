package dtos.riddle;

import enums.DifficultType;

/**
 * Data Transfer Object that represents a riddle.
 */
public class RiddleDTO {

    /** Riddle identifier. */
    private int id;

    /** Riddle question text. */
    private String question;

    /** List of possible answers. */
    private String[] options;

    /** Index of the correct answer. */
    private int correctIndex;

    /** Difficulty level of the riddle. */
    private DifficultType difficult;

    /**
     * Returns the riddle id.
     *
     * @return the riddle id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the riddle id.
     *
     * @param id the riddle id
     */
    public void setId(int id) {
        this.id = id;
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
     * Returns the answer options.
     *
     * @return answer options
     */
    public String[] getOptions() {
        return options;
    }

    /**
     * Sets the answer options.
     *
     * @param options answer options
     */
    public void setOptions(String[] options) {
        this.options = options;
    }

    /**
     * Returns the correct answer index.
     *
     * @return correct answer index
     */
    public int getCorrectIndex() {
        return correctIndex;
    }

    /**
     * Sets the correct answer index.
     *
     * @param correctIndex correct answer index
     */
    public void setCorrectIndex(int correctIndex) {
        this.correctIndex = correctIndex;
    }

    /**
     * Returns the riddle difficulty.
     *
     * @return difficulty level
     */
    public DifficultType getDifficult() {
        return difficult;
    }

    /**
     * Sets the riddle difficulty.
     *
     * @param difficult difficulty level
     */
    public void setDifficult(DifficultType difficult) {
        this.difficult = difficult;
    }
}