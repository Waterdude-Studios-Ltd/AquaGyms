package de.waterdu.aquagyms.api;

import de.waterdu.aquagyms.gym.GymResult;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.impl.common.event.EventPayload;
import de.waterdu.atlantis.util.config.Key;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fires when a gym battle ends.
 *
 * @param challenger the challenger
 * @param results the result for the challenger
 * @param leader the leader, a player or an NPC
 * @param gymData the gym data of the battle
 * @param abnormal {@code true} if the battle ended with an error
 */
public record EndBattleEvent(ServerPlayer challenger, GymResult results, LivingEntity leader, GymData gymData, boolean abnormal) implements EventPayload {

    @Override
    public Key<?> type() {
        return AquaGymsEvents.END_BATTLE;
    }
}
