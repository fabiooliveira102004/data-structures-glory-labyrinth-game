package models;

import collections.lists.adt.UnorderedListADT;
import collections.queues.adt.QueueADT;
import game.input.PlayerInputADT;
import helpers.network.HelperNetworkADT;

/**
 * Represents the current game state and its main data.
 */
public class Game {
    private HelperNetworkADT<Room> network;
    private UnorderedListADT<Room> rooms;
    private UnorderedListADT<Corridor> corridors;
    private QueueADT<Player> turnOrder;
    private UnorderedListADT<Player> players;
    private boolean automaticMode;
    private Room treasureRoom;
    private PlayerInputADT playerInput;

    /**
     * Creates a new game instance.
     *
     * @param network game graph with rooms and connections
     * @param rooms list of all rooms
     * @param corridors list of all corridors
     * @param turnOrder queue that controls player turns
     * @param automaticMode true if the game runs in automatic mode
     * @param treasureRoom room that contains the treasure
     * @param players list of players in the game
     */
    public Game(HelperNetworkADT<Room> network, UnorderedListADT<Room> rooms, UnorderedListADT<Corridor> corridors, QueueADT<Player> turnOrder, boolean automaticMode, Room treasureRoom, UnorderedListADT<Player> players) {
        this.network = network;
        this.rooms = rooms;
        this.corridors = corridors;
        this.turnOrder = turnOrder;
        this.automaticMode = automaticMode;
        this.treasureRoom = treasureRoom;
        this.players = players;
    }

    /**
     * @return game network
     */
    public HelperNetworkADT<Room> getNetwork() {
        return network;
    }

    /**
     * @param network game network
     */
    public void setNetwork(HelperNetworkADT<Room> network) {
        this.network = network;
    }

    /**
     * @return list of rooms
     */
    public UnorderedListADT<Room> getRooms() {
        return rooms;
    }

    /**
     * @param rooms list of rooms
     */
    public void setRooms(UnorderedListADT<Room> rooms) {
        this.rooms = rooms;
    }

    /**
     * @return list of corridors
     */
    public UnorderedListADT<Corridor> getCorridors() {
        return corridors;
    }

    /**
     * @param corridors list of corridors
     */
    public void setCorridors(UnorderedListADT<Corridor> corridors) {
        this.corridors = corridors;
    }

    /**
     * @return turn order queue
     */
    public QueueADT<Player> getTurnOrder() {
        return turnOrder;
    }

    /**
     * @param turnOrder turn order queue
     */
    public void setTurnOrder(QueueADT<Player> turnOrder) {
        this.turnOrder = turnOrder;
    }

    /**
     * @return true if the game is in automatic mode
     */
    public boolean isAutomaticMode() {
        return automaticMode;
    }

    /**
     * @param automaticMode true to enable automatic mode
     */
    public void setAutomaticMode(boolean automaticMode) {
        this.automaticMode = automaticMode;
    }

    /**
     * @return treasure room
     */
    public Room getTreasureRoom() {
        return treasureRoom;
    }

    /**
     * @param treasureRoom treasure room
     */
    public void setTreasureRoom(Room treasureRoom) {
        this.treasureRoom = treasureRoom;
    }

    /**
     * @return list of players
     */
    public UnorderedListADT<Player> getPlayers() {
        return players;
    }

    /**
     * @param players list of players
     */
    public void setPlayers(UnorderedListADT<Player> players) {
        this.players = players;
    }

    /**
     * @return player input handler
     */
    public PlayerInputADT getPlayerInput() {
        return playerInput;
    }

    /**
     * @param playerInput player input handler
     */
    public void setPlayerInput(PlayerInputADT playerInput) {
        this.playerInput = playerInput;
    }

    @Override
    public String toString() {
        return "GameState{" +
                "network=" + network +
                ", rooms=" + rooms +
                ", corridors=" + corridors +
                ", turnOrder=" + turnOrder +
                ", automaticMode=" + automaticMode +
                ", treasureRoom=" + treasureRoom +
                '}';
    }
}
