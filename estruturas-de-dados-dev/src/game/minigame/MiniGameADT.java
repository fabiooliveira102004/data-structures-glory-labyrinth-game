package game.minigame;

import game.input.PlayerInputADT;
import models.Game;
import models.Player;
import models.Room;

/**
 * Defines the contract for a mini-game in the game.
 */
public interface MiniGameADT {

    /**
     * Returns the name of the mini-game.
     *
     * @return mini-game name
     */
    String getName();

    /**
     * Executes the mini-game logic.
     *
     * @param player player who is playing the mini-game
     * @param room room where the mini-game takes place
     * @param gameState current game state
     * @param input input handler used to get player choices
     * @return true if the player wins the mini-game, false otherwise
     */
    boolean play(Player player, Room room, Game gameState, PlayerInputADT input);
}