package game.input;

import collections.lists.adt.UnorderedListADT;
import models.*;

/**
 * Defines how player decisions are made during the game.
 * Can be implemented for manual or automatic input.
 */
public interface PlayerInputADT {

    /**
     * Chooses a corridor to move through from the current room.
     *
     * @param player player who is making the choice
     * @param currentRoom room where the player is currently located
     * @param adjacentCorridors available corridors from the current room
     * @param gameState current game state
     * @return the chosen corridor
     */
    Corridor chooseCorridor(Player player, Room currentRoom, UnorderedListADT<Corridor> adjacentCorridors, Game gameState);

    /**
     * Chooses one lever in a room with levers.
     *
     * @param player player who is choosing the lever
     * @param fromRoom room the player is coming from
     * @param leverRoom room that contains the levers
     * @param leverCount number of available levers
     * @param gameState current game state
     * @return chosen lever index
     */
    int chooseLever(Player player, Room fromRoom, Room leverRoom, int leverCount, Game gameState);

    /**
     * Answers a riddle by choosing one of its options.
     *
     * @param player player who is answering the riddle
     * @param room room where the riddle is located
     * @param riddle riddle to be answered
     * @param gameState current game state
     * @return chosen option index
     */
    int answerRiddle(Player player, Room room, Riddles riddle, Game gameState);

    /**
     * Chooses an option for the Rock-Paper-Scissors mini-game.
     *
     * @param player player who is playing
     * @param room room where the mini-game is played
     * @return chosen option (1=ROCK, 2=PAPER, 3=SCISSORS)
     */
    int chooseRpsOption(Player player, Room room);

    /**
     * Chooses a player to swap positions with.
     *
     * @param currentPlayer player who triggered the swap
     * @param candidatesToSwap list of players that can be selected
     * @param gameState current game state
     * @return the chosen player, or null if no player is selected
     */
    Player choosePlayerToSwap (Player currentPlayer, UnorderedListADT<Player> candidatesToSwap, Game gameState);
}
