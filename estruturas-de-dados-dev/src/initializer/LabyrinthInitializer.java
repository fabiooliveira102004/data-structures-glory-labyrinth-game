package initializer;

import collections.lists.adt.UnorderedListADT;
import enums.EventType;
import enums.RoomType;
import game.minigame.MiniGameADT;
import game.minigame.RockPaperScissorsMiniGame;
import helpers.unorderedList.HelperArrayUnorderedList;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import models.Corridor;
import models.Events;
import models.Riddles;
import models.Room;
import service.riddle.RiddleDeckADT;
import service.room.RoomServiceADT;
import java.util.Iterator;
import java.util.Random;

/**
 * Configures a labyrinth by assigning random events, riddles, levers, mini-games, locked corridors, and a treasure room.
 */
public class LabyrinthInitializer {
    /** Random generator used for all probabilistic choices in the labyrinth. */
    private final Random random = new Random();

    /**
     * Assigns random events to corridors based on a probability.
     *
     * @param corridors list of corridors to update
     * @param eventProbability chance (0.0 to 1.0) to assign an event to each corridor
     */
    public void associateEventsToCorridors(UnorderedListADT<Corridor> corridors, double eventProbability) {

        Iterator<Corridor> corridorIterator = corridors.iterator();

        while (corridorIterator.hasNext()) {
            Corridor c = corridorIterator.next();

            if (random.nextDouble() < eventProbability) {

                EventType type = randomEventType();
                int value = randomValueForEvent(type);

                Events ev = new Events(type, value);
                c.setEvent(ev);
            }
        }
    }

    /**
     * Picks a random event type from the available enum values.
     *
     * @return a random {@link EventType}
     */
    private EventType randomEventType() {
        EventType[] values = EventType.values();

        int index = random.nextInt(values.length);

        return values[index];
    }

    /**
     * Generates a random value for an event, depending on its type.
     *
     * @param type event type
     * @return value for the event (0 for events that do not need a value)
     */
    private int randomValueForEvent(EventType type) {
        return switch (type) {
            case MOVE_BACK -> 1 + random.nextInt(3);
            case BLOCK -> 1 + random.nextInt(2);
            default -> 0;
        };
    }

    /**
     * Adds riddles to allowed rooms using a riddle deck.
     *
     * @param rooms list of rooms to update
     * @param riddleDeck deck used to provide riddles
     */
    public void associateRiddlesToRoom(UnorderedListADT<Room> rooms, RiddleDeckADT riddleDeck) {
        Iterator<Room> roomIterator = rooms.iterator();

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();

            if (room.getType() == RoomType.NORMAL && !room.hasLever() && !room.hasMiniGames()) {
                Riddles riddle = riddleDeck.addRiddle();

                if (riddle != null) {
                    room.addRiddle(riddle);
                }
            }
        }
    }

    /**
     * Randomly assigns levers to allowed rooms.
     *
     * @param rooms list of rooms to update
     * @param probabilityPerRoom chance (0.0 to 1.0) to add a lever to each allowed room
     */
    public void associateLevers(UnorderedListADT<Room> rooms, double probabilityPerRoom) {
        Iterator<Room> roomIterator = rooms.iterator();

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();

            if (room.getType() == RoomType.NORMAL && !room.hasRiddles()) {

                if (random.nextDouble() < probabilityPerRoom) {
                    room.setHasLever(true);
                }
            }
        }
    }

    /**
     * Randomly assigns mini-games to allowed rooms.
     *
     * @param rooms list of rooms to update
     * @param probabilityPerRoom chance (0.0 to 1.0) to add a mini-game to each allowed room
     */
    public void associateMiniGames(UnorderedListADT<Room> rooms, double probabilityPerRoom) {
        Iterator<Room> roomIterator = rooms.iterator();

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();

            if (room.getType() == RoomType.NORMAL && !room.hasLever() && !room.hasRiddles()) {
                if (random.nextDouble() < probabilityPerRoom) {
                    MiniGameADT miniGame = new RockPaperScissorsMiniGame();
                    room.addMiniGame(miniGame);
                }
            }
        }
    }

    /**
     * Locks some corridors that are connected to rooms with levers.
     * Entry rooms are ignored to avoid blocking the game start.
     *
     * @param corridors list of corridors to update
     * @param rooms list of rooms (not used directly here)
     * @param lockProbability chance (0.0 to 1.0) to lock each allowed corridor
     * @param roomService room service (not used directly here)
     */
    public void associateLockedCorridors(UnorderedListADT<Corridor> corridors, UnorderedListADT<Room> rooms, double lockProbability, RoomServiceADT roomService) {

        Iterator<Corridor> corridorIterator = corridors.iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            Room from = corridor.getFrom();
            Room to = corridor.getTo();

            if(from != null && from.getType() == RoomType.ENTRY) {
                continue;
            }

            if(to != null && to.getType() == RoomType.ENTRY) {
                continue;
            }

            if (from.hasLever() || to.hasLever()) {
                if (random.nextDouble() < lockProbability) {
                    corridor.setLockedByLever(true);
                }
            }
        }
    }

    /**
     * Chooses a random non-entry room to place the treasure.
     *
     * @param rooms list of rooms to choose from
     * @return the chosen treasure room
     * @throws IllegalStateException if no valid room is available
     */
    public Room associateRandomTreasureRoom(UnorderedListADT<Room> rooms) {
        HelperArrayUnorderedListADT<Room> candidates = new HelperArrayUnorderedList<>();

        Iterator<Room> iteratorRoom = rooms.iterator();

        while (iteratorRoom.hasNext()) {
            Room room = iteratorRoom.next();

            if (room.getType() != RoomType.ENTRY) {
                candidates.addToRear(room);
            }
        }

        Room chosen = candidates.getRandom();

        if (chosen == null) {
            throw new IllegalStateException("Não foi possível escolher uma sala para o tesouro (lista vazia).");
        }

        return chosen;
    }
}
