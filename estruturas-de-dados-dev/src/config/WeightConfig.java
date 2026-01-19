package config;

import enums.DifficultType;
import enums.EventType;

/**
 * This class acts as a helper that delegates weight look up to the corresponding enum types.
 */
public final class WeightConfig {

    /**
     * Returns the weight associated with a difficulty type.
     *
     * @param type difficulty type
     * @return weight value for the given difficulty
     */
    public int of(DifficultType type) {
        return type.getWeight();
    }

    /**
     * Returns the weight associated with an event type.
     *
     * @param type event type
     * @return weight value for the given event
     */
    public int of(EventType type) {
        return type.getWeight();
    }
}