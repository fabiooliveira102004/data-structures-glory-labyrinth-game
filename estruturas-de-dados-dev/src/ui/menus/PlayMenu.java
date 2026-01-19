package ui.menus;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import game.input.ManualPlayerInput;
import game.mode.GameAutomatic;
import game.mode.GameManual;
import game.mode.GameModeADT;
import models.Game;
import service.game.GameService;
import initializer.GameInitializer;
import models.Player;
import service.game.GameServiceADT;
import service.room.RoomService;
import service.room.RoomServiceADT;
import ui.swing.GameViewADT;
import ui.swing.SwingGameView;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * Console menu to start and configure the game.
 */
public class PlayMenu {
    private static final String MAPS_DIRECTORY = "src/resources/maps/";
    private static final String DEFAULT_MAP_PATH = "src/resources/maps/f1.json";
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Shows the main menu and starts the game.
     *
     * @throws IOException if game data cannot be loaded
     */
    public void printMenu() throws IOException {
        int gameModeChoice; int numPlayers; boolean automaticMode = false;

        String mapPath = askMapPathOrDefault();

        System.out.println("-------------- LABIRINTO DA GLORIA --------------");

        gameModeChoice = askGameMode();

        numPlayers = askNumberOfPlayers();

        if (gameModeChoice == 2)
            automaticMode = true;

        UnorderedListADT<Player> players = askPlayers(numPlayers);


        GameInitializer initializer = new GameInitializer();
        Game gameState = initializer.initializeGame(numPlayers, automaticMode, mapPath);

        RoomServiceADT roomService   = new RoomService();
        GameServiceADT gameService  = new GameService(roomService);

        gameState.setPlayerInput(new ManualPlayerInput());

        gameService.initializePlayers(gameState, players);
        gameService.printDebugMap(gameState);
        //gameService.printShortestPathFromBestEntryToTreasure(gameState);

        GameViewADT view = new SwingGameView(gameState);

        GameModeADT mode = createGameMode(gameModeChoice, gameService, view);
        mode.start(gameState);

    }

    /**
     * Asks the user to choose the game mode.
     *
     * @return selected game mode option
     */
    private int askGameMode() {

        System.out.println("Escolha o tipo de jogo:");
        System.out.println("1. Manual");
        System.out.println("2. Automático");
        System.out.print("Opção: ");

        int choiceGameMode = readValidInput();

        while (choiceGameMode < 1 || choiceGameMode > 2) {
            System.out.print("Escolha um valor (1 - 2): ");

            choiceGameMode = readValidInput();
        }

        return choiceGameMode;
    }

    /**
     * Asks the user for the number of players.
     *
     * @return number of players
     */
    private int askNumberOfPlayers() {

        System.out.print("Indique o número de jogadores (máx: 4 Jogadores): ");

        int choiceNumberOfPlayers = readValidInput();

        while (choiceNumberOfPlayers <= 1 || choiceNumberOfPlayers > 4) {
            System.out.print("Escolha um valor entre 2 e 4: ");

            choiceNumberOfPlayers = scanner.nextInt();
        }

        return choiceNumberOfPlayers;
    }

    /**
     * Asks the user for player names.
     *
     * @param numPlayers number of players
     * @return list of created players
     */
    private UnorderedListADT<Player> askPlayers(int numPlayers) {
        UnorderedListADT<Player> players = new ArrayUnorderedList<>();

        scanner.nextLine();
        String name;

        for (int i = 0; i < numPlayers; i++) {

            while (true) {
                System.out.print("Nome do jogador " + (i + 1) + ": ");

                name = scanner.nextLine().trim();

                if (name.isEmpty()) {
                    System.out.println("O nome não pode ser vazio. Tenta outra vez.");
                    continue;
                }

                if (playerNameExists(players, name)) {
                    System.out.println("Esse nome já existe. Escolhe outro.");
                    continue;
                }

                break;
            }

            players.addToRear(new Player(name));
        }

        return players;
    }

    /**
     * Creates the selected game mode.
     *
     * @param choiceGameMode chosen game mode option
     * @param gameService game service
     * @param view game view
     * @return game mode instance
     */
    private GameModeADT createGameMode(int choiceGameMode, GameServiceADT gameService,  GameViewADT view) {
        if (choiceGameMode == 1) {
            return new GameManual(gameService, view);
        } else {
            return new GameAutomatic(gameService, view);
        }
    }

    /**
     * Asks the user for a map file path.
     * If no path is provided, the default map is used.
     *
     * @return selected map path or default map path
     */
    private String askMapPathOrDefault() {
        while (true) {
            System.out.println("\nMap file name (press enter for default): " + DEFAULT_MAP_PATH);
            System.out.print("Map name: ");

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return DEFAULT_MAP_PATH;
            }

            if (!input.toLowerCase().endsWith(".json")) {
                input += ".json";
            }

            String fullPath = MAPS_DIRECTORY + input;

            File file = new File(fullPath);

            if (!file.exists() || !file.isFile()) {
                System.out.println("Map not found: " + fullPath);
                System.out.println("Try again (example: f1.json).");

                continue;
            }

            return fullPath;
        }
    }

    /**
     * Reads an integer value from the console.
     * Keeps asking until a valid number is entered.
     *
     * @return valid integer entered by the user
     */
    private int readValidInput() {
        while (!scanner.hasNextInt()) {
            System.out.print("Número inválido. Tenta outra vez: ");
            scanner.next();
        }

        return scanner.nextInt();
    }

    /**
     * Checks if a player name already exists in the list.
     *
     * @param players list of current players
     * @param name player name to check
     * @return true if the name already exists, false otherwise
     */
    private boolean playerNameExists(UnorderedListADT<Player> players, String name) {
        var playersIterator = players.iterator();

        while (playersIterator.hasNext()) {
            Player player = playersIterator.next();

            if (player.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }

        return false;
    }
}
