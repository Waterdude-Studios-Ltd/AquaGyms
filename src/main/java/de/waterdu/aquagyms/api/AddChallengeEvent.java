package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.Cancellable;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;

@Getter
public class AddChallengeEvent implements EventPayload, Cancellable {

    private boolean cancelled = false;

    /** The {@link ServerPlayer} who is the challenger. */
    private final ServerPlayer challenger;

    /** The {@link ServerPlayer} who is the leader. */
    private final ServerPlayer leader;

    /** The {@link GymData} the player queued for. */
    private final GymData gymData;

    public AddChallengeEvent(ServerPlayer challenger, ServerPlayer leader, GymData gymData) {
        this.challenger = challenger;
        this.leader = leader;
        this.gymData = gymData;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.ADD_CHALLENGE;
    }

    @Override
    public void cancel() {
        this.cancelled = true;
    }

    @Override
    public boolean cancelled() {
        return this.cancelled;
    }
}
