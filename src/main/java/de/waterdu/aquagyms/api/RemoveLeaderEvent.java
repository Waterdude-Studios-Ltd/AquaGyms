package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;

public class RemoveLeaderEvent implements EventPayload {

    /** The {@link Player} object representing the entity. */
    private final Player player;

    /** The {@link GymData} of which the player is no longer a leader of. */
    private final GymData data;

    public RemoveLeaderEvent(Player player, GymData data) {
        this.player = player;
        this.data = data;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.REMOVE_LEADER;
    }

    public Player player() {
        return this.player;
    }
}
