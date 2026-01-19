package service.event;

import models.Events;
import models.Game;
import models.Player;

/**
 * Service responsible for applying game events.
 */
public interface EventServiceADT {

    /**
     * Applies an event to a player.
     *
     * @param player player affected by the event
     * @param gameState current game state
     * @param event event to apply
     */
    void applyEvent(Player player, Game gameState, Events event);
}
