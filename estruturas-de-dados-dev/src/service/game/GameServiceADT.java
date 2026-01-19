package service.game;

import collections.lists.adt.UnorderedListADT;
import models.Corridor;
import models.Game;
import models.Player;
import models.Room;

/**
 * Service with core game logic operations.
 */
public interface GameServiceADT {
    /**
     * Initializes players and assigns starting rooms.
     *
     * @param gameState current game state
     * @param players list of players
     */
    void initializePlayers(Game gameState, UnorderedListADT<Player> players);

    /**
     * Prints a debug view of the labyrinth.
     *
     * @param gameState current game state
     */
    void printDebugMap(Game gameState);

    /**
     * Returns all corridors connected to a room.
     *
     * @param gameState current game state
     * @param currentRoom room to check
     * @return list of adjacent corridors
     */
    UnorderedListADT<Corridor> getCorridorsFrom(Game gameState, Room currentRoom);

    /**
     * Returns unlocked corridors connected to a room.
     *
     * @param gameState current game state
     * @param currentRoom room to check
     * @return list of available corridors
     */
    UnorderedListADT<Corridor> getAvailableCorridorsFrom(Game gameState, Room currentRoom);

    /**
     * Gets the destination room for a corridor.
     *
     * @param currentRoom current room
     * @param corridor selected corridor
     * @return destination room or null if invalid
     */
    Room getDestinationRoomForCorridor(Room currentRoom, Corridor corridor);

    /**
     * Activates a lever in a room.
     *
     * @param gameState current game state
     * @param room room with the lever
     * @return true if the lever was activated
     */
    boolean activateLever(Game gameState, Room room);

}
