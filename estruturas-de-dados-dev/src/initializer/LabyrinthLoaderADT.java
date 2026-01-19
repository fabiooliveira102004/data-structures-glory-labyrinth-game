package initializer;

import collections.graphs.adt.NetworkADT;
import collections.lists.adt.UnorderedListADT;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import models.Corridor;
import models.Riddles;
import models.Room;

import java.io.IOException;

/**
 * Defines how labyrinth data is loaded into the game.
 */
public interface LabyrinthLoaderADT {
    /**
     * Loads riddles from an external source.
     *
     * @return list of loaded riddles
     * @throws IOException if the data cannot be read
     */
    HelperArrayUnorderedListADT<Riddles> loadRiddles() throws IOException;

    /**
     * Loads rooms and corridors into the given structures.
     *
     * @param network graph where rooms are added as vertices
     * @param roomsList list where rooms are stored
     * @param corridorsList list where corridors are stored
     * @throws IOException if the data cannot be read
     */
    void loadLabyrinth(NetworkADT<Room> network, UnorderedListADT<Room> roomsList, UnorderedListADT<Corridor> corridorsList) throws IOException;
}