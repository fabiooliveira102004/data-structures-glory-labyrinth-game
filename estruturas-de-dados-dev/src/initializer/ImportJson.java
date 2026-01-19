package initializer;

import collections.graphs.adt.NetworkADT;
import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import dtos.map.CorridorDTO;
import dtos.map.LabyrinthDTO;
import dtos.riddle.RiddleDTO;
import helpers.unorderedList.HelperArrayUnorderedList;
import helpers.unorderedList.HelperArrayUnorderedListADT;
import models.*;
import service.room.RoomServiceADT;
import com.google.gson.Gson;

import java.io.FileReader;
import java.io.IOException;
import java.util.Iterator;

/**
 * Loads labyrinth and riddle data from JSON files.
 */
public class ImportJson implements LabyrinthLoaderADT{
    /** Path to the riddles JSON file. */
    private static final String RIDDLES_PATH = "src/resources/riddles/riddles.json";

    /** Path to the labyrinth JSON file. */
    private static final String LABYRINTH_PATH = "src/resources/maps/f1.json";

    private final String labyrinthPath;

    /** Gson instance used to parse JSON files. */
    private final Gson gson = new Gson();

    /** Service used to find and manage rooms. */
    private final RoomServiceADT roomService;

    /**
     * Creates a JSON importer.
     *
     * @param roomService service used to locate rooms by name
     */
    public ImportJson(RoomServiceADT roomService, String labyrinthPath) {
        this.roomService = roomService;
        this.labyrinthPath = labyrinthPath;
    }

    /**
     * Loads riddles from the JSON file and converts them into Riddles objects.
     *
     * @return list of loaded riddles
     * @throws IOException if the file cannot be read
     */
    public HelperArrayUnorderedListADT<Riddles> loadRiddles() throws IOException {

        HelperArrayUnorderedListADT<Riddles> riddlesList = new HelperArrayUnorderedList<>();

        try (FileReader reader = new FileReader(RIDDLES_PATH)) {

            RiddleDTO[] riddlesDTO = gson.fromJson(reader, RiddleDTO[].class);

            if (riddlesDTO != null) {

                for (int i = 0; i < riddlesDTO.length; i++) {
                    RiddleDTO riddleDTO = riddlesDTO[i];

                    UnorderedListADT<String> optionsList = new ArrayUnorderedList<>();

                    if (riddleDTO.getOptions() != null) {
                        for (int j = 0; j < riddleDTO.getOptions().length; j++) {
                            String options = riddleDTO.getOptions()[j];
                            optionsList.addToRear(options);
                        }
                    }

                    Riddles riddles = new Riddles(
                            riddleDTO.getId(),
                            riddleDTO.getQuestion(),
                            optionsList,
                            riddleDTO.getCorrectIndex(),
                            riddleDTO.getDifficult()
                    );

                    riddlesList.addToRear(riddles);
                }
            }
        }

        return riddlesList;
    }

    /**
     * Loads rooms and corridors from the labyrinth JSON file.
     *
     * @param network network where rooms are added as vertices
     * @param roomsList list where loaded rooms are stored
     * @param corridorsList list where loaded corridors are stored
     * @throws IOException if the file cannot be read
     */
    public void loadLabyrinth(NetworkADT<Room> network, UnorderedListADT<Room> roomsList, UnorderedListADT<Corridor> corridorsList) throws IOException {

        try (FileReader reader = new FileReader(labyrinthPath)) {
            LabyrinthDTO labyrinth = gson.fromJson(reader, LabyrinthDTO.class);

            if (labyrinth.getRooms() != null) {

                for (Room room : labyrinth.getRooms()) {
                    network.addVertex(room);
                    roomsList.addToRear(room);
                }
            }

            if (labyrinth.getCorridors() != null) {

                for (CorridorDTO corridorDTO : labyrinth.getCorridors()) {

                    Room from = roomService.findRoomByName(roomsList, corridorDTO.getFrom());
                    Room to = roomService.findRoomByName(roomsList, corridorDTO.getTo());

                    if(from == null || to == null) {
                        System.out.println("Aviso: sala não encontrada para o corredor: " + corridorDTO.getFrom() + " -> " + corridorDTO.getTo());
                        continue;
                    }

                    if (corridorExists(corridorsList, from, to)) {
                        System.out.println("AVISO: corredor duplicado ignorado: " + from.getName() + " <-> " + to.getName());

                        continue;
                    }

                    Corridor corridor = new Corridor(from, to);

                    corridorsList.addToRear(corridor);
                }
            }
        }
    }

    /**
     * Checks if a corridor already exists between two rooms.
     *
     * @param corridorsList list of existing corridors
     * @param from source room
     * @param to destination room
     * @return true if the corridor already exists, false otherwise
     */
    private boolean corridorExists(UnorderedListADT<Corridor> corridorsList, Room from, Room to) {

        Iterator<Corridor> corridorIterator = corridorsList.iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            boolean sameDirection = corridor.getFrom() == from && corridor.getTo() == to;

            boolean oppositeDirection = corridor.getFrom() == to && corridor.getTo() == from;

            if (sameDirection || oppositeDirection) {
                return true;
            }
        }
        return false;
    }
}
