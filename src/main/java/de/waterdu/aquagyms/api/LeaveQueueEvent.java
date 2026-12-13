package de.waterdu.aquagyms.api;

import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fires when a player leaves a queue.
 *
 * @param player the player
 */
public record LeaveQueueEvent(ServerPlayer player) implements EventPayload {

    @Override
    public Key<?> type() {
        return AquaGymsEvents.LEAVE_QUEUE;
    }
}
