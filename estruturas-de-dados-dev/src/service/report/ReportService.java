package service.report;

import collections.lists.adt.UnorderedListADT;
import dtos.report.*;
import logs.EventLogEntry;
import logs.LeverLogEntry;
import logs.RiddleLogEntry;
import logs.MiniGameLogEntry;
import models.Game;
import models.Player;
import models.Room;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;

/**
 * Generates a JSON report with the full game results.
 */
public class ReportService implements ReportServiceADT {

    private static final String REPORT_BASE_PATH = "src/reports/"; // caminho estático

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Generates and writes the game report to a JSON file.
     *
     * @param gameState current game state
     * @param winner player who found the treasure, or null if none
     * @throws IOException if the file cannot be written
     */
    @Override
    public void generateReport(Game gameState, Player winner) throws IOException {
        GameReportDTO reportDTO = buildReportDTO(gameState, winner);
        String json = gson.toJson(reportDTO);

        String fileName = REPORT_BASE_PATH + "report-" + System.nanoTime() + ".json";

        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
        }

        System.out.println("Relatório JSON em: " + fileName);
    }

    /**
     * Builds the main report DTO for the game.
     *
     * @param gameState current game state
     * @param winner player who won the game, or null
     * @return populated GameReportDTO
     */
    private GameReportDTO buildReportDTO(Game gameState, Player winner) {
        GameReportDTO reportDTO = new GameReportDTO();

        Room treasureRoom = gameState.getTreasureRoom();
        reportDTO.setTreasureRoom(treasureRoom != null ? treasureRoom.getName() : null);
        reportDTO.setWinner(winner != null ? winner.getName() : null);

        UnorderedListADT<Player> players = gameState.getPlayers();
        if (players == null || players.isEmpty()) {
            reportDTO.setPlayers(new PlayerReportDTO[0]);
            return reportDTO;
        }

        int playerCount = countElements(players);
        PlayerReportDTO[] playerReports = new PlayerReportDTO[playerCount];

        Iterator<Player> playerIterator = players.iterator();
        int playerIndex = 0;
        while (playerIterator.hasNext()) {
            Player player = playerIterator.next();
            playerReports[playerIndex++] = buildPlayerDTO(player);
        }

        reportDTO.setPlayers(playerReports);
        return reportDTO;
    }

    /**
     * Builds the report data for a single player.
     *
     * @param player player to convert
     * @return player report DTO
     */
    private PlayerReportDTO buildPlayerDTO(Player player) {
        PlayerReportDTO playerDTO = new PlayerReportDTO();
        playerDTO.setName(player.getName());
        playerDTO.setLivesRemaining(player.getLives());
        playerDTO.setPath(buildPath(player));
        playerDTO.setEvents(buildEventDTOs(player));
        playerDTO.setRiddles(buildRiddleDTOs(player));
        playerDTO.setMiniGames(buildMiniGameDTOs(player));
        playerDTO.setLevers(buildLeverDTOs(player));
        return playerDTO;
    }

    /**
     * Builds the path taken by a player as an array of room names.
     *
     * @param player player to read the path from
     * @return array with room names in visit order
     */
    private String[] buildPath(Player player) {
        var history = player.getPathHistory();

        if (history == null || history.isEmpty()) {
            Room currentRoom = player.getCurrentRoom();
            return new String[] { currentRoom != null ? currentRoom.getName() : "(sem sala)" };
        }

        int count = countElements(history);
        String[] pathArray = new String[count];
        int index = 0;

        Iterator<Room> roomIterator = history.iterator();
        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();
            pathArray[index++] = room.getName();
        }

        return pathArray;
    }

    /**
     * Converts player event history into DTOs.
     *
     * @param player player with event history
     * @return array of event log DTOs
     */
    private EventLogDTO[] buildEventDTOs(Player player) {
        UnorderedListADT<EventLogEntry> eventHistory = player.getEventHistory();
        if (eventHistory == null || eventHistory.isEmpty()) {
            return new EventLogDTO[0];
        }

        int eventCount = countElements(eventHistory);
        EventLogDTO[] eventDTOs = new EventLogDTO[eventCount];

        Iterator<EventLogEntry> eventIterator = eventHistory.iterator();
        int index = 0;

        while (eventIterator.hasNext()) {
            EventLogEntry eventEntry = eventIterator.next();

            EventLogDTO eventDTO = new EventLogDTO();
            eventDTO.setFromRoom(eventEntry.getFromRoom());
            eventDTO.setToRoom(eventEntry.getToRoom());
            eventDTO.setType(eventEntry.getType());
            eventDTO.setValue(eventEntry.getValue());

            eventDTOs[index++] = eventDTO;
        }

        return eventDTOs;
    }

    /**
     * Converts player riddle history into DTOs.
     *
     * @param player player with riddle history
     * @return array of riddle log DTOs
     */
    private RiddleLogDTO[] buildRiddleDTOs(Player player) {
        UnorderedListADT<RiddleLogEntry> riddleHistory = player.getRiddleHistory();
        if (riddleHistory == null || riddleHistory.isEmpty()) {
            return new RiddleLogDTO[0];
        }

        int riddleCount = countElements(riddleHistory);
        RiddleLogDTO[] riddleDTOs = new RiddleLogDTO[riddleCount];

        Iterator<RiddleLogEntry> riddleIterator = riddleHistory.iterator();
        int index = 0;

        while (riddleIterator.hasNext()) {
            RiddleLogEntry riddleEntry = riddleIterator.next();

            RiddleLogDTO riddleDTO = new RiddleLogDTO();
            riddleDTO.setRoomName(riddleEntry.getRoomName());
            //riddleDTO.setRiddleId(riddleEntry.getRiddleId());
            riddleDTO.setQuestion(riddleEntry.getQuestion());
            riddleDTO.setSolved(riddleEntry.isSolved());

            riddleDTOs[index++] = riddleDTO;
        }

        return riddleDTOs;
    }

    /**
     * Converts player mini-game history into DTOs.
     *
     * @param player player with mini-game history
     * @return array of mini-game log DTOs
     */
    private MiniGameLogDTO[] buildMiniGameDTOs(Player player) {
        UnorderedListADT<MiniGameLogEntry> miniGameHistory = player.getMiniGameHistory();
        if (miniGameHistory == null || miniGameHistory.isEmpty()) {
            return new MiniGameLogDTO[0];
        }

        int miniGameCount = countElements(miniGameHistory);
        MiniGameLogDTO[] miniGameDTOs = new MiniGameLogDTO[miniGameCount];

        Iterator<MiniGameLogEntry> miniGameIterator = miniGameHistory.iterator();
        int index = 0;

        while (miniGameIterator.hasNext()) {
            MiniGameLogEntry miniGameEntry = miniGameIterator.next();

            MiniGameLogDTO miniGameDTO = new MiniGameLogDTO();
            miniGameDTO.setRoomName(miniGameEntry.getRoomName());
            miniGameDTO.setMiniGameName(miniGameEntry.getMiniGameName());
            miniGameDTO.setWon(miniGameEntry.isWon());

            miniGameDTOs[index++] = miniGameDTO;
        }

        return miniGameDTOs;
    }

    /**
     * Converts player lever history into DTOs.
     *
     * @param player player with lever history
     * @return array of lever log DTOs
     */
    private LeverLogDTO[] buildLeverDTOs(Player player) {
        UnorderedListADT<LeverLogEntry> leverHistory = player.getLeverHistory();
        if (leverHistory == null || leverHistory.isEmpty()) {
            return new LeverLogDTO[0];
        }

        int leverCount = countElements(leverHistory);
        LeverLogDTO[] leverDTOs = new LeverLogDTO[leverCount];

        Iterator<LeverLogEntry> leverIterator = leverHistory.iterator();
        int index = 0;

        while (leverIterator.hasNext()) {
            LeverLogEntry leverEntry = leverIterator.next();

            LeverLogDTO leverDTO = new LeverLogDTO();
            leverDTO.setRoomName(leverEntry.getRoomName());

            leverDTOs[index++] = leverDTO;
        }

        return leverDTOs;
    }

    /**
     * Counts the number of elements in an iterable collection.
     *
     * @param collection iterable to count
     * @param <T> element type
     * @return number of elements, or 0 if null
     */
    private <T> int countElements(Iterable<T> collection) {
        if (collection == null) {
            return 0;
        }

        int count = 0;
        Iterator<T> iterator = collection.iterator();

        while (iterator.hasNext()) {
            iterator.next();
            count++;
        }

        return count;
    }
}