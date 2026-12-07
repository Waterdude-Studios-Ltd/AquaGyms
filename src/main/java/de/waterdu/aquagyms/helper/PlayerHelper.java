package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.atlantis.file.AtlantisData;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerHelper {

    private PlayerHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static CompletableFuture<Player> getPlayer(String name) {
        UUID uuid = null;
        try {
            uuid = UUID.fromString(name);
        } catch (Exception ignored) {}

        if (uuid != null) {
            return AquaGyms.CONFIG.get(Player.class, uuid);
        } else {
            return AquaGyms.CONFIG.get(Player.class, name);
        }
    }

    public static boolean isPlayerOnline(UUID uuid) {
        if (uuid == null) {
            return false;
        }
        MinecraftServer server = ServerUtils.server();
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        return player != null && !player.hasDisconnected();
    }

    public static ServerPlayer getPlayerForUUID(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        MinecraftServer server = ServerUtils.server();
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        return player != null && !player.hasDisconnected() ? player : null;
    }

    /**
     * Every Pokémon the player owns, in their party and their PC.
     */
    public static List<UPokemon<?>> allPokemon(UUID player) {
        var reference = PlayerReference.get(player);
        var all = new ArrayList<UPokemon<?>>(Mods.pokemon().party(reference).all());
        all.addAll(Mods.pokemon().pc(reference).all());
        return all;
    }

    public static List<UPokemon<?>> getMarkedTeam(Player player, GymData data, boolean leader) throws PokemonImportException {
        NPCGym parent = data.getParent();
        boolean championTeam = parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4();
        if ((data.getParent().hasVirtualPokemon() || championTeam) && leader) {
            de.waterdu.aquagyms.gym.structures.data.Player p = data.getLeaderPlayerObject(player);
            return p.getTeam().get(data);
        }
        return PlayerHelper.marked(player.getUUID(), data.getID());
    }

    public static List<UPokemon<?>> getMarkedTeam(Player player, EliteFour e4) {
        return PlayerHelper.marked(player.getUUID(), e4.getId().toString());
    }

    private static List<UPokemon<?>> marked(UUID player, String key) {
        var team = new ArrayList<UPokemon<?>>();
        for (var pokemon : PlayerHelper.allPokemon(player)) {
            if (team.size() < 6 && pokemon.persistentData().contains(key)) {
                team.add(pokemon);
            }
        }
        return team;
    }

    public static void markTeam(List<? extends UPokemon<?>> team, Player player, GymData data, boolean leader) {
        de.waterdu.aquagyms.gym.structures.data.Player p = data.getLeaderPlayerObject(player);
        if (!(data.getParent().hasVirtualPokemon() && leader)) {
            PlayerHelper.mark(player.getUUID(), team, data.getID());
        }
        p.setTeam(Team.of(team, p.getTeam().isLocked()));
        AquaGyms.CONFIG.save(Gym.class);
    }

    public static void markTeam(List<? extends UPokemon<?>> team, Player player, EliteFour e4) {
        PlayerHelper.mark(player.getUUID(), team, e4.getId().toString());
    }

    private static void mark(UUID player, List<? extends UPokemon<?>> team, String key) {
        var uuids = new HashSet<UUID>();
        for (var pokemon : team) {
            uuids.add(pokemon.uuid());
        }
        for (var pokemon : PlayerHelper.allPokemon(player)) {
            if (uuids.contains(pokemon.uuid())) {
                pokemon.persistentData().putBoolean(key, true);
            } else {
                pokemon.persistentData().remove(key);
            }
        }
    }

    public static void teleport(ServerPlayer entity, ServerLevel dimension, BlockPos position, float yaw, float pitch) {
        PlayerHelper.teleport(entity, dimension, position.getX(), position.getY(), position.getZ(), yaw, pitch);
    }

    public static void teleport(ServerPlayer entity, ServerLevel dimension, Position position) {
        PlayerHelper.teleport(entity, dimension, position.getX(), position.getY(), position.getZ(), position.getYaw(), position.getPitch());
    }

    public static void teleport(ServerPlayer entity, Optional<ServerLevel> dimension, Position position) {
        PlayerHelper.teleport(entity, dimension.orElse(null), position.getX(), position.getY(), position.getZ(), position.getYaw(), position.getPitch());
    }

    public static void teleport(ServerPlayer entity, ServerLevel dimension, double x, double y, double z, float yaw, float pitch) {
        if (y > 0) {
            if (dimension == null) {
                dimension = entity.serverLevel();
            }
            entity.xo = entity.yo = entity.zo = 0.0D;
            entity.fallDistance = 0;
            entity.teleportTo(dimension, x, y, z, yaw, pitch);
        }
    }

    public static void giveOutRewards(de.waterdu.aquagyms.gym.structures.data.Player player, List<RewardCommand> rewards) {
        if (player == null || rewards.isEmpty()) {
            return;
        }

        for (int i = 0; i < Config.settings().getWeightedRewardsCount(); i++) {
            int weights = 0;
            for (RewardCommand reward : rewards) {
                weights += reward.getWeight();
            }

            int value = RandomHelper.nextInt(weights) + 1;
            int runningWeights = 0;
            for (RewardCommand reward : rewards) {
                runningWeights += reward.getWeight();
                if (runningWeights >= value) {
                    player.getPrizesToGive().add(reward);
                    break;
                }
            }
        }

        Player p = player.getPlayerData();
        if (p != null) {
            player.onLogin(p);
        }
    }

    public static ItemStack getSkull(UUID uuid) {
        return AtlantisData.headItem(uuid);
    }
}
