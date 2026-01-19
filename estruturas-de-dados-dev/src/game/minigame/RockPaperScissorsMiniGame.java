package game.minigame;

import enums.RpsMove;
import game.input.PlayerInputADT;
import models.Game;
import models.Player;
import models.Room;

import java.util.Random;

/**
 * Mini-game that implements Rock-Paper-Scissors against a bot.
 * The player must win more rounds than the bot to succeed.
 */
public class RockPaperScissorsMiniGame implements MiniGameADT {

    /** Number of rounds played in the mini-game. */
    private static final int ROUNDS = 3;

    /** Random generator used for bot choices. */
    private final Random random = new Random();

    /**
     * Returns the name of the mini-game.
     *
     * @return mini-game name
     */
    @Override
    public String getName() {
        return "Pedra/Papel/Tesoura";
    }

    /**
     * Runs the Rock-Paper-Scissors mini-game.
     *
     * @param player player who is playing the mini-game
     * @param room room where the mini-game is located
     * @param gameState current game state
     * @param input input handler used to get the player's choice
     * @return true if the player wins the mini-game, false otherwise
     */
    @Override
    public boolean play(Player player, Room room, Game gameState, PlayerInputADT input) {
        System.out.println("\n=== minigame: " + getName() + " na sala \"" + room.getName() + "\" ===");
        System.out.println("Vais jogar " + ROUNDS + " rondas contra o bot da sala.");
        System.out.println("Se ganhares mais rondas do que o bot, podes entrar!");

        int playerWins = 0;
        int botWins = 0;

        for (int round = 1; round <= ROUNDS; round++) {
            System.out.println("\n--- Ronda " + round + " ---");

            int option = input.chooseRpsOption(player, room);
            RpsMove playerMove = RpsMove.fromOption(option);
            RpsMove botMove = randomMove();

            System.out.println(player.getName() + " jogou: " + describeMove(playerMove));
            System.out.println("BOT jogou: " + describeMove(botMove));

            int result = compare(playerMove, botMove);

            if (result > 0) {
                System.out.println("Ganhaste esta ronda!");
                playerWins++;
            } else if (result < 0) {
                System.out.println("Perdeste esta ronda!");
                botWins++;
            } else {
                System.out.println("Empate nesta ronda.");
            }
        }

        System.out.println("\nResultado final: " + player.getName() + " " + playerWins + " x " + botWins + " BOT");

        if (playerWins > botWins) {
            System.out.println("Vitória no minigame! Podes entrar na sala.");
            return true;

        } else if (playerWins < botWins) {
            System.out.println("Perdeste o minigame... Ficas na sala anterior.");

            player.loseLife();
            System.out.println("Vidas restantes: " + player.getLives());

            if(player.isDead()) {
                System.out.println("Ficaste sem vidas neste minigame");
            }
            return false;

        } else {
            System.out.println("Empate geral! O bot é teimoso e não te deixa entrar.");
            return false;
        }
    }

    /**
     * Generates a random move for the bot.
     *
     * @return randomly chosen RpsMove
     */
    private RpsMove randomMove() {
        RpsMove[] values = RpsMove.values();
        return values[random.nextInt(values.length)];
    }

    /**
     * Compares two Rock-Paper-Scissors moves.
     *
     * @param m1 first move
     * @param m2 second move
     * @return positive if m1 wins, negative if m1 loses, zero if draw
     */
    private int compare(RpsMove m1, RpsMove m2) {
        if (m1 == m2) return 0;

        return switch (m1) {
            case ROCK ->  (m2 == RpsMove.SCISSORS) ? 1 : -1;
            case PAPER -> (m2 == RpsMove.ROCK)     ? 1 : -1;
            case SCISSORS -> (m2 == RpsMove.PAPER) ? 1 : -1;
        };
    }

    /**
     * Converts a RpsMove into a readable string.
     *
     * @param move move to describe
     * @return string representation of the move
     */
    private String describeMove(RpsMove move) {
        return switch (move) {
            case ROCK -> "Pedra";
            case PAPER -> "Papel";
            case SCISSORS -> "Tesoura";
        };
    }
}