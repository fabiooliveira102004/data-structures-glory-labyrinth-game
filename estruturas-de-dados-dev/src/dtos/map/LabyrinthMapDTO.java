package dtos.map;

/**
 * Data Transfer Object that represents a labyrinth map. Contains the rooms and corridors of the map.
 */
public class LabyrinthMapDTO {

    /** Array of rooms in the labyrinth. */
    private RoomDTO[] rooms;

    /** Array of corridors connecting the rooms. */
    private CorridorDTO[] corridors;

    /**
     * Gets the rooms of the labyrinth.
     *
     * @return array of RoomDTO objects
     */
    public RoomDTO[] getRooms() {
        return rooms;
    }

    /**
     * Sets the rooms of the labyrinth.
     *
     * @param rooms array of RoomDTO objects
     */
    public void setRooms(RoomDTO[] rooms) {
        this.rooms = rooms;
    }

    /**
     * Gets the corridors of the labyrinth.
     *
     * @return array of CorridorDTO objects
     */
    public CorridorDTO[] getCorridors() {
        return corridors;
    }

    /**
     * Sets the corridors of the labyrinth.
     *
     * @param corridors array of CorridorDTO objects
     */
    public void setCorridors(CorridorDTO[] corridors) {
        this.corridors = corridors;
    }
}