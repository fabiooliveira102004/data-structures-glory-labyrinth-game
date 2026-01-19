package game.input;

import collections.lists.adt.UnorderedListADT;
import models.*;

import java.util.Iterator;
import java.util.Scanner;

/**
 * Manual input handler that reads choices directly from the player.
 * All decisions are made through console interaction.
 */
public class ManualPlayerInput implements PlayerInputADT {

    /** Scanner used to read player input from the console. */
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Lets the player choose a corridor from the available options.
     * Blocked corridors cannot be selected.
     *
     * @param player player who is making the choice
     * @param currentRoom room where the player is currently located
     * @param corridors available corridors from the current room
     * @param gameState current game state
     * @return the chosen corridor
     */
    @Override
    public Corridor chooseCorridor(Player player, Room currentRoom, UnorderedListADT<Corridor> corridors, Game gameState) {

        while (true) {

            System.out.println("\nCaminhos a partir de " + currentRoom.getName() + ":");

            int index = 0;

            Iterator<Corridor> corridorIterator = corridors.iterator();

            while (corridorIterator.hasNext()) {
                Corridor corridor = corridorIterator.next();

                Room destinationRoom = (corridor.getFrom() == currentRoom)
                        ? corridor.getTo()
                        : corridor.getFrom();

                String lockedLabel = "";

                if (corridor.isLockedByLever()) {
                    lockedLabel = " [BLOQUEADO]";
                }

                System.out.println((index + 1) + ". " +
                        currentRoom.getName() + " -> " + destinationRoom.getName() + lockedLabel);

                index++;
            }

            System.out.print("Escolha o número do caminho: ");
            int choice = scanner.nextInt();

            if (choice < 1 || choice > corridors.size()) {
                System.out.println("Opção inválida. Tenta outra vez.");

                continue;
            }

            int targetIndex = choice - 1;

            int currentIndex = 0;

            Iterator<Corridor> corridorIterator2 = corridors.iterator();

            Corridor chosen = null;

            while (corridorIterator2.hasNext()) {

                Corridor corridor = corridorIterator2.next();

                if (currentIndex == targetIndex) {
                    chosen = corridor;

                    break;
                }
                currentIndex++;
            }

            if (chosen == null) {
                System.out.println("Erro interno ao selecionar caminho. Tenta outra vez.");

                continue;
            }
            if (chosen.isLockedByLever()) {
                System.out.println("Essa passagem está bloqueada. Parece que há uma alavanca algures que a abre...");

                continue;
            }

            return chosen;
        }
    }

    /**
     * Lets the player choose one of the available levers.
     *
     * @param player player who is choosing the lever
     * @param fromRoom room the player is coming from
     * @param leverRoom room that contains the levers
     * @param leverCount number of available levers
     * @param gameState current game state
     * @return the chosen lever index
     */
    @Override
    public int chooseLever(Player player, Room fromRoom, Room leverRoom, int leverCount, Game gameState) {

        System.out.println("\nAo tentares entrar em \"" + leverRoom.getName() + "\" encontras um conjunto de alavancas.");

        System.out.println("Só UMA delas vai abrir todas as passagens desta divisão.");

        System.out.println("As outras podem não correr assim tão bem");

        System.out.println("Jogo de Intuição");

        for (int i = 1; i <= leverCount; i++) {
            System.out.println("  " + i + " - Alavanca " + i);
        }

        int choice;

        while (true) {
            System.out.print("Escolhe a alavanca (1-" + leverCount + "): ");

            choice = scanner.nextInt();

            if (choice >= 1 && choice <= leverCount) {
                return choice;
            }

            System.out.println("Opção inválida. Tenta outra vez.");
        }
    }

    /**
     * Asks the player to answer a riddle by choosing one option.
     *
     * @param player player who is answering the riddle
     * @param room room where the riddle is located
     * @param riddle riddle to be answered
     * @param gameState current game state
     * @return chosen option index
     */
    @Override
    public int answerRiddle(Player player, Room room, Riddles riddle, Game gameState) {
        System.out.println("\nEnigma na sala \"" + room.getName() + "\":");
        System.out.println(riddle.getQuestion());

        UnorderedListADT<String> options = riddle.getOptions();

        Iterator<String> optionsIterator = options.iterator();
        int index = 0;

        while (optionsIterator.hasNext()) {
            String option = optionsIterator.next();
            System.out.println("  " + (index + 1) + " - " + option);
            index++;
        }

        int choice;

        while (true) {
            System.out.print("Escolhe a opção (1-" + index + "): ");
            choice = scanner.nextInt();

            if (choice >= 1 && choice <= index) {
                return choice - 1;
            }

            System.out.println("Opção inválida. Tenta outra vez.");
        }
    }

    /**
     * Lets the player choose an option for the Rock-Paper-Scissors mini-game.
     *
     * @param player player who is playing
     * @param room room where the mini-game takes place
     * @return chosen option (1=ROCK, 2=PAPER, 3=SCISSORS)
     */
    @Override
    public int chooseRpsOption(Player player, Room room) {
        while (true) {
            System.out.println("\nMini-jogo de Pedra/Papel/Tesoura na sala \"" + room.getName() + "\"");
            System.out.println("1 - Pedra");
            System.out.println("2 - Papel");
            System.out.println("3 - Tesoura");
            System.out.print("Escolhe a tua jogada: ");

            int choice = scanner.nextInt();

            if (choice >= 1 && choice <= 3) {
                return choice;
            }

            System.out.println("Opção inválida. Escolhe 1 - Pedra, 2 - Papel ou 3 - Tesoura.");
        }
    }

    /**
     * Lets the player choose another player to swap positions with.
     *
     * @param currentPlayer player who triggered the swap
     * @param candidatesToSwap list of players that can be selected
     * @param gameState current game state
     * @return the chosen player, or null if no players are available
     */
    @Override
    public Player choosePlayerToSwap(Player currentPlayer, UnorderedListADT<Player> candidatesToSwap, Game gameState) {

        if (candidatesToSwap == null || candidatesToSwap.isEmpty()) {
            System.out.println("Não há jogadores disponíveis para trocar.");
            return null;
        }

        while (true) {
            int maxOption = printSwapPlayersMenu(candidatesToSwap);

            int choice = readOption(1, maxOption);

            Player chosen = getPlayerByIndex(candidatesToSwap, choice - 1);

            if (chosen != null) {
                return chosen;
            }

            System.out.println("Erro ao selecionar jogador, tenta outra vez.");
        }
    }

    /**
     * Reads a numeric option from the console within a valid range.
     *
     * @param minOption minimum allowed value
     * @param maxOption maximum allowed value
     * @return validated option chosen by the player
     */
    private int readOption(int minOption, int maxOption) {
        while (true) {
            System.out.print("Opção: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Por favor insere um número válido!");
                scanner.next();
                continue;
            }

            int value = scanner.nextInt();

            if (value < minOption || value > maxOption) {
                System.out.println("Opção inválida! Escolhe um número entre " + minOption + " e " + maxOption + ".");
                continue;
            }

            return value;
        }
    }

    /**
     * Prints the list of players available for swapping positions.
     *
     * @param candidatesToSwap list of players that can be chosen
     * @return number of available options
     */
    private int printSwapPlayersMenu(UnorderedListADT<Player> candidatesToSwap) {
        System.out.println("\nEvento SWITCH_POSITION_WITH_PLAYER");
        System.out.println("Escolhe o jogador com quem queres trocar de posição:");

        int index = 1;

        var iteratorPlayers = candidatesToSwap.iterator();
        while (iteratorPlayers.hasNext()) {
            Player player = iteratorPlayers.next();
            Room room = player.getCurrentRoom();
            String roomName = (room != null) ? room.getName() : "(sem sala)";

            System.out.println(" " + index + " - " + player.getName() + " [" + roomName + "]");
            index++;
        }

        return index - 1;
    }

    /**
     * Returns a player from the list based on its index.
     *
     * @param candidatesToSwap list of players
     * @param targetIndex index of the desired player
     * @return the selected player, or null if not found
     */
    private Player getPlayerByIndex(UnorderedListADT<Player> candidatesToSwap, int targetIndex) {
        int currentIndex = 0;

        var iteratorPlayers = candidatesToSwap.iterator();
        while (iteratorPlayers.hasNext()) {
            Player player = iteratorPlayers.next();

            if (currentIndex == targetIndex) {
                return player;
            }

            currentIndex++;
        }

        return null;
    }

}