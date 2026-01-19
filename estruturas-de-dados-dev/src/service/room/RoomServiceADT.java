package service.room;

import collections.lists.adt.UnorderedListADT;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import models.Room;

/**
 * Service with room-related operations.
 */
public interface RoomServiceADT {
    /**
     * Finds a room by name.
     *
     * @param roomsList list of rooms
     * @param name room name
     * @return room if found, otherwise null
     */
    Room findRoomByName(UnorderedListADT<Room> roomsList, String name);

    /**
     * Returns all entry rooms.
     *
     * @param rooms list of rooms
     * @return list of entry rooms
     */
    HelperArrayUnorderedListADT<Room> getEntryRooms(UnorderedListADT<Room> rooms);

    /**
     * Returns a random entry room.
     *
     * @param rooms list of rooms
     * @return random entry room or null
     */
    Room getRandomEntryRoom(UnorderedListADT<Room> rooms);
}
