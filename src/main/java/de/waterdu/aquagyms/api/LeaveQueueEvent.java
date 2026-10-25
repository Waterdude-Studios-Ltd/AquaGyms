package de.waterdu.aquagyms.api;

import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Event;

@Getter
public class LeaveQueueEvent extends Event {

    /** The {@link ServerPlayer} that left the queue. */
    private final ServerPlayer player;

    public LeaveQueueEvent(ServerPlayer player) {
        this.player = player;
    }
}