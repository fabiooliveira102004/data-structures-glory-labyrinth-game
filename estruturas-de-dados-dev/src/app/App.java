package app;

import ui.menus.MainMenu;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Application entry point.
 */
public class App {

    /**
     * Starts the app
     *
     * @param args command line arguments
     * @throws IOException if an I/O error occurs
     */
    public static void main(String[] args) throws IOException {
        System.setErr(new PrintStream(OutputStream.nullOutputStream()));

        MainMenu mainMenu = new MainMenu();
        mainMenu.run();
    }
}