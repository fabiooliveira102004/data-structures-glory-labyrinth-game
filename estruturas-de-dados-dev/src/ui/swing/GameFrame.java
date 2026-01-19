package ui.swing;
import models.*;

import javax.swing.*;

/**
 * Main game window.
 */
public class GameFrame extends JFrame {

    private final MapPanel mapPanel;

    /**
     * Creates the game window.
     *
     * @param gameState current game state
     */
    public GameFrame(Game gameState) {
        super("Labirinto da Glória");

        this.mapPanel = new MapPanel(gameState);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setContentPane(mapPanel);

        pack();

        setLocationRelativeTo(null);
    }

    /**
     * Refreshes the game view.
     */
    public void refresh() {
        mapPanel.repaintMap();
    }
}