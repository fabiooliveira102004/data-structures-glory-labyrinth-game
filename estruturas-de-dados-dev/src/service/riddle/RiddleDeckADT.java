package service.riddle;

import models.Riddles;

/**
 * Deck that manages riddles.
 */
public interface RiddleDeckADT {
    /**
     * Returns a random riddle.
     *
     * @return a riddle
     */
    Riddles addRiddle();

    /**
     * Checks if there are available riddles.
     *
     * @return true if riddles are available
     */
    boolean hasAvailableRiddles();
}
