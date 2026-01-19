package game.mode;

import game.core.GameController;
import game.input.ManualPlayerInput;
import game.input.PlayerInputADT;
import models.Game;
import service.event.EventService;
import service.game.GameServiceADT;
import service.report.ReportService;
import service.report.ReportServiceADT;
import ui.swing.GameViewADT;

/**
 * Game mode that allows players to make decisions manually.
 */
public class GameManual implements GameModeADT {
    /** Controller responsible for running the game logic. */
    private final GameController controller;

    /** Manual input handler used by the player. */
    private final PlayerInputADT input;

    /**
     * Creates a manual game mode.
     *
     * @param gameService service that provides game rules and helpers
     * @param view optional game view for UI callbacks
     */
    public GameManual(GameServiceADT gameService, GameViewADT view) {
        ReportServiceADT reportService = new ReportService();
        this.input = new ManualPlayerInput();

        this.controller = new GameController(
                new EventService(),
                input,
                gameService,
                view,
                reportService
        );
    }

    /**
     * Starts the game in manual mode.
     *
     * @param gameState initial game state
     */
    @Override
    public void start(Game gameState) {
        System.out.println("===== MODO MANUAL =====");

        gameState.setPlayerInput(input);

        controller.run(gameState);
    }
}