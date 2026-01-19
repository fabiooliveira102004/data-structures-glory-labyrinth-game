package service.map;

import dtos.map.CorridorDTO;
import dtos.map.LabyrinthDTO;
import dtos.map.LabyrinthMapDTO;
import models.Room;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dtos.map.RoomDTO;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Service used to load, save and edit labyrinth map files (JSON).
 * Works with rooms and corridors using simple arrays.
 */
public class MapService implements MapServiceADT {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Loads a labyrinth map from a JSON file.
     *
     * @param filePath path to the JSON map file
     * @return loaded labyrinth, or an empty map if the file has no content
     * @throws IOException if the file cannot be read
     */
    @Override
    public LabyrinthDTO load(String filePath) throws IOException {
        try (FileReader fileReader = new FileReader(filePath)) {
            LabyrinthDTO labyrinth = gson.fromJson(fileReader, LabyrinthDTO.class);

            if (labyrinth == null) {
                labyrinth = createEmpty();
                return labyrinth;
            }

            if (labyrinth.getRooms() == null) {
                labyrinth.setRooms(new Room[0]);
            }
            if (labyrinth.getCorridors() == null) {
                labyrinth.setCorridors(new CorridorDTO[0]);
            }

            return labyrinth;
        }
    }

    /**
     * Saves a labyrinth map to a JSON file.
     *
     * @param filePath path to the JSON map file to write
     * @param labyrinth labyrinth data to save
     * @return void
     * @throws IOException if the file cannot be written or the path is a directory
     */
    @Override
    public void save(String filePath, LabyrinthDTO labyrinth) throws IOException {
        File targetFile = new File(filePath);

        if (targetFile.exists() && targetFile.isDirectory()) {
            throw new IOException(filePath + " É uma pasta");
        }

        LabyrinthMapDTO outputDto = new LabyrinthMapDTO();

        outputDto.setRooms(convertRoomsToDTOArray(labyrinth.getRooms()));
        outputDto.setCorridors(labyrinth.getCorridors());

        try (FileWriter fileWriter = new FileWriter(filePath)) {
            fileWriter.write(gson.toJson(outputDto));
        }
    }

    /**
     * Creates an empty labyrinth map (no rooms and no corridors).
     *
     * @return a new empty labyrinth instance
     */
    @Override
    public LabyrinthDTO createEmpty() {
        LabyrinthDTO emptyLabyrinth = new LabyrinthDTO();
        emptyLabyrinth.setRooms(new Room[0]);
        emptyLabyrinth.setCorridors(new CorridorDTO[0]);
        return emptyLabyrinth;
    }

    /**
     * Adds a room to the labyrinth if the input is valid and the room name is unique.
     *
     * @param labyrinth labyrinth where the room will be added
     * @param newRoom room to add
     * @return void
     */
    @Override
    public void addRoom(LabyrinthDTO labyrinth, Room newRoom) {
        if (!isValidRoomInput(labyrinth, newRoom)) return;

        String normalizedRoomName = newRoom.getName().trim();

        if (hasRoom(labyrinth, normalizedRoomName)) {
            System.out.println("Sala já existe: " + normalizedRoomName);
            return;
        }

        Room[] existingRooms = labyrinth.getRooms();
        Room[] roomsWithNewRoom = new Room[existingRooms.length + 1];

        copyRooms(existingRooms, roomsWithNewRoom);

        roomsWithNewRoom[existingRooms.length] = newRoom;
        labyrinth.setRooms(roomsWithNewRoom);
    }

    /**
     * Removes a room by name and also removes all corridors connected to that room.
     *
     * @param labyrinth labyrinth to update
     * @param roomNameInput room name to remove
     * @return true if the room was removed, false otherwise
     */
    @Override
    public boolean removeRoomByName(LabyrinthDTO labyrinth, String roomNameInput) {
        if (labyrinth == null) return false;
        if (roomNameInput == null) return false;

        String normalizedName = roomNameInput.trim();
        if (normalizedName.isEmpty()) return false;

        Room[] existingRooms = labyrinth.getRooms();
        int roomIndexToRemove = findRoomIndex(existingRooms, normalizedName);

        if (roomIndexToRemove < 0) return false;

        Room[] roomsWithoutRemovedRoom = new Room[existingRooms.length - 1];

        int writeIndex = 0;

        for (int i = 0; i < existingRooms.length; i++) {
            if (i == roomIndexToRemove) continue;
            roomsWithoutRemovedRoom[writeIndex++] = existingRooms[i];
        }

        labyrinth.setRooms(roomsWithoutRemovedRoom);

        removeCorridorsThatTouchRoom(labyrinth, normalizedName);

        return true;
    }

    /**
     * Prints the list of rooms in the labyrinth to the console.
     *
     * @param labyrinth labyrinth to read
     * @return void
     */
    @Override
    public void listRooms(LabyrinthDTO labyrinth) {
        if (labyrinth == null) {
            System.out.println("(map null)");
            return;
        }

        Room[] rooms = labyrinth.getRooms();

        if (rooms == null || rooms.length == 0) {
            System.out.println("(sem salas)");
            return;
        }

        for (int i = 0; i < rooms.length; i++) {
            Room room = rooms[i];
            if (room == null) continue;

            System.out.println((i + 1) + ". " + safeTrim(room.getName()) + " (" + room.getType() + ") x=" + room.getX() + " y=" + room.getY());
        }
    }

    /**
     * Adds a corridor between two existing rooms if it does not already exist.
     *
     * @param labyrinth labyrinth to update
     * @param fromRoomNameInput origin room name
     * @param toRoomNameInput destination room name
     * @return true if the corridor was added, false otherwise
     */
    @Override
    public boolean addCorridor(LabyrinthDTO labyrinth, String fromRoomNameInput, String toRoomNameInput) {
        if (labyrinth == null) return false;

        String fromRoomName = safeTrim(fromRoomNameInput);
        String toRoomName = safeTrim(toRoomNameInput);

        if (fromRoomName.isEmpty() || toRoomName.isEmpty()) return false;

        if (fromRoomName.equalsIgnoreCase(toRoomName)) {
            System.out.println("Corredor inválido: origem e destino iguais.");
            return false;
        }

        if (!hasRoom(labyrinth, fromRoomName) || !hasRoom(labyrinth, toRoomName)) {
            System.out.println("Corredor inválido: sala 'from' ou 'to' não existe.");
            return false;
        }

        if (hasCorridor(labyrinth, fromRoomName, toRoomName)) {
            System.out.println("Corredor já existe: " + fromRoomName + " <-> " + toRoomName);
            return false;
        }

        CorridorDTO[] existingCorridors = labyrinth.getCorridors();
        CorridorDTO[] corridorsWithNewCorridor = new CorridorDTO[existingCorridors.length + 1];

        copyCorridors(existingCorridors, corridorsWithNewCorridor);

        CorridorDTO newCorridorDto = new CorridorDTO();
        newCorridorDto.setFrom(fromRoomName);
        newCorridorDto.setTo(toRoomName);

        corridorsWithNewCorridor[existingCorridors.length] = newCorridorDto;
        labyrinth.setCorridors(corridorsWithNewCorridor);

        return true;
    }

    /**
     * Removes a corridor between two rooms (works in both directions).
     *
     * @param labyrinth labyrinth to update
     * @param fromRoomNameInput origin room name
     * @param toRoomNameInput destination room name
     * @return true if the corridor was removed, false otherwise
     */
    @Override
    public boolean removeCorridor(LabyrinthDTO labyrinth, String fromRoomNameInput, String toRoomNameInput) {
        if (labyrinth == null) return false;

        String fromRoomName = safeTrim(fromRoomNameInput);
        String toRoomName = safeTrim(toRoomNameInput);

        if (fromRoomName.isEmpty() || toRoomName.isEmpty()) return false;

        CorridorDTO[] existingCorridors = labyrinth.getCorridors();
        int corridorIndexToRemove = findCorridorIndex(existingCorridors, fromRoomName, toRoomName);

        if (corridorIndexToRemove < 0) return false;

        CorridorDTO[] corridorsWithoutRemovedCorridor = new CorridorDTO[existingCorridors.length - 1];

        int writeIndex = 0;
        for (int i = 0; i < existingCorridors.length; i++) {
            if (i == corridorIndexToRemove) continue;
            corridorsWithoutRemovedCorridor[writeIndex++] = existingCorridors[i];
        }

        labyrinth.setCorridors(corridorsWithoutRemovedCorridor);
        return true;
    }

    /**
     * Prints the list of corridors in the labyrinth to the console.
     *
     * @param labyrinth labyrinth to read
     * @return void
     */
    @Override
    public void listCorridors(LabyrinthDTO labyrinth) {
        if (labyrinth == null) {
            System.out.println("(map null)");
            return;
        }

        CorridorDTO[] corridors = labyrinth.getCorridors();

        if (corridors == null || corridors.length == 0) {
            System.out.println("(sem corredores)");
            return;
        }

        for (int i = 0; i < corridors.length; i++) {
            CorridorDTO corridor = corridors[i];
            if (corridor == null) continue;

            System.out.println((i + 1) + ". " + safeTrim(corridor.getFrom()) + " - " + safeTrim(corridor.getTo()));
        }
    }

    /**
     * Checks if the room input is valid for adding to a labyrinth.
     *
     * @param labyrinth labyrinth to validate
     * @param roomCandidate room to validate
     * @return true if the input is valid, false otherwise
     */
    private boolean isValidRoomInput(LabyrinthDTO labyrinth, Room roomCandidate) {
        if (labyrinth == null) return false;
        if (roomCandidate == null) return false;
        if (roomCandidate.getName() == null) return false;
        if (roomCandidate.getName().trim().isEmpty()) return false;

        return true;
    }

    /**
     * Checks if a room name already exists in the labyrinth.
     *
     * @param labyrinth labyrinth to search
     * @param roomNameCandidate room name to check
     * @return true if the room exists, false otherwise
     */
    private boolean hasRoom(LabyrinthDTO labyrinth, String roomNameCandidate) {
        if (labyrinth == null) return false;
        return findRoomIndex(labyrinth.getRooms(), roomNameCandidate) >= 0;
    }

    /**
     * Finds the index of a room by name (case-insensitive).
     *
     * @param rooms array of rooms to search
     * @param roomNameCandidate room name to find
     * @return index of the room, or -1 if not found
     */
    private int findRoomIndex(Room[] rooms, String roomNameCandidate) {
        if (rooms == null) return -1;
        if (roomNameCandidate == null) return -1;

        String targetName = roomNameCandidate.trim();
        if (targetName.isEmpty()) return -1;

        for (int i = 0; i < rooms.length; i++) {
            Room room = rooms[i];
            if (room == null) continue;

            String currentRoomName = safeTrim(room.getName());
            if (currentRoomName.equalsIgnoreCase(targetName)) return i;
        }
        return -1;
    }

    /**
     * Checks if a corridor already exists between two rooms (any direction).
     *
     * @param labyrinth labyrinth to search
     * @param fromRoomNameCandidate origin room name
     * @param toRoomNameCandidate destination room name
     * @return true if the corridor exists, false otherwise
     */
    private boolean hasCorridor(LabyrinthDTO labyrinth, String fromRoomNameCandidate, String toRoomNameCandidate) {
        if (labyrinth == null) return false;
        return findCorridorIndex(labyrinth.getCorridors(), fromRoomNameCandidate, toRoomNameCandidate) >= 0;
    }

    /**
     * Finds the index of a corridor between two room names (any direction).
     *
     * @param corridors array of corridors to search
     * @param fromRoomNameCandidate origin room name
     * @param toRoomNameCandidate destination room name
     * @return index of the corridor, or -1 if not found
     */
    private int findCorridorIndex(CorridorDTO[] corridors, String fromRoomNameCandidate, String toRoomNameCandidate) {
        if (corridors == null) return -1;

        String fromRoomName = safeTrim(fromRoomNameCandidate);
        String toRoomName = safeTrim(toRoomNameCandidate);

        if (fromRoomName.isEmpty() || toRoomName.isEmpty()) return -1;

        for (int i = 0; i < corridors.length; i++) {
            CorridorDTO corridor = corridors[i];
            if (corridor == null) continue;

            String corridorFromName = safeTrim(corridor.getFrom());
            String corridorToName = safeTrim(corridor.getTo());

            boolean matchesForward = corridorFromName.equalsIgnoreCase(fromRoomName) && corridorToName.equalsIgnoreCase(toRoomName);
            boolean matchesReverse = corridorFromName.equalsIgnoreCase(toRoomName) && corridorToName.equalsIgnoreCase(fromRoomName);

            if (matchesForward || matchesReverse) return i;
        }

        return -1;
    }

    /**
     * Removes all corridors that are connected to a given room name.
     *
     * @param labyrinth labyrinth to update
     * @param roomNameToRemove room name that should not appear in corridors
     * @return void
     */
    private void removeCorridorsThatTouchRoom(LabyrinthDTO labyrinth, String roomNameToRemove) {
        CorridorDTO[] existingCorridors = labyrinth.getCorridors();
        if (existingCorridors == null || existingCorridors.length == 0) return;

        String targetRoomName = safeTrim(roomNameToRemove);

        int keptCorridorCount = 0;

        for (int i = 0; i < existingCorridors.length; i++) {
            CorridorDTO corridor = existingCorridors[i];
            if (corridor == null) continue;

            String fromRoomName = safeTrim(corridor.getFrom());
            String toRoomName = safeTrim(corridor.getTo());

            if (fromRoomName.equalsIgnoreCase(targetRoomName) || toRoomName.equalsIgnoreCase(targetRoomName)) {
                continue;
            }
            keptCorridorCount++;
        }

        CorridorDTO[] keptCorridors = new CorridorDTO[keptCorridorCount];

        int writeIndex = 0;
        for (int i = 0; i < existingCorridors.length; i++) {
            CorridorDTO corridor = existingCorridors[i];
            if (corridor == null) continue;

            String fromRoomName = safeTrim(corridor.getFrom());
            String toRoomName = safeTrim(corridor.getTo());

            if (fromRoomName.equalsIgnoreCase(targetRoomName) || toRoomName.equalsIgnoreCase(targetRoomName)) continue;

            keptCorridors[writeIndex++] = corridor;
        }

        labyrinth.setCorridors(keptCorridors);
    }

    /**
     * Trims a string safely (null becomes empty string).
     *
     * @param value text to trim
     * @return trimmed text or empty string if null
     */
    private String safeTrim(String value) {
        if (value == null) return "";
        return value.trim();
    }

    /**
     * Copies a room array into another array.
     *
     * @param sourceRooms source array
     * @param destinationRooms destination array
     * @return void
     */
    private void copyRooms(Room[] sourceRooms, Room[] destinationRooms) {
        for (int i = 0; i < sourceRooms.length; i++) {
            destinationRooms[i] = sourceRooms[i];
        }
    }

    /**
     * Copies a corridor array into another array.
     *
     * @param sourceCorridors source array
     * @param destinationCorridors destination array
     * @return void
     */
    private void copyCorridors(CorridorDTO[] sourceCorridors, CorridorDTO[] destinationCorridors) {
        for (int i = 0; i < sourceCorridors.length; i++) {
            destinationCorridors[i] = sourceCorridors[i];
        }
    }

    /**
     * Converts Room objects into RoomDTO objects for JSON output.
     *
     * @param domainRooms array of domain rooms
     * @return array of RoomDTO objects (never null)
     */
    private RoomDTO[] convertRoomsToDTOArray(Room[] domainRooms) {
        if (domainRooms == null) return new RoomDTO[0];

        RoomDTO[] roomDtos = new RoomDTO[domainRooms.length];

        for (int i = 0; i < domainRooms.length; i++) {
            Room room = domainRooms[i];
            if (room == null) continue;

            RoomDTO roomDto = new RoomDTO();
            roomDto.setName(room.getName());
            roomDto.setType(room.getType());
            roomDto.setX(room.getX());
            roomDto.setY(room.getY());

            roomDtos[i] = roomDto;
        }

        return roomDtos;
    }


}