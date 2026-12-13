package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.Cancellable;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import net.minecraft.server.level.ServerPlayer;

public final class JoinQueueEvent implements EventPayload, Cancellable {

    private boolean cancelled = false;

    /** The {@link ServerPlayer} that joined the queue. */
    private final ServerPlayer player;

    /** The {@link GymData} the player queued for. */
    private final GymData gymData;

    /** The reason shown to the player as to why they couldn't queue.
     *  Cancels the event. */
    private String errorMessage;

    public JoinQueueEvent(ServerPlayer player, GymData gymData) {
        this.player = player;
        this.gymData = gymData;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        this.cancel();
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.JOIN_QUEUE;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
    }

    @Override
    public boolean cancelled() {
        return this.cancelled;
    }

    public String errorMessage() {
        return this.errorMessage;
    }
}
