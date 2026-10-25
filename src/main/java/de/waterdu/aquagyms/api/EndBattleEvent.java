package de.waterdu.aquagyms.api;

import com.pixelmonmod.pixelmon.api.battles.BattleResults;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import lombok.Getter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

@Getter
public class EndBattleEvent extends Event {

    /** The {@link ServerPlayer} who is the challenger. */
    private final ServerPlayer challenger;

    /** The {@link BattleResults} of the challenger. */
    private final BattleResults results;

    /** The {@link LivingEntity} who is the leader. This can be a player or NPC. */
    private final LivingEntity leader;

    /** The {@link GymData} this is in. */
    private final GymData gymData;

    /** Whether this battle ended with an error or not. */
    private final boolean abnormal;

    public EndBattleEvent(ServerPlayer challenger, BattleResults results, LivingEntity leader, GymData gymData, boolean abnormal) {
        this.challenger = challenger;
        this.results = results;
        this.leader = leader;
        this.gymData = gymData;
        this.abnormal = abnormal;
    }
}