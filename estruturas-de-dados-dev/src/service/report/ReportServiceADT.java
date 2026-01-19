package service.report;

import models.Game;
import models.Player;
import java.io.IOException;

/**
 * Service responsible for game reports.
 */
public interface ReportServiceADT {
    /**
     * Generates a JSON report for the game.
     *
     * @param gameState final game state
     * @param winner winning player
     * @throws IOException if file writing fails
     */
    void generateReport(Game gameState, Player winner) throws IOException;
}