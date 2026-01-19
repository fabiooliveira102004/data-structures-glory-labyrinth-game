package ui.menus;

import dtos.map.LabyrinthDTO;
import enums.RoomType;
import models.Room;
import service.map.MapService;
import service.map.MapServiceADT;
import java.io.File;
import java.util.Scanner;

/**
 * Console menu used to create, edit and save labyrinth maps.
 */
public class MapEditorMenu {

    private static final String MAPS_DIRECTORY = "src/resources/maps/";
    private final Scanner consoleScanner = new Scanner(System.in);

    /**
     * Starts the map editor menu.
     */
    public void run() {
        MapServiceADT mapService = new MapService();

        try {
            LabyrinthDTO labyrinthMap = createOrLoadMap(mapService);
            if (labyrinthMap == null) return;

            runEditorLoop(mapService, labyrinthMap);

        } catch (Exception exception) {
            System.out.println("Editor error:" + exception.getMessage());
        }
    }

    /**
     * Creates a new map or loads an existing one.
     *
     * @param mapService service used to manage maps
     * @return the created or loaded labyrinth map, or null if canceled
     */
    private LabyrinthDTO createOrLoadMap(MapServiceADT mapService) throws Exception {
        System.out.println("===== GESTOR DE MAPAS =====");
        System.out.println("1. Criar mapa novo");
        System.out.println("2. Carregar mapa existente");
        System.out.print("Opção: ");

        int mainMenuOption = readIntFromConsoleLine();

        if (mainMenuOption == 1) {
            return mapService.createEmpty();
        }

        if (mainMenuOption == 2) {
            String chosenMapFilePath = chooseMapFileFromFolder();
            if (chosenMapFilePath == null) {
                System.out.println("Nenhum mapa selecionado.");
                return null;
            }
            return mapService.load(chosenMapFilePath);
        }

        System.out.println("Opção inválida.");
        return null;
    }

    /**
     * Runs the main editor loop until the user exits.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     */
    private void runEditorLoop(MapServiceADT mapService, LabyrinthDTO labyrinthMap) throws Exception {
        boolean shouldExitEditor = false;

        while (!shouldExitEditor) {
            printEditorMenu();
            int editorMenuOption = readIntFromConsoleLine();
            shouldExitEditor = handleEditorOption(mapService, labyrinthMap, editorMenuOption);
        }
    }

    /**
     * Prints the editor options menu.
     */
    private void printEditorMenu() {
        System.out.println("\n--- Editor ---");
        System.out.println("1. Listar salas");
        System.out.println("2. Listar corredores");
        System.out.println("3. Adicionar sala");
        System.out.println("4. Adicionar corredor");
        System.out.println("5. Remover sala");
        System.out.println("6. Remover corredor");
        System.out.println("7. Guardar");
        System.out.println("8. Sair");
        System.out.print("Opção: ");
    }

    /**
     * Handles one editor menu option.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     * @param editorMenuOption selected option
     * @return true if the editor should exit, false otherwise
     */
    private boolean handleEditorOption(MapServiceADT mapService, LabyrinthDTO labyrinthMap, int editorMenuOption) throws Exception {
        switch (editorMenuOption) {
            case 1 -> mapService.listRooms(labyrinthMap);

            case 2 -> mapService.listCorridors(labyrinthMap);

            case 3 -> addRoomFlow(mapService, labyrinthMap);

            case 4 -> addCorridorFlow(mapService, labyrinthMap);

            case 5 -> removeRoomFlow(mapService, labyrinthMap);

            case 6 -> removeCorridorFlow(mapService, labyrinthMap);

            case 7 -> saveMapFlow(mapService, labyrinthMap);

            case 8 -> { return true; }

            default -> System.out.println("Opção inválida.");
        }
        return false;
    }

    /**
     * Reads room data from console and adds it to the map.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     */
    private void addRoomFlow(MapServiceADT mapService, LabyrinthDTO labyrinthMap) {
        Room newRoom = readRoomFromConsole();
        mapService.addRoom(labyrinthMap, newRoom);
    }

    /**
     * Removes a room from the map by name.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     */
    private void removeRoomFlow(MapServiceADT mapService, LabyrinthDTO labyrinthMap) {
        System.out.print("Nome da sala a remover: ");
        String roomNameToRemove = consoleScanner.nextLine().trim();
        boolean removed = mapService.removeRoomByName(labyrinthMap, roomNameToRemove);
        System.out.println(removed ? "Sala removida.  Guardar para remover." : "Sala não encontrada.");
    }

    /**
     * Adds a corridor between two rooms.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     */
    private void addCorridorFlow(MapServiceADT mapService, LabyrinthDTO labyrinthMap) {
        System.out.print("From: ");
        String fromRoomName = consoleScanner.nextLine();
        System.out.print("To: ");
        String toRoomName = consoleScanner.nextLine();
        boolean added = mapService.addCorridor(labyrinthMap, fromRoomName, toRoomName);
        System.out.println(added ? "Corredor adicionado. Guardar para criar." : "Não foi possível adicionar corredor.");
    }

    /**
     * Removes a corridor between two rooms.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     */
    private void removeCorridorFlow(MapServiceADT mapService, LabyrinthDTO labyrinthMap) {
        System.out.print("From: ");
        String fromRoomName = consoleScanner.nextLine();
        System.out.print("To: ");
        String toRoomName = consoleScanner.nextLine();
        boolean removed = mapService.removeCorridor(labyrinthMap, fromRoomName, toRoomName);
        System.out.println(removed ? "Corredor removido.  Guardar para remover." : "Corredor não encontrado.");
    }

    /**
     * Saves the current map to a file.
     *
     * @param mapService service used to manage maps
     * @param labyrinthMap map being edited
     */
    private void saveMapFlow(MapServiceADT mapService, LabyrinthDTO labyrinthMap) throws Exception {
        String saveFilePath = askSaveFilePath();
        mapService.save(saveFilePath, labyrinthMap);
        System.out.println("Guardado em: " + saveFilePath);
    }

    /**
     * Reads an integer from console input.
     *
     * @return valid integer entered by the user
     */
    private int readIntFromConsoleLine() {
        while (true) {
            String inputLine = consoleScanner.nextLine().trim();
            try {
                return Integer.parseInt(inputLine);
            } catch (NumberFormatException e) {
                System.out.print("Número Inválido. Tenta outra vez: ");
            }
        }
    }

    /**
     * Reads room information from console.
     *
     * @return created room
     */
    private Room readRoomFromConsole() {
        Room createdRoom = new Room();

        System.out.print("Nome da sala: ");
        createdRoom.setName(consoleScanner.nextLine().trim());

        System.out.print("Tipo (ENTRY/NORMAL): ");
        createdRoom.setType(RoomType.valueOf(consoleScanner.nextLine().trim().toUpperCase()));

        System.out.print("Posição x: ");
        createdRoom.setX(readIntFromConsoleLine());

        System.out.print("Posição y: ");
        createdRoom.setY(readIntFromConsoleLine());

        return createdRoom;
    }

    /**
     * Lists all JSON files in a directory.
     *
     * @param directoryPath path to the directory
     * @return array with JSON file names
     */
    private String[] listJsonFiles(String directoryPath) {
        File directory = new File(directoryPath);

        if (!directory.exists() || !directory.isDirectory()) {
            return new String[0];
        }

        String[] jsonFileNames = directory.list((d, name) -> name.toLowerCase().endsWith(".json"));
        if (jsonFileNames == null) return new String[0];

        return jsonFileNames;
    }

    /**
     * Allows the user to choose a map file from the maps folder.
     *
     * @return full path of the selected map, or null if none
     */
    private String chooseMapFileFromFolder() {
        String[] availableMapFiles = listJsonFiles(MAPS_DIRECTORY);

        if (availableMapFiles.length == 0) {
            System.out.println("Não há mapas em " + MAPS_DIRECTORY);
            return null;
        }

        System.out.println("\nMapas disponíveis:");
        for (int i = 0; i < availableMapFiles.length; i++) {
            System.out.println((i + 1) + ". " + availableMapFiles[i]);
        }

        int chosenIndex;

        while (true) {
            System.out.print("Escolhe um mapa (1-" + availableMapFiles.length + "): ");
            chosenIndex = readIntFromConsoleLine();

            if (chosenIndex >= 1 && chosenIndex <= availableMapFiles.length) break;
            System.out.println("Opção inválida.");
        }

        return MAPS_DIRECTORY + availableMapFiles[chosenIndex - 1];
    }

    /**
     * Allows the user to choose a map file from the maps folder.
     *
     * @return full path of the selected map, or null if none
     */
    private String askSaveFilePath() {
        System.out.print("Nome do ficheiro para guardar (ex: novo.json): ");
        String fileName = consoleScanner.nextLine().trim();

        if (!fileName.toLowerCase().endsWith(".json")) {
            fileName += ".json";
        }

        return MAPS_DIRECTORY + fileName;
    }
}