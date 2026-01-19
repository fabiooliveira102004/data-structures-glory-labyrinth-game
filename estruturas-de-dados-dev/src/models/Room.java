package models;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import enums.DifficultType;
import enums.RoomType;
import game.minigame.MiniGameADT;

/**
 * Represents a room in the labyrinth.
 */
public class Room {
    private String name;
    private RoomType type;
    private boolean hasLever;
    private boolean isLeverActivated;
    private UnorderedListADT<Riddles> riddles;
    private UnorderedListADT<MiniGameADT> miniGames;
    private boolean hasTreasure;
    private int x;
    private int y;

    /**
     * Creates an empty room with no riddles or mini-games.
     */
    public Room() {
        this.riddles = new ArrayUnorderedList<>();
        this.miniGames = new ArrayUnorderedList<>();
    }

    /**
     * Creates a room with predefined properties.
     *
     * @param riddles list of riddles
     * @param hasLever true if the room has a lever
     * @param isLeverActivated true if the lever is already activated
     * @param type room type
     * @param name room name
     * @param miniGames list of mini-games
     */
    public Room(UnorderedListADT<Riddles> riddles, boolean hasLever, boolean isLeverActivated, RoomType type, String name, UnorderedListADT<MiniGameADT> miniGames) {
        this.riddles = riddles;
        this.hasLever = hasLever;
        this.isLeverActivated = isLeverActivated;
        this.type = type;
        this.name = name;
        this.miniGames = miniGames;
    }

    /**
     * @return room name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name room name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return room type
     */
    public RoomType getType() {
        return type;
    }

    /**
     * @param type room type
     */
    public void setType(RoomType type) {
        this.type = type;
    }

    /**
     * @return true if the room has a lever
     */
    public boolean hasLever() {
        return hasLever;
    }

    /**
     * @return true if the lever is activated
     */
    public boolean isLeverActivated() {
        return isLeverActivated;
    }

    /**
     * Activates the room lever.
     */
    public void activateLever() {
        this.isLeverActivated = true;
    }

    /**
     * @param hasLever true if the room has a lever
     */
    public void setHasLever(boolean hasLever) {
        this.hasLever = hasLever;
    }

    /**
     * @return list of riddles
     */
    public UnorderedListADT<Riddles> getRiddles() {
        return riddles;
    }

    /**
     * @param riddles list of riddles
     */
    public void setRiddles(UnorderedListADT<Riddles> riddles) {
        this.riddles = riddles;
    }

    /**
     * Adds a riddle to the room.
     *
     * @param riddle riddle to add
     */
    public void addRiddle(Riddles riddle) {
        riddles.addToRear(riddle);
    }

    /**
     * @return true if the room has riddles
     */
    public boolean hasRiddles() {
        return !riddles.isEmpty();
    }

    /**
     * @return true if the room has the treasure
     */
    public boolean hasTreasure() {
        return hasTreasure;
    }

    /**
     * @param hasTreasure true if the room contains the treasure
     */
    public void setHasTreasure(boolean hasTreasure) {
        this.hasTreasure = hasTreasure;
    }

    /**
     * @return X position of the room
     */
    public int getX() {
        return x;
    }

    /**
     * @param x X position
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * @return Y position of the room
     */
    public int getY() {
        return y;
    }

    /**
     * @param y Y position
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * Adds a mini-game to the room.
     *
     * @param miniGame mini-game to add
     */
    public void addMiniGame(MiniGameADT miniGame) {
        if (miniGame != null) {
            miniGames.addToRear(miniGame);
        }
    }

    /**
     * @return true if the room has mini-games
     */
    public boolean hasMiniGames() {
        return miniGames != null && !miniGames.isEmpty();
    }

    /**
     * @return next mini-game or null if none exists
     */
    public MiniGameADT getNextMiniGame() {
        if (miniGames == null || miniGames.isEmpty()) {
            return null;
        }
        return miniGames.first();
    }

    /**
     * Removes a mini-game from the room.
     *
     * @param miniGame mini-game to remove
     */
    public void removeMiniGame(MiniGameADT miniGame) {
        if (miniGames == null || miniGames.isEmpty() || miniGame == null) {
            return;
        }
        miniGames.remove(miniGame);
    }

    /**
     * Returns the difficulty of the first riddle in the room.
     *
     * @return riddle difficulty, or null if the room has no riddles
     */
    public DifficultType getFirstRiddleDifficultyOrNull() {
        if (!hasRiddles()) {return null;}

        return riddles.first().getDifficult();
    }

    @Override
    public String toString() {
        return "Room{" +
                "name='" + name + '\'' +
                ", type=" + type +
                ", hasLever=" + hasLever +
                ", riddles=" + riddles +
                '}';
    }
}
