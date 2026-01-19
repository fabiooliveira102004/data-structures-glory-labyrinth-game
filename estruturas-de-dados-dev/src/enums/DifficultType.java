package enums;

/**
 * Difficulty level of a riddle, with an associated weight.
 */
public enum DifficultType {

    EASY(1),
    MEDIUM(3),
    HARD(5);

    private final int weight;

    DifficultType(int weight) {
        this.weight = weight;
    }

    /**
     * Returns the weight for this difficulty.
     *
     * @return difficulty weight
     */
    public int getWeight() {
        return weight;
    }
}