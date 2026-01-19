package service.map;

import dtos.map.LabyrinthDTO;
import java.io.IOException;

/**
 * Defines operations to load, save and edit labyrinth maps.
 * Works with rooms and corridors in a simple and safe way.
 */
public interface MapServiceADT {
    /**
     * Loads a labyrinth map from a file.
     *
     * @param path path to the map file
     * @return loaded labyrinth data
     * @throws IOException if the file cannot be read
     */
    LabyrinthDTO load(String path) throws IOException;

    /**
     * Saves a labyrinth map to a file.
     *
     * @param path path to the map file
     * @param map labyrinth data to save
     * @throws IOException if the file cannot be written
     */
    void save(String path, LabyrinthDTO map) throws IOException;

    /**
     * Creates an empty labyrinth map.
     *
     * @return a new empty labyrinth
     */
    LabyrinthDTO createEmpty();

    /**
     * Adds a room to the labyrinth.
     *
     * @param map labyrinth to update
     * @param room room to add
     */
    void addRoom(LabyrinthDTO map, models.Room room);

    /**
     * Removes a room by its name.
     *
     * @param map labyrinth to update
     * @param roomName name of the room to remove
     * @return true if the room was removed, false otherwise
     */
    boolean removeRoomByName(LabyrinthDTO map, String roomName);

    /**
     * Adds a corridor between two rooms.
     *
     * @param map labyrinth to update
     * @param from name of the origin room
     * @param to name of the destination room
     * @return true if the corridor was added, false otherwise
     */
    boolean addCorridor(LabyrinthDTO map, String from, String to);

    /**
     * Removes a corridor between two rooms.
     *
     * @param map labyrinth to update
     * @param from name of the origin room
     * @param to name of the destination room
     * @return true if the corridor was removed, false otherwise
     */
    boolean removeCorridor(LabyrinthDTO map, String from, String to);

    /**
     * Prints all rooms in the labyrinth.
     *
     * @param map labyrinth to read
     */
    void listRooms(LabyrinthDTO map);

    /**
     * Prints all corridors in the labyrinth.
     *
     * @param map labyrinth to read
     */
    void listCorridors(LabyrinthDTO map);
}