package game.mode;

import game.core.GameController;
import game.input.AutomaticPlayerInput;
import game.input.PlayerInputADT;
import models.Game;
import service.event.EventService;
import service.game.GameServiceADT;
import service.report.ReportService;
import service.report.ReportServiceADT;
import ui.swing.GameViewADT;

/**
 * Game mode that runs the game automatically using BOT decisions.
 */
public class GameAutomatic implements GameModeADT {
    /** Controller responsible for running the game logic. */
    private final GameController controller;

    /** Automatic input used by the BOT player. */
    private final PlayerInputADT input;

    /**
     * Creates an automatic game mode.
     *
     * @param gameService service that provides game rules and helpers
     * @param view optional game view for UI callbacks
     */
    public GameAutomatic(GameServiceADT gameService, GameViewADT view) {
        ReportServiceADT reportService = new ReportService();
        this.input = new AutomaticPlayerInput();

        this.controller = new GameController(
                new EventService(),
                input,
                gameService,
                view,
                reportService
        );
    }

    /**
     * Starts the game in automatic mode.
     *
     * @param gameState initial game state
     */
    @Override
    public void start(Game gameState) {
        System.out.println("Automatic Game");

        gameState.setPlayerInput(input);
        controller.run(gameState);
    }
}
