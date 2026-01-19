package service.event;

import collections.lists.adt.UnorderedListADT;
import collections.lists.classes.arrayList.ArrayUnorderedList;
import collections.queues.adt.QueueADT;
import models.Events;
import models.Game;
import models.Player;
import models.Room;

/**
 * Handles the execution of game events.
 */
public class EventService implements EventServiceADT {

    /**
     * Applies an event to a player.
     *
     * @param player player affected by the event
     * @param gameState current game state
     * @param event event to apply
     */
    @Override
    public void applyEvent(Player player, Game gameState, Events event) {
        if (event == null) return;

        switch (event.getType()) {
            case EXTRA_TURN -> handleExtraTurn(player, gameState, event);

            case SWITCH_POSITION_WITH_PLAYER -> handleSwitchPositionWithPlayer(player, gameState, event);

            case MOVE_BACK -> handleMoveBack(player, gameState, event);

            case SWAP_POSITIONS -> handleSwapPositions(player, gameState, event);

            case BLOCK -> handleBlock(player, gameState, event);
        }
    }

    /**
     * Grants an extra turn to the player.
     *
     * @param player affected player
     * @param gameState current game state
     * @param event event data
     */
    private void handleExtraTurn(Player player, Game gameState, Events event) {
        if (!player.hasExtraTurn()) { player.grantExtraTurn(); }
    }

    /**
     * Switches the position of the current player with another player.
     *
     * @param currentPlayer player triggering the event
     * @param gameState current game state
     * @param event event data
     */
    private void handleSwitchPositionWithPlayer(Player currentPlayer, Game gameState, Events event) {
        var allPlayers = gameState.getPlayers();

        if (allPlayers == null || allPlayers.isEmpty()) {
            System.out.println("Não há jogadores suficientes para trocar de posição.");
            return;
        }

        UnorderedListADT<Player> candidatesToSwap = new ArrayUnorderedList<>();

        var iteratorPlayers = allPlayers.iterator();
        while (iteratorPlayers.hasNext()) {
            Player player = iteratorPlayers.next();
            if (player != currentPlayer && !player.isDead()) {
                candidatesToSwap.addToRear(player);
            }
        }

        if (candidatesToSwap.isEmpty()) {
            System.out.println("Não há outro jogador vivo para trocar de posição.");
            return;
        }

        var playerInput = gameState.getPlayerInput();

        if(playerInput == null){
            System.out.println("Erro: Não existe PlayerInput em Game");
        }

        Player other = playerInput.choosePlayerToSwap(currentPlayer, candidatesToSwap, gameState);

        if (other == null) {
            System.out.println("Não foi possível escolher um jogador para troca.");
            return;
        }

        Room room1 = currentPlayer.getCurrentRoom();
        Room room2 = other.getCurrentRoom();

        if (room1 != null) {
            currentPlayer.recordPreviousRoom(room1);
        }
        if (room2 != null) {
            other.recordPreviousRoom(room2);
        }

        currentPlayer.setCurrentRoom(room2);
        other.setCurrentRoom(room1);

        if (room2 != null) {
            currentPlayer.addVisitedRoom(room2);
        }
        if (room1 != null) {
            other.addVisitedRoom(room1);
        }

        System.out.println("Evento SWITCH_POSITION_WITH_PLAYER: " + currentPlayer.getName() + " troca de posição com " + other.getName() + ".");
    }

    /**
     * Moves the player back a number of rooms.
     *
     * @param player affected player
     * @param gameState current game state
     * @param event event data
     */
    private void handleMoveBack(Player player, Game gameState, Events event) {
        int numberRoomsToBack = event.getValue();
        if (numberRoomsToBack <= 0) {
            return;
        }

        Room before = player.getCurrentRoom();
        Room after  = player.moveBack(numberRoomsToBack);

        if (after == before) {
            System.out.println("O jogador " + player.getName() + " tentou recuar " + numberRoomsToBack + " salas, mas não há histórico suficiente. Continua em " + before.getName() + ".");
        } else {
            if (after != null) {
                player.addVisitedRoom(after);
            }

            System.out.println("O jogador " + player.getName() + " recua " + numberRoomsToBack + " salas: de \"" + before.getName() + "\" para \"" + after.getName() + "\".");
        }
    }

    /**
     * Rotates the positions of all players.
     *
     * @param currentPlayer player triggering the event
     * @param gameState current game state
     * @param event event data
     */
    private void handleSwapPositions(Player currentPlayer, Game gameState, Events event) {
        QueueADT<Player> queue = gameState.getTurnOrder();
        int size = queue.size();
        int total = size + 1;

        if (size == 0) {
            System.out.println("Evento SWAP_POSITIONS ignorado: só existe um jogador.");
            return;
        }

        Room[] rooms = new Room[total];
        Player[] players = new Player[total];

        players[0] = currentPlayer;
        rooms[0] = currentPlayer.getCurrentRoom();

        for (int i = 0; i < size; i++) {
            Player player = queue.dequeue();
            queue.enqueue(player);
            players[i + 1] = player;
            rooms[i + 1] = player.getCurrentRoom();
        }

        for (int i = 0; i < total; i++) {
            Player p = players[i];

            Room fromRoom = rooms[i];
            int nextIndex = (i + 1) % total;
            Room toRoom = rooms[nextIndex];

            if (fromRoom != null) {
                p.recordPreviousRoom(fromRoom);
            }

            p.setCurrentRoom(toRoom);

            if (toRoom != null) {
                p.addVisitedRoom(toRoom);
            }
        }

        System.out.println("Evento SWAP_POSITIONS: todos os jogadores trocaram de sala em ciclo.");
    }

    /**
     * Blocks the player for a number of turns.
     *
     * @param player affected player
     * @param gameState current game state
     * @param event event data
     */
    private void handleBlock(Player player, Game gameState, Events event) {
        player.blockForTurns(event.getValue());
    }

}