package models;

/**
 * Represents a connection between two rooms.
 */
public class Corridor {
    private final Room from;
    private final Room to;
    private Events event;
    private boolean isLockedByLever;
    private Room leverRoom;

    /**
     * Creates a corridor between two rooms.
     *
     * @param from origin room
     * @param to destination room
     */
    public Corridor(Room from, Room to) {
        this.from = from;
        this.to = to;
    }

    /**
     * Creates a corridor with an associated event.
     *
     * @param from origin room
     * @param to destination room
     * @param event event associated with the corridor
     */
    public Corridor(Room from, Room to, Events event) {
        this.from = from;
        this.to = to;
        this.event = event;
    }

    /**
     * @return origin room
     */
    public Room getFrom() {
        return from;
    }

    /*public void setFrom(String from) {
        this.from = from;
    }*/

    /**
     * @return destination room
     */
    public Room getTo() {
        return to;
    }

    /*public void setTo(String to) {
        this.to = to;
    }*/

    /**
     * @return corridor event
     */
    public Events getEvent() {
        return event;
    }

    /**
     * @param event corridor event
     */
    public void setEvent(Events event) {
        this.event = event;
    }

    /**
     * @return true if the corridor is locked by a lever
     */
    public boolean isLockedByLever() {
        return isLockedByLever;
    }

    /**
     * @param locked true to lock the corridor
     */
    public void setLockedByLever(boolean locked) {
        this.isLockedByLever = locked;
    }

    /**
     * @return room that controls the lever
     */
    public Room getLeverRoom() {
        return leverRoom;
    }

    /**
     * @param leverRoom room that controls the lever
     */
    public void setLeverRoom(Room leverRoom) {
        this.leverRoom = leverRoom;
    }

    @Override
    public String toString() {
        return "Corridor{" +
                "from='" + (from != null ? from.getName() : "null") + '\'' +
                ", to='" + (to != null ? to.getName() : "null") + '\'' +
                ", event=" + event +
                '}';
    }
}
