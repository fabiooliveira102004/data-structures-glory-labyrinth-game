package enums;

/**
 * Event that can happen in a corridor, with an associated weight.
 */
public enum EventType {

    EXTRA_TURN(0),
    SWITCH_POSITION_WITH_PLAYER(1),
    MOVE_BACK(3),
    SWAP_POSITIONS(2),
    BLOCK(4);

    private final int weight;

    EventType(int weight) {
        this.weight = weight;
    }

    /**
     * Returns the weight for this event.
     *
     * @return event weight
     */
    public int getWeight() {
        return weight;
    }
}