package models;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import collections.stacks.adt.StackADT;
import collections.stacks.classes.LinkedStack;
import logs.EventLogEntry;
import logs.LeverLogEntry;
import logs.MiniGameLogEntry;
import logs.RiddleLogEntry;

/**
 * Represents a player and its current game state.
 */
public class Player {
    private final String name;
    private Room currentRoom;
    private int blockedTurns; //quantos turnos fica sem jogar
    private boolean hasExtraTurn;
    private final StackADT<Room> path = new LinkedStack<>();
    private int lives = 3;
    private boolean dead;
    private final UnorderedListADT<Room> pathHistory = new ArrayUnorderedList<>();
    private final UnorderedListADT<EventLogEntry> eventHistory = new ArrayUnorderedList<>();
    private final UnorderedListADT<RiddleLogEntry> riddleHistory = new ArrayUnorderedList<>();
    private final UnorderedListADT<LeverLogEntry> leverHistory = new ArrayUnorderedList<>();
    private final UnorderedListADT<MiniGameLogEntry> miniGameHistory = new ArrayUnorderedList<>();

    /**
     * Creates a new player.
     *
     * @param name player name
     */
    public Player(String name) {
        this.name = name;
    }

    /**
     * @return player name
     */
    public String getName() {
        return name;
    }

    /**
     * @return current room of the player
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * @param room new current room
     */
    public void setCurrentRoom(Room room) {
        this.currentRoom = room;
    }

    /**
     * @return true if the player is blocked
     */
    public boolean isBlocked() {
        return blockedTurns > 0;
    }

    /**
     * Decreases the number of blocked turns.
     */
    public void decrementBlockedTurns() {
        if (blockedTurns > 0) blockedTurns--;
    }

    /**
     * Blocks the player for a number of turns.
     *
     * @param turns number of turns to block
     */
    public void blockForTurns(int turns) {
        this.blockedTurns += turns;
    }

    /**
     * @return true if the player has an extra turn
     */
    public boolean hasExtraTurn() {
        return hasExtraTurn;
    }

    /**
     * Grants an extra turn to the player.
     */
    public void grantExtraTurn() {
        this.hasExtraTurn = true;
    }

    /**
     * Removes the extra turn from the player.
     */
    public void clearExtraTurn() {
        this.hasExtraTurn = false;
    }

    /**
     * @return stack with previous rooms
     */
    public StackADT<Room> getPath() {
        return path;
    }

    /**
     * Saves the previous room in the path stack.
     *
     * @param room previous room
     */
    public void recordPreviousRoom(Room room) {
        if (room != null) {
            path.push(room);
        }
    }

    /**
     * Moves the player back a number of rooms.
     *
     * @param numberRoomsToBack number of rooms to go back
     * @return new current room
     */
    public Room moveBack(int numberRoomsToBack) {
        if (numberRoomsToBack <= 0) {
            return currentRoom;
        }

        Room lastRoom = currentRoom;

        for (int i = 0; i < numberRoomsToBack && !path.isEmpty(); i++) {
            // removeLast vem da DoublyLinkedList/ListADT
            lastRoom = path.pop();
        }

        if (lastRoom != null) {
            this.currentRoom = lastRoom;
        }

        return this.currentRoom;
    }

    /**
     * @return remaining lives
     */
    public int getLives() {
        return lives;
    }

    /**
     * Removes one life from the player.
     */
    public void loseLife() {
        if (dead) return;

        lives--;

        if (lives <= 0) {
            lives = 0;
            dead = true;
        }
    }

    /**
     * @return true if the player is dead
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * @return true if the player is alive
     */
    public boolean isAlive() {
        return !dead;
    }

    /**
     * Adds an event log entry.
     *
     * @param entry event log entry
     */
    public void addEventLog(EventLogEntry entry) {
        if (entry != null) {
            eventHistory.addToRear(entry);
        }
    }

    /**
     * @return event history
     */
    public UnorderedListADT<EventLogEntry> getEventHistory() {
        return eventHistory;
    }

    /**
     * Adds a riddle log entry.
     *
     * @param entry riddle log entry
     */
    public void addRiddleLog(RiddleLogEntry entry) {
        if (entry != null) {
            riddleHistory.addToRear(entry);
        }
    }

    /**
     * @return riddle history
     */
    public UnorderedListADT<RiddleLogEntry> getRiddleHistory() {
        return riddleHistory;
    }

    /**
     * Adds a lever log entry.
     *
     * @param entry lever log entry
     */
    public void addLeverLog(LeverLogEntry entry) {
        if (entry != null) {
            leverHistory.addToRear(entry);
        }
    }

    /**
     * @return lever history
     */
    public UnorderedListADT<LeverLogEntry> getLeverHistory() {
        return leverHistory;
    }

    /**
     * Adds a mini-game log entry.
     *
     * @param entry mini-game log entry
     */
    public void addMiniGameLog(MiniGameLogEntry entry) {
        if (entry != null) {
            miniGameHistory.addToRear(entry);
        }
    }

    /**
     * @return mini-game history
     */
    public UnorderedListADT<MiniGameLogEntry> getMiniGameHistory() {
        return miniGameHistory;
    }

    /**
     * Adds a room to the visit history.
     *
     * @param room visited room
     */
    public void addVisitedRoom(Room room) {
        if (room == null) return;

        // opcional: evita duplicados consecutivos
        if (!pathHistory.isEmpty()) {
            Room last = null;
            var iteratorPath = pathHistory.iterator();
            while (iteratorPath.hasNext()) {
                last = iteratorPath.next();
            }
            if (last == room) return;
        }

        pathHistory.addToRear(room);
    }

    /**
     * @return list of visited rooms
     */
    public UnorderedListADT<Room> getPathHistory() {
        return pathHistory;
    }

}
