package enums;

/**
 * Represents a move in the Rock-Paper-Scissors mini-game.
 */
public enum RpsMove {

    /** Rock move. */
    ROCK,

    /** Paper move. */
    PAPER,

    /** Scissors move. */
    SCISSORS;

    /**
     * Converts a numeric option into a RpsMove.
     *
     * @param option numeric option chosen by the player
     * @return corresponding RpsMove
     * @throws IllegalArgumentException if the option is invalid
     */
    public static RpsMove fromOption(int option) {
        return switch (option) {
            case 1 -> ROCK;
            case 2 -> PAPER;
            case 3 -> SCISSORS;
            default -> throw new IllegalArgumentException("Opção inválida para RpsMove: " + option);
        };
    }
}