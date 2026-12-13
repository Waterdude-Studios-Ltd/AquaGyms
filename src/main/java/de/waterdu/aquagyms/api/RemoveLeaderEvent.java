package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;

/**
 * Fires when a player stops being a leader of a gym.
 *
 * @param player the player
 * @param data the gym data that the player is no longer a leader of
 */
public record RemoveLeaderEvent(Player player, GymData data) implements EventPayload {

    @Override
    public Key<?> type() {
        return AquaGymsEvents.REMOVE_LEADER;
    }
}
