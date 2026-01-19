package ui.swing;

import models.Player;
import models.Room;
import models.*;
import javax.swing.*;

/**
 * Swing implementation of the game view.
 */
public class SwingGameView implements GameViewADT {

    private final GameFrame frame;

    /**
     * Creates the Swing game view.
     *
     * @param gameState current game state
     */
    public SwingGameView(Game gameState) {
        this.frame = new GameFrame(gameState);
        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    /**
     * Updates the view when a player moves.
     *
     * @param player player that moved
     * @param from previous room
     * @param to new room
     */
    @Override
    public void onPlayerMoved(Player player, Room from, Room to) {
        SwingUtilities.invokeLater(frame::refresh);
    }

    /**
     * Called when the game starts.
     *
     * @param state game state
     */
    @Override
    public void onGameStarted(Game state) {}

    /**
     * Called when the game ends.
     *
     * @param player winning player
     */
    @Override
    public void onGameEnded(Player player) {
        JOptionPane.showMessageDialog(frame, "O jogador " + player.getName() + " encontrou o tesouro!");
    }
}