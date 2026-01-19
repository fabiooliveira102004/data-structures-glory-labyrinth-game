package models;

import collections.lists.adt.UnorderedListADT;
import enums.DifficultType;

/**
 * Represents a riddle with multiple options.
 */
public class Riddles {
    private int id;
    private String question;
    private UnorderedListADT<String> options;
    private int correctIndex;
    private DifficultType difficult;

    /**
     * Creates a new riddle.
     *
     * @param id riddle identifier
     * @param question riddle question
     * @param options possible answers
     * @param correctIndex index of the correct answer
     * @param difficult riddle difficulty
     */
    public Riddles(int id, String question, UnorderedListADT<String> options, int correctIndex, DifficultType difficult) {
        this.id = id;
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
        this.difficult = difficult;
    }

    /**
     * @return riddle id
     */
    public int getId() {
        return id;
    }

    /**
     * @param id riddle id
     */
    public void setId(int id) {
        this.id = id;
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
     * @return list of answer options
     */
    public UnorderedListADT<String> getOptions() {
        return options;
    }

    /**
     * @param options list of answer options
     */
    public void setOptions(UnorderedListADT<String> options) {
        this.options = options;
    }

    /**
     * @return index of the correct answer
     */
    public int getCorrectIndex() {
        return correctIndex;
    }

    /**
     * @param correctIndex index of the correct answer
     */
    public void setCorrectIndex(int correctIndex) {
        this.correctIndex = correctIndex;
    }

    /**
     * @return riddle difficulty
     */
    public DifficultType getDifficult() {
        return difficult;
    }

    /**
     * @param difficult riddle difficulty
     */
    public void setDificult(DifficultType difficult) {
        this.difficult = difficult;
    }

    @Override
    public String toString() {
        return "Riddles{" +
                "id=" + id +
                ", question='" + question + '\'' +
                ", options=" + options +
                ", correctIndex=" + correctIndex +
                ", difficult=" + difficult +
                '}';
    }
}
