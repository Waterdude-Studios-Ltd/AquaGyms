package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fires when a leader opens or closes a gym.
 *
 * @param leader the leader
 * @param player the AquaGyms data of the leader
 */
public record OpenCloseGymEvent(ServerPlayer leader, Player player) implements EventPayload {

    @Override
    public Key<?> type() {
        return AquaGymsEvents.OPEN_CLOSE_GYM;
    }
}
