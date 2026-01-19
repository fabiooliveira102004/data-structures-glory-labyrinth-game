package dtos.map;

import models.Room;

/**
 * Data Transfer Object that represents the labyrinth structure.
 */
public class LabyrinthDTO {

    /** List of rooms in the labyrinth. */
    private Room[] rooms;

    /** List of corridors connecting the rooms. */
    private CorridorDTO[] corridors;

    /**
     * Returns the list of rooms.
     *
     * @return the rooms
     */
    public Room[] getRooms() {
        return rooms;
    }

    /**
     * Sets the list of rooms.
     *
     * @param rooms the rooms
     */
    public void setRooms(Room[] rooms) {
        this.rooms = rooms;
    }

    /**
     * Returns the list of corridors.
     *
     * @return the corridors
     */
    public CorridorDTO[] getCorridors() {
        return corridors;
    }

    /**
     * Sets the list of corridors.
     *
     * @param corridors the corridors
     */
    public void setCorridors(CorridorDTO[] corridors) {
        this.corridors = corridors;
    }
}