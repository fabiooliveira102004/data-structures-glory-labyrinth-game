package initializer;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import collections.queues.adt.QueueADT;
import collections.queues.classes.CircularArrayQueue;
import config.WeightConfig;
import enums.DifficultType;
import enums.EventType;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import helpers.network.HelperNetworkADT;
import models.*;
import helpers.network.HelperNetwork;
import service.riddle.RiddleDeck;
import service.riddle.RiddleDeckADT;
import service.room.RoomService;
import service.room.RoomServiceADT;
import java.io.IOException;
import java.util.Iterator;

/**
 * Responsible for creating and configuring the initial game state.
 * Loads the labyrinth, applies random elements, and builds the game graph.
 */
public class GameInitializer {
    /** Configuration used to calculate edge weights. */
    private final WeightConfig weightConfig = new WeightConfig();

    /** Service used to manage and query room information. */
    private final RoomServiceADT roomService = new RoomService();

    /** Loader responsible for importing labyrinth data. */
    //private final LabyrinthLoaderADT loaderADT;

    /**
     * Creates a new GameInitializer
     */
    public GameInitializer() {
        //this.loaderADT = new ImportJson(roomService);
    }

    /**
     * Initializes the game by loading the labyrinth from a map file, assigning random elements, and building the game network.
     *
     * @param numPlayers number of players in the game
     * @param automaticMode true if the game runs in automatic mode
     * @param mapPath path to the labyrinth map file
     * @return fully initialized Game instance
     * @throws IOException if the map or data cannot be loaded
     */
    public Game initializeGame(int numPlayers, boolean automaticMode, String mapPath) throws IOException {
        LabyrinthLoaderADT importer = new ImportJson(roomService, mapPath);
        HelperNetworkADT<Room> network = new HelperNetwork<>();
        UnorderedListADT<Room> rooms = new ArrayUnorderedList<>();
        UnorderedListADT<Corridor> corridors = new ArrayUnorderedList<>();
        LabyrinthInitializer initializer = new LabyrinthInitializer();

        importer.loadLabyrinth(network, rooms, corridors);
        HelperArrayUnorderedListADT<Riddles> loadedRiddles = importer.loadRiddles();

        RiddleDeckADT riddleDeck = new RiddleDeck(loadedRiddles);

        initializer.associateEventsToCorridors(corridors, 0.60);
        initializer.associateLevers(rooms, 0.40);
        initializer.associateMiniGames(rooms, 0.30);
        initializer.associateRiddlesToRoom(rooms, riddleDeck);
        initializer.associateLockedCorridors(corridors,rooms, 0.60, roomService);

        Room treasure = initializer.associateRandomTreasureRoom(rooms);
        treasure.setHasTreasure(true);

        Iterator<Corridor> corridorIterator = corridors.iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            Room from = corridor.getFrom();
            Room to = corridor.getTo();

            if (from != null && to != null) {
                int weight = calculateEdgeWeight(from, to, corridor);

                network.addEdge(from, to, weight);
            } else {
                System.out.println("AVISO (GameInitializer): não encontrei a sala para o corredor: "
                        + corridor.getFrom() + " -> " + corridor.getTo());
            }
        }

        QueueADT<Player> turnOrder = new CircularArrayQueue<>();
        UnorderedListADT<Player> players = new ArrayUnorderedList<>();

        Game game = new Game(network, rooms, corridors, turnOrder, automaticMode, treasure, players);
        return game;
    }

    /**
     * Calculates the weight of an edge based on events, levers, and riddle difficulty.
     *
     * @param from source room
     * @param to destination room
     * @param corridor corridor connecting the rooms
     * @return calculated edge weight
     */
    private int calculateEdgeWeight(Room from, Room to, Corridor corridor) {
        int edgeWeight = 1;

        Events corridorEvent = corridor.getEvent();

        if (corridorEvent != null && corridorEvent.getType() != null) {
            EventType type = corridorEvent.getType();
            edgeWeight += weightConfig.of(type);
        }

        if (from.hasLever() || to.hasLever()) {
            edgeWeight += 1;
        }

        DifficultType difficultyFrom = from.getFirstRiddleDifficultyOrNull();
        DifficultType difficultyTo   = to.getFirstRiddleDifficultyOrNull();

        DifficultType hardestRiddleDifficulty = pickHardestDifficulty(difficultyFrom, difficultyTo);

        if (hardestRiddleDifficulty != null) {
            edgeWeight += weightConfig.of(hardestRiddleDifficulty);
        }

        if (edgeWeight <= 0) edgeWeight = 1;

        return edgeWeight;
    }

    /**
     * Determines the hardest difficulty between two difficulties.
     *
     * @param d1 first difficulty
     * @param d2 second difficulty
     * @return the hardest difficulty, or null if both are null
     */
    private DifficultType pickHardestDifficulty(DifficultType d1, DifficultType d2) {
        if (d1 == null) return d2;
        if (d2 == null) return d1;

        if (d1 == DifficultType.HARD || d2 == DifficultType.HARD)
            return DifficultType.HARD;

        if (d1 == DifficultType.MEDIUM || d2 == DifficultType.MEDIUM)
            return DifficultType.MEDIUM;

        return DifficultType.EASY;
    }
}
