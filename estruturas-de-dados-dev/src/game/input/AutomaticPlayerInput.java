package game.input;

import collections.lists.adt.UnorderedListADT;
import helpers.network.HelperNetworkADT;
import models.*;

import java.util.Iterator;
import java.util.Random;

/**
 * Automatic input handler (BOT) that selects actions without user interaction.
 * It tries to move towards the treasure using path weights when possible.
 */
public class AutomaticPlayerInput implements PlayerInputADT {

    /** Random generator used for automatic choices when needed. */
    private final Random random = new Random();

    /**
     * Chooses the next corridor to move through.
     * If the network and treasure exist, prefers the corridor with the best total cost to the treasure.
     * Otherwise, it falls back to a random corridor.
     *
     * @param player player who is making the move
     * @param currentRoom room where the player is currently located
     * @param corridors available corridors from the current room
     * @param gameState current game state (used to access network and treasure)
     * @return the chosen corridor, or null if no corridors are available
     */
    @Override
    public Corridor chooseCorridor(Player player, Room currentRoom, UnorderedListADT<Corridor> corridors, Game gameState) {

        if (corridors == null || corridors.isEmpty()) {
            return null;
        }

        HelperNetworkADT<Room> network = gameState.getNetwork();
        Room treasure = gameState.getTreasureRoom();

        if (network == null || treasure == null) {
            return chooseRandomCorridor(player, currentRoom, corridors);
        }

        /*Room previousRoom = null;
        if (player.getPath() != null && !player.getPath().isEmpty()) {
            previousRoom = player.getPath().peek();
        }*/

        Corridor bestCorridor = null;
        double bestDistance = Double.POSITIVE_INFINITY;

        Iterator<Corridor> corridorIterator = corridors.iterator();

        System.out.println();
        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();
            //Room to = corridor.getTo();

            if (/*to.isLeverActivated() || */corridor.isLockedByLever()) {
                continue;
            }

            Room destination;
            if (corridor.getFrom() == currentRoom) {
                destination = corridor.getTo();
            } else if (corridor.getTo() == currentRoom) {
                destination = corridor.getFrom();
            } else {
                continue;
            }

            if (destination == null) {
                continue;
            }

            /*if (previousRoom != null
                    && destination == previousRoom
                    && corridors.size() > 1) {
                continue;
            }*/

            double corridorWeight = network.getEdgeWeight(currentRoom, destination);

            double distanceToTreasure = network.shortestPathWeight(destination, treasure);

            if (distanceToTreasure == Double.POSITIVE_INFINITY) {
                continue;
            }

            double totalDistance = corridorWeight + distanceToTreasure;

            StringBuilder sb = new StringBuilder();
            sb.append(currentRoom.getName());

            if (destination == treasure) {
                sb.append(" -> ").append(treasure.getName());
            } else {
                Iterator<Room> pathIt = network.iteratorShortestPath(destination, treasure);
                while (pathIt.hasNext()) {
                    Room step = pathIt.next();
                    sb.append(" -> ").append(step.getName());
                }
            }

            String fullPath = sb.toString();

            System.out.println(
                    "Caminho Possivel: " + fullPath + " (distance = " + totalDistance + ")"
            );

            if (totalDistance < bestDistance) {
                bestDistance = totalDistance;
                bestCorridor = corridor;
            }
        }
        System.out.println();

        if (bestCorridor == null) {
            return chooseRandomCorridor(player, currentRoom, corridors);
        }

        Room dest = (bestCorridor.getFrom() == currentRoom)
                ? bestCorridor.getTo()
                : bestCorridor.getFrom();

        System.out.println(player.getName() + " escolheu corredor "
                + currentRoom.getName() + " -> " + (dest != null ? dest.getName() : "?")
                + " (distance = " + bestDistance + ")");

        return bestCorridor;
    }

    /**
     * Chooses a random corridor from the given list.
     *
     * @param player player who is making the move
     * @param currentRoom room where the player is currently located
     * @param corridors list of available corridors
     * @return a randomly selected corridor
     */
    private Corridor chooseRandomCorridor(Player player, Room currentRoom, UnorderedListADT<Corridor> corridors) {
        int size = corridors.size();
        int targetIndex = random.nextInt(size);

        int currentIndex = 0;
        Iterator<Corridor> corridorIterator = corridors.iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();

            if (currentIndex == targetIndex) {

                Room dest = (corridor.getFrom() == currentRoom)
                        ? corridor.getTo()
                        : corridor.getFrom();

                System.out.println(player.getName() + " escolheu corredor "
                        + currentRoom.getName() + " -> "
                        + (dest != null ? dest.getName() : "?"));

                return corridor;
            }
            currentIndex++;
        }
        return corridors.iterator().next();
    }

    /**
     * Picks a lever index at random.
     *
     * @param player player who is choosing
     * @param fromRoom room the player is coming from
     * @param leverRoom room that contains the levers
     * @param leverCount number of levers available to choose from
     * @param gameState current game state
     * @return a lever choice between 1 and leverCount (inclusive)
     */
    @Override
    public int chooseLever(Player player, Room fromRoom, Room leverRoom, int leverCount, Game gameState) {

        int choice = 1 + random.nextInt(leverCount);
        System.out.println( player.getName() + " escolhe alavanca " + choice + " na sala " + leverRoom.getName());
        return choice;
    }

    /**
     * Answers a riddle by picking a random option.
     *
     * @param player player who is answering
     * @param room room where the riddle is asked
     * @param riddle the riddle to answer
     * @param gameState current game state
     * @return the chosen option index (0-based)
     */
    @Override
    public int answerRiddle(Player player, Room room, Riddles riddle, Game gameState) {
        int optionsCount = riddle.getOptions().size();
        int choiceIndex = random.nextInt(optionsCount);
        System.out.println(player.getName() + " responde ao enigma \"" + riddle.getQuestion() + "\" com opção " + (choiceIndex + 1));
        return choiceIndex;
    }

    /**
     * Chooses a Rock/Paper/Scissors option at random.
     *
     * @param player player who is choosing
     * @param room room where the mini-game is played
     * @return the chosen option number (1=ROCK, 2=PAPER, 3=SCISSORS)
     */
    @Override
    public int chooseRpsOption(Player player, Room room) {
        int choice = 1 + random.nextInt(3);
        System.out.println(player.getName() + " escolhe (ROCK/PAPER/SCISSORS) opção " + choice);
        return choice;
    }

    /**
     * Chooses a random player from the candidates list to swap positions with.
     *
     * @param currentPlayer player who triggered the swap
     * @param candidatesToSwap list of players that can be selected
     * @param gameState current game state
     * @return the selected player, or null if there are no candidates
     */
    @Override
    public Player choosePlayerToSwap(Player currentPlayer, UnorderedListADT<Player> candidatesToSwap, Game gameState) {

        if (candidatesToSwap == null || candidatesToSwap.isEmpty()) {
            System.out.println("Não há jogadores para trocar.");
            return null;
        }

        int size = candidatesToSwap.size();
        int targetIndex = random.nextInt(size);

        int index = 0;
        var iteratorPlayers = candidatesToSwap.iterator();

        while (iteratorPlayers.hasNext()) {
            Player player = iteratorPlayers.next();
            if (index == targetIndex) {
                System.out.println(currentPlayer.getName() + " vai trocar posição com " + player.getName());
                return player;
            }

            index++;
        }
        return null;
    }
}