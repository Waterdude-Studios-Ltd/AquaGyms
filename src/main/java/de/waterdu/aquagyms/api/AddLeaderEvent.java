package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;

@Getter
public class AddLeaderEvent implements EventPayload {

    /** The {@link Player} object representing the entity. */
    private final Player player;

    /** The {@link GymData} of which the player is now a leader of. */
    private final GymData data;

    public AddLeaderEvent(Player player, GymData data) {
        this.player = player;
        this.data = data;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.ADD_LEADER;
    }
}
