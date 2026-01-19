package ui.swing;

import models.Corridor;
import models.Player;
import models.Room;
import models.*;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.Iterator;

/**
 * Swing panel that draws the game map.
 */
public class MapPanel extends JPanel {

    private static final int PREFERRED_WIDTH  = 1200; //tamanho da largura da janela
    private static final int PREFERRED_HEIGHT = 800;  //tamanho da altura da janela
    private static final int ROOM_RADIUS      = 26; // raio dos circulos das salas
    private static final int PLAYER_SIZE      = 14; //tamanho dos pontos dos jogadores

    private final Game gameState;

    /**
     * Creates the map panel.
     *
     * @param gameState current game state
     */
    public MapPanel(Game gameState) {
        this.gameState = gameState;
        setPreferredSize(new Dimension(PREFERRED_WIDTH, PREFERRED_HEIGHT));
    }

    /**
     * Computes the bounding box of all rooms.
     *
     * @return rectangle that contains all rooms
     */
    private Rectangle computeRoomsBoundingBox() {
        var rooms = gameState.getRooms();

        if (rooms == null || rooms.isEmpty()) {
            return new Rectangle(0, 0, 1, 1);
        }

        Iterator<Room> iterator = rooms.iterator();
        Room firstRoom = iterator.next();

        int minX = firstRoom.getX();
        int maxX = firstRoom.getX();
        int minY = firstRoom.getY();
        int maxY = firstRoom.getY();

        while (iterator.hasNext()) {
            Room room = iterator.next();
            minX = Math.min(minX, room.getX());
            maxX = Math.max(maxX, room.getX());
            minY = Math.min(minY, room.getY());
            maxY = Math.max(maxY, room.getY());
        }

        int width  = Math.max(1, maxX - minX);
        int height = Math.max(1, maxY - minY);

        return new Rectangle(minX, minY, width, height);
    }

    /**
     * Paints the map panel.
     *
     * @param graphics graphics context
     */
    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D graphics2D = (Graphics2D) graphics;
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics2D.setColor(new Color(245, 245, 240));
        graphics2D.fillRect(0, 0, getWidth(), getHeight());

        Rectangle roomsBounds = computeRoomsBoundingBox();

        AffineTransform originalTransform = graphics2D.getTransform();

        double offsetX = getWidth()  / 2.0 - roomsBounds.getCenterX();
        double offsetY = getHeight() / 2.0 - roomsBounds.getCenterY();
        graphics2D.translate(offsetX, offsetY);

        drawCorridors(graphics2D);
        drawRooms(graphics2D);
        drawPlayers(graphics2D);

        graphics2D.setTransform(originalTransform);
    }

    /**
     * Draws all corridors between rooms.
     *
     * @param graphics graphics context
     */
    private void drawCorridors(Graphics2D graphics) {
        graphics.setStroke(new BasicStroke(1.4f));
        graphics.setColor(new Color(190, 190, 190));

        Iterator<Corridor> corridorIterator = gameState.getCorridors().iterator();

        while (corridorIterator.hasNext()) {
            Corridor corridor = corridorIterator.next();
            Room from = corridor.getFrom();
            Room to   = corridor.getTo();

            graphics.drawLine(from.getX(), from.getY(), to.getX(), to.getY());
        }
    }

    /**
     * Draws all rooms.
     *
     * @param graphics graphics context
     */
    private void drawRooms(Graphics2D graphics) {
        Iterator<Room> roomIterator = gameState.getRooms().iterator();
        graphics.setFont(graphics.getFont().deriveFont(12f));

        while (roomIterator.hasNext()) {
            Room room = roomIterator.next();

            int centerX = room.getX();
            int centerY = room.getY();
            int topLeftX = centerX - ROOM_RADIUS;
            int topLeftY = centerY - ROOM_RADIUS;

            Color roomColor = getRoomColor(room);
            graphics.setColor(roomColor);
            graphics.fillOval(topLeftX, topLeftY, ROOM_RADIUS * 2, ROOM_RADIUS * 2);

            graphics.setColor(new Color(60, 60, 60));
            graphics.drawOval(topLeftX, topLeftY, ROOM_RADIUS * 2, ROOM_RADIUS * 2);

            graphics.drawString(room.getName(), centerX - ROOM_RADIUS, topLeftY - 4);
        }
    }

    /**
     * Gets the color for a room based on its type.
     *
     * @param room room to evaluate
     * @return color for the room
     */
    private Color getRoomColor(Room room) {
        return switch (room.getType()) {
            case ENTRY -> new Color(170, 215, 170);   // verde suave
            case NORMAL -> new Color(140, 140, 150);  // cinza azulado
            default -> new Color(110, 110, 120);
        };
    }

    /**
     * Draws all players on the map.
     *
     * @param graphics graphics context
     */
    private void drawPlayers(Graphics2D graphics) {
        var players = gameState.getPlayers();
        if (players == null || players.isEmpty()) {
            return;
        }

        graphics.setFont(graphics.getFont().deriveFont(11f));

        int offsetStep = 14;
        int playerIndex = 0;

        Iterator<Player> playerIterator = players.iterator();

        while (playerIterator.hasNext()) {
            Player player = playerIterator.next();
            Room playerRoom = player.getCurrentRoom();

            if (playerRoom == null) {
                continue;
            }

            int baseX = playerRoom.getX();
            int baseY = playerRoom.getY();

            int offsetX = (playerIndex % 2 == 0 ? -1 : 1)
                    * (playerIndex / 2)
                    * offsetStep;
            int offsetY = ROOM_RADIUS + 8;

            int drawX = baseX + offsetX;
            int drawY = baseY + offsetY;

            graphics.setColor(new Color(200, 90, 90));
            graphics.fillRect(drawX - PLAYER_SIZE/2, drawY - PLAYER_SIZE/2, PLAYER_SIZE, PLAYER_SIZE);

            graphics.setColor(new Color(50, 50, 50));
            graphics.drawRect(drawX - PLAYER_SIZE/2, drawY - PLAYER_SIZE/2, PLAYER_SIZE, PLAYER_SIZE);

            graphics.drawString(player.getName(), drawX + PLAYER_SIZE, drawY + 4);

            playerIndex++;
        }
    }

    /**
     * Repaints the game map.
     */
    public void repaintMap() {
        repaint();
    }
}