package ui.menus;

import java.io.IOException;
import java.util.Scanner;

/**
 * Main console menu of the application.
 * Allows the user to start the game, open the map editor, or exit.
 */
public class MainMenu {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Runs the main menu loop and waits for user input.
     *
     * @throws IOException if an error occurs while starting sub-menus
     */
    public void run() throws IOException {
        while (true) {
            System.out.println("\n===== MENU PRINCIPAL =====");
            System.out.println("1. Jogar");
            System.out.println("2. Gestor de Mapas");
            System.out.println("3. Sair");
            System.out.print("Opção: ");

            int option;

            while (!scanner.hasNextInt()) {
                System.out.print("Isso não é um número. Tenta outra vez: ");
                scanner.next();
            }

            option = scanner.nextInt();

            switch (option) {
                case 1 -> new PlayMenu().printMenu();
                case 2 -> new MapEditorMenu().run();
                case 3 -> {return; }
                default -> System.out.println("Opção inválida");
            }
        }
    }
}