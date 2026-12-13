package de.waterdu.aquagyms.gym;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.mod.wrapper.pokemon.battle.UBattle;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which battles are gym battles. A battle is expected when AquaGyms asks to start it, and becomes active when
 * the Pokémon mod reports that it started.
 */
public final class GymBattles {

    private static final Map<UUID, Context> PENDING = new ConcurrentHashMap<>();
    private static final Map<String, Context> ACTIVE = new ConcurrentHashMap<>();

    private GymBattles() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static void expect(ServerPlayer challenger, Entity leader, GymData data, boolean npc) {
        GymBattles.PENDING.put(challenger.getUUID(), new Context(data, leader.getUUID(), leader.getName().copy(), challenger.getUUID(), npc));
    }

    public static void forget(UUID challenger) {
        GymBattles.PENDING.remove(challenger);
    }

    public static boolean isExpected(UUID challenger) {
        return GymBattles.PENDING.containsKey(challenger);
    }

    /**
     * Moves an expected battle to the active battles once it has started, returning its context if it is a gym battle.
     */
    public static @Nullable Context start(UBattle<?> battle) {
        for (var player : battle.players()) {
            var context = GymBattles.PENDING.remove(player.getUUID());
            if (context != null) {
                GymBattles.ACTIVE.put(battle.id(), context);
                return context;
            }
        }
        return null;
    }

    public static @Nullable Context end(UBattle<?> battle) {
        return GymBattles.ACTIVE.remove(battle.id());
    }

    public static @Nullable Context get(UBattle<?> battle) {
        return GymBattles.ACTIVE.get(battle.id());
    }

    /**
     * Finds the active gym battle the player is taking part in, as challenger or leader.
     */
    public static Optional<Context> of(UUID player) {
        for (var context : GymBattles.ACTIVE.values()) {
            if (context.challenger().equals(player) || context.leader().equals(player)) {
                return Optional.of(context);
            }
        }
        return Optional.empty();
    }

    public static boolean isInGymBattle(UUID player) {
        return GymBattles.of(player).isPresent();
    }

    public record Context(GymData data, UUID leader, Component leaderName, UUID challenger, boolean npc) {

        public Optional<ServerPlayer> challengerPlayer() {
            return ServerUtils.player(this.challenger);
        }

        /**
         * The leader's entity: the player leading, or the gym's NPC trainer.
         */
        public @Nullable LivingEntity leaderEntity() {
            if (!this.npc) {
                return ServerUtils.player(this.leader).orElse(null);
            }
            var trainer = this.data.npcEntity();
            return trainer != null && trainer.entity() instanceof LivingEntity living ? living : null;
        }
    }
}
