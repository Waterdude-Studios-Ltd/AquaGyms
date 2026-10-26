package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.Cancellable;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

@Getter
public class StartBattleEvent implements EventPayload, Cancellable {

    private boolean cancelled = false;

    /** The {@link ServerPlayer} who is the challenger. */
    private final ServerPlayer challenger;

    /** The {@link LivingEntity} who is the leader. This can be a player or NPC. */
    private final LivingEntity leader;

    /** The {@link GymData} this is in. */
    private final GymData gymData;

    public StartBattleEvent(ServerPlayer challenger, LivingEntity leader, GymData gymData) {
        this.challenger = challenger;
        this.leader = leader;
        this.gymData = gymData;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.START_BATTLE;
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
