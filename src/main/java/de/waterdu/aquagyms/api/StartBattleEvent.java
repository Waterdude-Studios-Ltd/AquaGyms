package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

@Getter
@Cancelable
public class StartBattleEvent extends Event {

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
}
