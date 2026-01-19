package dtos.map;

import enums.RoomType;

/**
 * Data Transfer Object that represents a room in the labyrinth.
 */
public class RoomDTO {

    /** Room name. */
    private String name;

    /** Room type (ENTRY, NORMAL, etc.). */
    private RoomType type;

    /** X coordinate of the room. */
    private int x;

    /** Y coordinate of the room. */
    private int y;

    /**
     * Gets the room name.
     *
     * @return room name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the room name.
     *
     * @param name room name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the room type.
     *
     * @return room type
     */
    public RoomType getType() {
        return type;
    }

    /**
     * Sets the room type.
     *
     * @param type room type
     */
    public void setType(RoomType type) {
        this.type = type;
    }

    /**
     * Gets the X coordinate.
     *
     * @return X coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Sets the X coordinate.
     *
     * @param x X coordinate
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Gets the Y coordinate.
     *
     * @return Y coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Sets the Y coordinate.
     *
     * @param y Y coordinate
     */
    public void setY(int y) {
        this.y = y;
    }
}