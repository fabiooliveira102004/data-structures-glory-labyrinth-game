package service.game;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import collections.queues.adt.QueueADT;
import collections.queues.classes.CircularArrayQueue;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import helpers.network.HelperNetworkADT;
import models.*;
import service.room.RoomServiceADT;

import java.util.Iterator;

/**
 * Provides game-related operations such as player setup and corridor queries.
 */
public class GameService implements GameServiceADT {

    private final RoomServiceADT roomService;

    /**
     * Creates a game service.
     *
     * @param roomService service used to find and manage rooms
     */
    public GameService(RoomServiceADT roomService) {
        this.roomService = roomService;
    }

    /**
     * Initializes players by assigning each one a starting ENTRY room and filling the turn queue.
     *
     * @param gameState current game state
     * @param players list of players to initialize
     */
    @Override
    public void initializePlayers(Game gameState, UnorderedListADT<Player> players) {

        QueueADT<Player> turnOrder = new CircularArrayQueue<>();

        HelperArrayUnorderedListADT<Room> entryRooms = roomService.getEntryRooms(gameState.getRooms());

        Iterator<Player> playerIterator = players.iterator();

        while (playerIterator.hasNext()) {
            Player player = playerIterator.next();

            Room startRoom;

            //enquanto ainda houver entradas livres, usar uma única por jogador
            if (!entryRooms.isEmpty()) {
                startRoom = entryRooms.removeRandom(); // remove da lista → não volta a ser usada
            } else {
                //se houvesse mais jogadores que entradas, cai para random normal
                startRoom = roomService.getRandomEntryRoom(gameState.getRooms());
            }

            player.setCurrentRoom(startRoom);

            player.addVisitedRoom(startRoom);

            turnOrder.enqueue(player);
        }

        gameState.setTurnOrder(turnOrder);

        gameState.setPlayers(players);
    }

    /**
     * Prints a debug view of rooms, corridors, events, and the adjacency matrix.
     *
     * @param gameState current game state
     */
    @Override
    public void printDebugMap(Game gameState) {
        UnorderedListADT<Room> rooms = gameState.getRooms();
        UnorderedListADT<Corridor> corridors = gameState.getCorridors();
        Room treasureRoom = gameState.getTreasureRoom();
        HelperNetworkADT<Room> network = gameState.getNetwork();

        System.out.println("========== MAPA DO LABIRINTO ==========");

        System.out.println("\n--- SALAS ---");

        Iterator<Room> roomIterator = rooms.iterator();

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();

            //just for dubug porpuses
            //-------------------------
            String treasureLabel = "";
            if (room == treasureRoom) {
                treasureLabel = "  [TESOURO]";
            }
            //--------------------------


            System.out.println("* " + room.getName() + " (" + room.getType() + ")" + treasureLabel);

            if (room.hasRiddles()) {
                System.out.println("    → Riddle: " + room.getRiddles());
            }

            if (room.hasLever()) {
                System.out.println("    → TEM ALAVANCA");
            }
        }

        System.out.println("\n--- CORREDORES (ARESTAS) ---");

        if (corridors != null) {
            Iterator<Corridor> corridorIterator = corridors.iterator();

            while (corridorIterator.hasNext()) {
                Corridor corridor = corridorIterator.next();

                System.out.print(" - " + corridor.getFrom() + " <--> " + corridor.getTo());

                Events events = corridor.getEvent();

                if (events != null) {
                    System.out.print("   [EVENTO: " + events.getType());

                    if (events.getValue() != 0) {
                        System.out.print(" (" + events.getValue() + ")");
                    }

                    System.out.print("]");
                }

                System.out.println();
            }
        }

        System.out.println("\n--- MATRIZ DE ADJACÊNCIA ---");
        System.out.println(network.toString());
    }

    /**
     * Returns all corridors connected to a room (including locked ones).
     *
     * @param gameState current game state
     * @param currentRoom room to search from
     * @return list of adjacent corridors
     */
    @Override
    public UnorderedListADT<Corridor> getCorridorsFrom(Game gameState, Room currentRoom) {
        UnorderedListADT<Corridor> result = new ArrayUnorderedList<>();

        Iterator<Corridor> corridorIterator = gameState.getCorridors().iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            if (corridor.getFrom() == currentRoom || corridor.getTo() == currentRoom) {
                result.addToRear(corridor);
            }

        }

        return result;
    }

    /**
     * Returns only the corridors connected to a room that are not locked by a lever.
     *
     * @param gameState current game state
     * @param currentRoom room to search from
     * @return list of available corridors
     */
    @Override
    public UnorderedListADT<Corridor> getAvailableCorridorsFrom(Game gameState, Room currentRoom) {
        UnorderedListADT<Corridor> result = new ArrayUnorderedList<>();

        Iterator<Corridor> corridorIterator = gameState.getCorridors().iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            if (corridor.isLockedByLever()) {
                continue;
            }

            if (corridor.getFrom() == currentRoom || corridor.getTo() == currentRoom) {
                result.addToRear(corridor);
            }
        }

        return result;
    }

    /**
     * Gets the destination room when moving through a corridor starting from the current room.
     *
     * @param currentRoom current room
     * @param corridor chosen corridor
     * @return the destination room, or null if the corridor is not connected to currentRoom
     */
    @Override
    public Room getDestinationRoomForCorridor(Room currentRoom, Corridor corridor) {
        if (corridor.getFrom() == currentRoom) {
            return corridor.getTo();
        } else if (corridor.getTo() == currentRoom) {
            return corridor.getFrom();
        } else {
            return null;
        }
    }

    /**
     * Unlocks all corridors connected to a room that are locked by a lever.
     *
     * @param gameState current game state
     * @param room room that triggers the unlock
     * @return number of corridors unlocked
     */
    //@Override
    private int unlockCorridorsFromRoom(Game gameState, Room room) {
        int unlocked = 0;

        Iterator<Corridor> corridorIterator = gameState.getCorridors().iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            boolean touchesRoom =
                    corridor.getFrom() == room ||
                            corridor.getTo() == room;

            if (touchesRoom && corridor.isLockedByLever()) {
                corridor.setLockedByLever(false);

                unlocked++;

                System.out.println("    -> A passagem " + corridor.getFrom().getName() + " <-> " + corridor.getTo().getName() + " foi DESBLOQUEADA!");
            }
        }
        return unlocked;
    }

    /**
     * Activates the lever in a room and unlocks connected corridors.
     *
     * @param gameState current game state
     * @param room room that contains the lever
     * @return true if the lever was activated, false if it does not exist or was already activated
     */
    @Override
    public boolean activateLever(Game gameState, Room room) {
        if (!room.hasLever() || room.isLeverActivated()) {
            return false;
        }

        room.activateLever();

        int unlocked = unlockCorridorsFromRoom(gameState, room);

        if (unlocked == 0) {
            System.out.println("Ativaste a alavanca, mas parece que todas as passagens ligadas a esta sala já estavam abertas!");
        }

        return true;
    }
}
