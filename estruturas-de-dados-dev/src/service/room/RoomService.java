package service.room;

import collections.lists.adt.UnorderedListADT;
import enums.RoomType;
import helpers.unorderedList.HelperArrayUnorderedList;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import models.Room;

import java.util.Iterator;

/**
 * Service with helper methods to work with rooms.
 */
public class RoomService implements RoomServiceADT {

    /**
     * Finds a room by its name.
     *
     * @param roomsList list of rooms to search
     * @param name name of the room
     * @return the room with the given name, or null if not found
     */
    @Override
    public Room findRoomByName(UnorderedListADT<Room> roomsList, String name) {
        Iterator<Room> roomIterator = roomsList.iterator();

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();
            if (room.getName() != null && room.getName().equalsIgnoreCase(name)) {
                return room;
            }
        }

        return null;
    }

    /**
     * Returns all rooms of type ENTRY.
     *
     * @param rooms list of all rooms
     * @return list with entry rooms
     */
    @Override
    public HelperArrayUnorderedListADT<Room> getEntryRooms(UnorderedListADT<Room> rooms) {
        HelperArrayUnorderedListADT<Room> entries = new HelperArrayUnorderedList<>();

        Iterator<Room> roomIterator = rooms.iterator();

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();

            if (room.getType() == RoomType.ENTRY) {
                entries.addToRear(room);
            }
        }
        return entries;
    }

    /**
     * Returns a random entry room.
     *
     * @param rooms list of all rooms
     * @return a random entry room, or null if none exist
     */
    @Override
    public Room getRandomEntryRoom(UnorderedListADT<Room> rooms) {
        HelperArrayUnorderedListADT<Room> entries = getEntryRooms(rooms);

        return entries.isEmpty() ? null : entries.getRandom();
    }
}
