package de.waterdu.aquagyms.api;

import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;

@Getter
public class LeaveQueueEvent implements EventPayload {

    /** The {@link ServerPlayer} that left the queue. */
    private final ServerPlayer player;

    public LeaveQueueEvent(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.LEAVE_QUEUE;
    }
}
