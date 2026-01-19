package game.core;

import collections.lists.adt.UnorderedListADT;
import collections.queues.adt.QueueADT;
import enums.EventType;
import game.input.PlayerInputADT;
import models.*;
import service.event.EventServiceADT;
import service.game.GameServiceADT;
import service.report.ReportServiceADT;
import ui.swing.GameViewADT;
import java.io.IOException;
import java.util.Random;

/**
 * Main game loop controller.
 * <p>
 * Manages turns, movement, corridor events, lever checks, riddles, mini-games and end of game.
 */
public class GameController {

    private final EventServiceADT eventService;
    private final PlayerInputADT playerInput;
    private final GameServiceADT gameService;
    private final Random random = new Random();
    private final GameViewADT gameView;
    private final ReportServiceADT reportService;
    private Player extraTurnPlayer;
    private int initialPlayersCount;

    /**
     * Creates a new game controller with all required services.
     *
     * @param eventService service that applies corridor events
     * @param playerInput input handler (manual or automatic choices)
     * @param gameService game rules and helper operations
     * @param gameView optional UI callbacks
     * @param reportService service used to generate the final JSON report
     */
    public GameController(EventServiceADT eventService, PlayerInputADT playerInput, GameServiceADT gameService, GameViewADT gameView, ReportServiceADT reportService) {
        this.eventService = eventService;
        this.playerInput = playerInput;
        this.gameService = gameService;
        this.gameView = gameView;
        this.reportService = reportService;
    }

    /**
     * Runs the match until a player finds the treasure or the game ends.
     *
     * @param gameState current game state (players, rooms, corridors, turn order)
     */
    public void run(Game gameState) {

        Player winner = null;

        notifyGameStarted(gameState);

        initInitialPlayersCount(gameState);

        QueueADT<Player> turnOrder = gameState.getTurnOrder();

        boolean gameOver = false;

        while (!gameOver) {

            if (handleNoPlayersAvailable(turnOrder)) {
                System.out.println("Não há jogadores na fila de turnos. Jogo terminado.");
                break;
            }

            Player currentPlayer = handleGetNextPlayer(turnOrder);

            if (handleBlockedPlayer(currentPlayer, turnOrder)) {
                continue;
            }

            Room currentRoom = currentPlayer.getCurrentRoom();
            handleCurrentRoom(currentPlayer, currentRoom);

            // mostra apenas corredores não bloqueados
            UnorderedListADT<Corridor> availableCorridors = gameService.getAvailableCorridorsFrom(gameState, currentRoom);

            //UnorderedListADT<Corridor> availableCorridors = gameService.getCorridorsFrom(gameState, currentRoom);

            if (handleNoAvailableCorridors(availableCorridors, turnOrder, currentPlayer)) {
                continue;
            }

            //escolher corredor
            Corridor chosenCorridor = playerInput.chooseCorridor(currentPlayer, currentRoom, availableCorridors, gameState);
            Room destination = gameService.getDestinationRoomForCorridor(currentRoom, chosenCorridor);

            if (destination == null) {
                handleInvalidDestination(turnOrder, currentPlayer);
                continue;
            }

            if (handleCorridorEvent(gameState, currentPlayer, currentRoom, destination, chosenCorridor, turnOrder)) {
                continue;
            }

            if (!handleLeverPhase(gameState, currentPlayer, currentRoom, destination, turnOrder)) {
                continue;
            }

            //enigmas
            if (!handleRiddlePhase(gameState, currentPlayer, currentRoom, destination, turnOrder)) {

                if (currentPlayer.isDead()) {
                    if (handlePlayerDeathAndCheckGameOver(gameState, currentPlayer)) {
                        gameOver = true;
                        break;
                    }
                }

                continue;
            }

            //minigames
            if (!handleMiniGamePhase(gameState, currentPlayer, currentRoom, destination, turnOrder)) {

                if(currentPlayer.isDead()) {

                    if(handlePlayerDeathAndCheckGameOver(gameState, currentPlayer)) {
                        gameOver = true;
                        break;
                    }
                }

                continue;
            }

            handleCheckRoomConfiguration(destination);

            handleMovePlayerToDestination(currentPlayer, currentRoom, destination);

            handleNotifyPlayerMoved(currentPlayer, currentRoom, destination);

            handlePrintPlayerPath(currentPlayer);

            Room treasureRoom = gameState.getTreasureRoom();

            if(destination == treasureRoom) {
                winner = handleTreasureFound(gameState, currentPlayer, destination);
                gameOver = true;
            } else {
                handleTurnEndWithoutTreasure(currentPlayer, turnOrder);
            }

        }

        handleGenerateReport(gameState, winner);
    }

    /**
     * Notifies the UI that the game has started (if a view exists).
     *
     * @param gameState current game state
     */
    private void notifyGameStarted(Game gameState) {
        if (gameView != null) {
            gameView.onGameStarted(gameState);
        }
    }

    /**
     * Stores the initial number of players for end-game checks.
     *
     * @param gameState current game state
     */
    private void initInitialPlayersCount(Game gameState) {
        if (gameState.getPlayers() != null) {
            initialPlayersCount = gameState.getPlayers().size();
        } else {
            initialPlayersCount = 0;
        }
    }

    /**
     * Checks if there are no players available to play a turn.
     *
     * @param turnOrder queue with the next players to play
     * @return true if there is nobody in the queue and no extra-turn player
     */
    private boolean handleNoPlayersAvailable(QueueADT<Player> turnOrder) {
        return turnOrder.isEmpty() && extraTurnPlayer == null;
    }

    /**
     * Gets the next player to play, prioritizing an extra-turn player.
     *
     * @param turnOrder queue with the next players
     * @return the player that should play now
     */
    private Player handleGetNextPlayer(QueueADT<Player> turnOrder) {
        if (extraTurnPlayer != null) {
            Player currentPlayer = extraTurnPlayer;
            extraTurnPlayer = null;

            System.out.println("\n-----------------------------------------");
            System.out.println("JOGADA EXTRA para o jogador: " + currentPlayer.getName());

            return currentPlayer;
        }

        Player currentPlayer = turnOrder.dequeue();

        System.out.println("\n-----------------------------------------");
        System.out.println("É a vez do jogador: " + currentPlayer.getName());

        return currentPlayer;
    }

    /**
     * Handles a blocked player: reduces blocked turns and skips the current turn.
     *
     * @param currentPlayer player whose turn is being processed
     * @param turnOrder queue to place the player back at the end
     * @return true if the player was blocked and the turn was skipped
     */
    private boolean handleBlockedPlayer(Player currentPlayer, QueueADT<Player> turnOrder) {
        if (!currentPlayer.isBlocked()) {
            return false;
        }

        System.out.println("O jogador " + currentPlayer.getName() + " está bloqueado e perde este turno.");

        currentPlayer.decrementBlockedTurns();

        currentPlayer.clearExtraTurn();

        // voltar para o fim da fila
        turnOrder.enqueue(currentPlayer);

        return true;
    }

    /**
     * Prints the current room information for the player.
     *
     * @param currentPlayer current player
     * @param currentRoom room where the player is now
     */
    private void handleCurrentRoom(Player currentPlayer, Room currentRoom) {
        System.out.println("Sala atual: " + currentRoom.getName() + " (" + currentRoom.getType() + ")");
    }

    /**
     * Handles the case where the player has no available corridors to move through.
     *
     * @param availableCorridors list of corridors the player can use
     * @param turnOrder queue to put the player back at the end
     * @param currentPlayer current player
     * @return true if there are no available corridors and the turn should end
     */
    private boolean handleNoAvailableCorridors(UnorderedListADT<Corridor> availableCorridors, QueueADT<Player> turnOrder, Player currentPlayer) {
        if (availableCorridors.isEmpty()) {
            System.out.println("Não há movimentos possíveis a partir desta sala (todos os corredores estão bloqueados).");

            turnOrder.enqueue(currentPlayer);

            return true;
        }

        return false;
    }

    /**
     * Handles an invalid destination (internal error) and ends the player's turn.
     *
     * @param turnOrder queue to put the player back at the end
     * @param currentPlayer current player
     */
    private void handleInvalidDestination(QueueADT<Player> turnOrder, Player currentPlayer) {
        System.out.println("Erro interno: não foi possível determinar a sala de destino. Turno ignorado.");
        turnOrder.enqueue(currentPlayer);
    }

    /**
     * Applies a corridor event (if present) and decides if the turn ends.
     *
     * @param gameState current game state
     * @param currentPlayer current player
     * @param currentRoom room where the player started this move
     * @param destination destination room for the chosen corridor
     * @param chosenCorridor corridor chosen by the player
     * @param turnOrder turn queue to reinsert the player when needed
     * @return true if an event was applied and the rest of the turn should be skipped
     */
    private boolean handleCorridorEvent(Game gameState, Player currentPlayer, Room currentRoom, Room destination, Corridor chosenCorridor, QueueADT<Player> turnOrder) {
        Events events = chosenCorridor.getEvent();

        if (events == null) {
            return false;
        }

        System.out.println("Evento neste corredor: " + events.getType() + (events.getValue() != 0 ? " (" + events.getValue() + ")" : ""));

        Room beforeEventRoom = currentPlayer.getCurrentRoom();

        //logs
        currentPlayer.addEventLog(new logs.EventLogEntry(currentRoom.getName(), destination.getName(), events.getType(), events.getValue()));

        eventService.applyEvent(currentPlayer, gameState, events);
        chosenCorridor.setEvent(null);

        Room afterEventRoom = currentPlayer.getCurrentRoom();

        if (afterEventRoom != null && afterEventRoom != beforeEventRoom) {
            currentPlayer.setCurrentRoom(afterEventRoom);
            currentPlayer.addVisitedRoom(afterEventRoom);

            handleNotifyPlayerMoved(currentPlayer, beforeEventRoom, afterEventRoom);
        }

        if (events.getType() != EventType.EXTRA_TURN) {

            if (!currentPlayer.hasExtraTurn()) {
                turnOrder.enqueue(currentPlayer);
            } else {
                currentPlayer.clearExtraTurn();
            }

            return true;
        }

        return false;
    }

    /**
     * Handles the lever phase when entering a room with a lever.
     *
     * @param gameState current game state
     * @param currentPlayer current player
     * @param fromRoom room the player is coming from
     * @param destination destination room the player wants to enter
     * @param turnOrder turn queue to reinsert the player when needed
     * @return true if the player is allowed to continue the turn, false if the turn ends here
     */
    private boolean handleLeverPhase(Game gameState, Player currentPlayer, Room fromRoom, Room destination, QueueADT<Player> turnOrder) {

        if (!destination.hasLever() || destination.isLeverActivated()) {
            return true;
        }

        boolean success = handleLeverGame(currentPlayer, fromRoom, destination, gameState);

        if (success) {
            return true;
        }

        System.out.println("Não conseguiste entrar em " + destination.getName() + ".");

        if (currentPlayer.hasExtraTurn()) {
            System.out.println("O jogador " + currentPlayer.getName() + " mantém uma jogada extra!");

            currentPlayer.clearExtraTurn();

            extraTurnPlayer = currentPlayer;
        } else {
            turnOrder.enqueue(currentPlayer);
        }

        return false;
    }

    /**
     * Runs the lever guessing game for a lever room.
     *
     * @param player current player
     * @param fromRoom room the player is coming from
     * @param leverRoom room that contains the lever
     * @param gameState current game state
     * @return true if the player chose the correct lever, false otherwise
     */
    private boolean handleLeverGame(Player player, Room fromRoom, Room leverRoom, Game gameState) {

        var corridorsFromLeverRoom = gameService.getCorridorsFrom(gameState, leverRoom);

        int corridorLockedCount = 0;

        var corridorIterator = corridorsFromLeverRoom.iterator();

        while (corridorIterator.hasNext()) {
            Corridor corrridor = corridorIterator.next();
            Room from = corrridor.getFrom();
            Room to = corrridor.getTo();

            if (corrridor.isLockedByLever()) {
                corridorLockedCount++;
            }
        }

        if (corridorLockedCount <= 0) {
            System.out.println("Esta divisão tem uma alavanca, mas não parece ligada a nenhuma passagem...");

            return gameService.activateLever(gameState, leverRoom);
        }

        int leverCount = Math.max(corridorLockedCount, 2);

        int correctLever = 1 + random.nextInt(leverCount);

        int choice = playerInput.chooseLever(player, fromRoom, leverRoom, leverCount, gameState);

        if (choice == correctLever) {
            System.out.println("Acertaste na alavanca! Ouvem-se as portas a raspar, a rodar e a abrir...");

            gameService.activateLever(gameState, leverRoom);

            player.addLeverLog(new logs.LeverLogEntry(leverRoom.getName()));

            return true;
        } else {
            System.out.println("Alavanca errada! Um mecanismo oculto empurra-te de volta para \"" + fromRoom.getName() + "\".");

            return false;
        }
    }

    /**
     * Handles the riddle phase when entering a room with riddles.
     *
     * @param gameState current game state
     * @param currentPlayer current player
     * @param fromNode room the player is coming from
     * @param toNode destination room
     * @param turnOrder turn queue to reinsert the player when needed
     * @return true if the player can continue the turn, false if the turn ends here
     */
    private boolean handleRiddlePhase(Game gameState, Player currentPlayer, Room fromNode, Room toNode, QueueADT<Player> turnOrder) {

        if (!toNode.hasRiddles()) {
            return true;
        }

        boolean solved = handleRiddle(currentPlayer, fromNode, toNode, gameState);

        if (solved) {
            return true;
        }

        System.out.println("Não conseguiste resolver o enigma da sala " + toNode.getName() + ".");

        if (currentPlayer.isDead()) {
            return false;
        }

        if (currentPlayer.hasExtraTurn()) {
            System.out.println("Mesmo com jogada extra, o enigma mantém-se afastado desta sala");
            currentPlayer.clearExtraTurn();
            extraTurnPlayer = currentPlayer;

        } else {
            turnOrder.enqueue(currentPlayer);
        }

        return false;
    }

    /**
     * Asks the player a riddle and applies the result (success or life loss).
     *
     * @param player current player
     * @param fromNode room the player is coming from
     * @param toNode room that contains the riddle
     * @param gameState current game state
     * @return true if the riddle was solved, false otherwise
     */
    private boolean handleRiddle(Player player, Room fromNode, Room toNode, Game gameState) {
        if (!toNode.hasRiddles()) {
            return true;
        }

        Riddles riddles = toNode.getRiddles().first();

        int answerIndex = playerInput.answerRiddle(player, toNode, riddles, gameState);

        boolean solved = (answerIndex == riddles.getCorrectIndex());

        //logs
        player.addRiddleLog(new logs.RiddleLogEntry(toNode.getName(), riddles.getId(), riddles.getQuestion(), solved));

        if (solved) {
            System.out.println("Resposta certa! O enigma foi resolvido com sucesso da sala " + toNode.getName());

            toNode.getRiddles().removeFirst();

            return true;
        } else {
            System.out.println("Reposta errada! Terás de tentar novamente noutra oportunidade!");

            player.loseLife();

            System.out.println("O " + player.getName() + " perdeu uma vida, vidas restantes: " + player.getLives());

            if(player.isDead()) {
                System.out.println("Ficaste sem vidas! :(");
            }

            return false;
        }
    }

    /**
     * Handles the mini-game phase when entering a room with mini-games.
     *
     * @param gameState current game state
     * @param currentPlayer current player
     * @param currentRoom room the player is coming from
     * @param destination destination room
     * @param turnOrder turn queue to reinsert the player when needed
     * @return true if the player can continue the turn, false if the turn ends here
     */
    private boolean handleMiniGamePhase(Game gameState, Player currentPlayer, Room currentRoom, Room destination, QueueADT<Player> turnOrder) {

        if (!destination.hasMiniGames()) {
            return true;
        }

        var miniGame = destination.getNextMiniGame();

        boolean won = miniGame.play(currentPlayer, destination, gameState, playerInput);

        currentPlayer.addMiniGameLog(new logs.MiniGameLogEntry(destination.getName(), miniGame.getName(), won));

        if (!won) {
            System.out.println("O mini-jogo falhou, continuas na sala \"" + currentRoom.getName() + "\".");

            if (currentPlayer.isDead()) {
                return false;
            }

            if (currentPlayer.hasExtraTurn()) {
                currentPlayer.clearExtraTurn();
                extraTurnPlayer = currentPlayer;
            } else {
                turnOrder.enqueue(currentPlayer);
            }

            return false;

        } else {
            destination.removeMiniGame(miniGame);
            return true;
        }
    }

    /**
     * Handles a player's death and checks if the game should end.
     *
     * @param gameState current game state
     * @param currentPlayer player that just died
     * @return true if the game should end, false otherwise
     */
    private boolean handlePlayerDeathAndCheckGameOver(Game gameState, Player currentPlayer) {

        System.out.println("O jogador " + currentPlayer.getName() + " ficou sem vidas e faleceu");

        int alive = handleCountAlivePlayers(gameState);

        if (initialPlayersCount <= 2) {
            System.out.println("Como só havia " + initialPlayersCount + " jogadores, o jogo terminou.");
            return true;
        } else if (alive == 0) {
            System.out.println("Todos os jogadores morreram, jogo terminado sem vencedor");
            return true;
        }

        return false;
    }

    /**
     * Prints the player's current path history.
     *
     * @param player current player
     */
    private void handlePrintPlayerPath(Player player) {
        System.out.print("Caminho do jogador " + player.getName() + ": ");

        var history = player.getPathHistory();

        if (history == null || history.isEmpty()) {
            Room current = player.getCurrentRoom();
            if (current != null) {
                System.out.println(current.getName());
            } else {
                System.out.println("(sem caminho ainda)");
            }
            return;
        }

        var it = history.iterator();
        Room last = null;

        while (it.hasNext()) {
            Room r = it.next();
            System.out.print(r.getName());
            last = r;
            if (it.hasNext()) {
                System.out.print(" -> ");
            }
        }

        // se a sala atual ainda não está no fim do histórico, acrescenta
        Room current = player.getCurrentRoom();
        if (current != null && current != last) {
            System.out.print(" -> " + current.getName());
        }

        System.out.println();
    }

    /**
     * Counts how many players are still alive.
     *
     * @param gameState current game state
     * @return number of alive players
     */
    private int handleCountAlivePlayers(Game gameState) {
        int alive = 0;

        var players = gameState.getPlayers();

        if (players == null || players.isEmpty()) return 0;

        var iteratorPlayers = players.iterator();

        while (iteratorPlayers.hasNext()) {
            Player player = iteratorPlayers.next();

            if (player.isAlive()) {
                alive++;
            }
        }
        return alive;
    }

    /**
     * Prints a warning if the room configuration is inconsistent.
     *
     * @param destination room to validate
     */
    private void handleCheckRoomConfiguration(Room destination) {
        if (destination.hasLever() && destination.hasRiddles()) {
            System.out.println("ERRO : Sala " + destination.getName() + " tem alavanca e enigma ao mesmo tempo.");
        }
    }

    /**
     * Moves the player to the destination room and updates basic tracking.
     *
     * @param currentPlayer current player
     * @param currentRoom room the player is coming from
     * @param destination destination room
     */
    private void handleMovePlayerToDestination(Player currentPlayer, Room currentRoom, Room destination) {
        currentPlayer.recordPreviousRoom(currentRoom);

        System.out.println("O jogador " + currentPlayer.getName() + " move-se para: " + destination.getName());

        currentPlayer.setCurrentRoom(destination);
        currentPlayer.addVisitedRoom(destination);
    }

    /**
     * Notifies the UI that a player moved.
     *
     * @param player player that moved
     * @param from previous room
     * @param to new room
     */
    private void handleNotifyPlayerMoved(Player player, Room from, Room to) {
        if (gameView != null) {
            gameView.onPlayerMoved(player, from, to);
        }
    }

    /**
     * Handles the end of the game when a player reaches the treasure room.
     *
     * @param gameState current game state
     * @param currentPlayer player who found the treasure
     * @param destination treasure room
     * @return the winner player
     */
    private Player handleTreasureFound(Game gameState, Player currentPlayer, Room destination) {
        System.out.println("O jogador " + currentPlayer.getName() + " encontrou o TESOURO na sala \"" + destination.getName() + "\"!");
        System.out.println("Fim de jogo. parabéns!");

        if (gameView != null) {
            gameView.onGameEnded(currentPlayer);
        }

        return currentPlayer;
    }

    /**
     * Ends the turn when the treasure was not found, handling extra turns if needed.
     *
     * @param currentPlayer current player
     * @param turnOrder turn queue to reinsert the player when needed
     */
    private void handleTurnEndWithoutTreasure(Player currentPlayer, QueueADT<Player> turnOrder) {

        if (currentPlayer.hasExtraTurn()) {
            System.out.println("O jogador " + currentPlayer.getName() + " ganhou uma jogada extra!");

            currentPlayer.clearExtraTurn();

            extraTurnPlayer = currentPlayer;

        } else {
            turnOrder.enqueue(currentPlayer);
        }
    }

    /**
     * Generates the JSON report.
     *
     * @param gameState final game state
     * @param winner winner player
     */
    private void handleGenerateReport(Game gameState, Player winner) {
        try {
            if (reportService != null) {
                reportService.generateReport(gameState, winner);
            }

        } catch (IOException exception) {
            System.out.println("Erro ao criar JSON do relatório: " + exception.getMessage());
        }
    }

}
