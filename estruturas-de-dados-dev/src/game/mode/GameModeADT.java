package game.mode;

import models.Game;

/**
 * Defines a game mode that can start a game.
 */
public interface GameModeADT {

    /**
     * Starts the game using a specific mode.
     *
     * @param gameState initial game state
     */
    void start(Game gameState);
}
