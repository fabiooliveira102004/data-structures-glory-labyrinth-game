package ui.swing;

import models.Game;
import models.Player;
import models.Room;

/**
 * View interface for game events.
 */
public interface GameViewADT {
    /**
     * Called when a player moves between rooms.
     *
     * @param player player that moved
     * @param from previous room
     * @param to new room
     */
    void onPlayerMoved(Player player, Room from, Room to);

    /**
     * Called when the game starts.
     *
     * @param gameState initial game state
     */
    void onGameStarted(Game gameState);

    /**
     * Called when the game ends.
     *
     * @param player winning player
     */
     void onGameEnded(Player player);
}
