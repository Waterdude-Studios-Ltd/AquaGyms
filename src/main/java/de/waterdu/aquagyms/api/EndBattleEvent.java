package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.GymResult;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

@Getter
public class EndBattleEvent implements EventPayload {

    /** The {@link ServerPlayer} who is the challenger. */
    private final ServerPlayer challenger;

    /** The {@link GymResult} of the challenger. */
    private final GymResult results;

    /** The {@link LivingEntity} who is the leader. This can be a player or NPC. */
    private final LivingEntity leader;

    /** The {@link GymData} this is in. */
    private final GymData gymData;

    /** Whether this battle ended with an error or not. */
    private final boolean abnormal;

    public EndBattleEvent(ServerPlayer challenger, GymResult results, LivingEntity leader, GymData gymData, boolean abnormal) {
        this.challenger = challenger;
        this.results = results;
        this.leader = leader;
        this.gymData = gymData;
        this.abnormal = abnormal;
    }

    @Override
    public Key<?> type() {
        return AquaGymsEvents.END_BATTLE;
    }
}
