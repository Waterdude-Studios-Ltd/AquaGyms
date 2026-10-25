package de.waterdu.aquagyms.helper;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.storage.PCStorage;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.atlantis.file.AtlantisData;
import de.waterdu.atlantis.playerdata.PlayerData;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.awt.Color;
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

        if(uuid != null) {
            return AquaGyms.CONFIG.getFor(Player.class, uuid);
        } else {
            return AquaGyms.CONFIG.getFor(Player.class, name);
        }
    }

    public static boolean isPlayerOnline(UUID uuid) {
        if(uuid == null) {
            return false;
        }
        MinecraftServer server = ServerUtils.server();
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        return player != null && !player.hasDisconnected();
    }

    public static ServerPlayer getPlayerForUUID(UUID uuid) {
        if(uuid == null) {
            return null;
        }
        MinecraftServer server = ServerUtils.server();
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        return player != null && !player.hasDisconnected() ? player : null;
    }

    public static void swapInTeam(Pokemon[] team, ServerPlayer player) {
        PlayerPartyStorage pps = StorageProxy.getParty(player);
        pps.setInTemporaryMode(true, Color.CYAN, team);
    }

    public static void clearTempTeam(ServerPlayer player) {
        PlayerPartyStorage pps = StorageProxy.getParty(player);
        pps.retrieveAll(AquaGyms.MODNAME);
        pps.setInTemporaryMode(false, Color.CYAN);
    }

    public static Object[] getMarkedTeam(Player player, GymData data, boolean leader) throws PokemonImportException {
        Object[] team = new Object[]{null, null, null, null, null, null};
        PlayerPartyStorage pps = StorageProxy.getParty(player.getUUID());
        PCStorage pc = StorageProxy.getPCForPlayer(player.getUUID());
        NPCGym parent = data.getParent();
        boolean championTeam = parent instanceof GymDataChampion && Config.settings().isChampionsMustUseTeamFromE4();
        if((data.getParent().hasVirtualPokemon() || championTeam) && leader) {
            de.waterdu.aquagyms.gym.structures.data.Player p = data.getLeaderPlayerObject(player);
            team = p.getTeam().get(data);
        } else {
            int index = 0;
            for (Pokemon pokemon : pps.getAll()) {
                if (pokemon != null) {
                    if (PlayerHelper.checkForMark(pokemon, data)) {
                        team[index++] = pokemon;
                    }
                }
            }
            for (Pokemon pokemon : pc.getAll()) {
                if (pokemon != null) {
                    if (PlayerHelper.checkForMark(pokemon, data)) {
                        team[index++] = pokemon;
                    }
                }
            }
        }
        return team;
    }

    public static Pokemon[] getMarkedTeam(Player player, EliteFour e4) {
        Pokemon[] team = new Pokemon[]{null, null, null, null, null, null};
        PlayerPartyStorage pps = StorageProxy.getParty(player.getUUID());
        PCStorage pc = StorageProxy.getPCForPlayer(player.getUUID());
        int index = 0;
        for(Pokemon pokemon : pps.getAll()) {
            if(pokemon != null) {
                if (PlayerHelper.checkForMark(pokemon, e4)) {
                    team[index++] = pokemon;
                }
            }
        }
        for(Pokemon pokemon : pc.getAll()) {
            if(pokemon != null) {
                if (PlayerHelper.checkForMark(pokemon, e4)) {
                    team[index++] = pokemon;
                }
            }
        }
        return team;
    }

    private static boolean checkForMark(Pokemon pokemon, GymData data) {
        return pokemon.getPersistentData().contains(data.getID());
    }

    private static boolean checkForMark(Pokemon pokemon, EliteFour e4) {
        return pokemon.getPersistentData().contains(e4.getId().toString());
    }

    public static void markTeam(Object[] objTeam, Player player, GymData data, boolean leader) {
        de.waterdu.aquagyms.gym.structures.data.Player p = data.getLeaderPlayerObject(player);
        if(data.getParent().hasVirtualPokemon() && leader) {
            List<PokemonData> team = Lists.newArrayList();
            for(Object obj : objTeam) {
                if(obj != null) {
                    team.add(obj instanceof PokemonData ? (PokemonData) obj : new PokemonData((Pokemon) obj));
                }
            }
            p.setTeam(new Team(team, p.getTeam().isLocked()));
        } else {
            Pokemon[] team = new Pokemon[]{null, null, null, null, null, null};
            int index = 0;
            for(Object obj : objTeam) {
                if(obj != null) {
                    team[index++] = (Pokemon) obj;
                }
            }
            PlayerPartyStorage pps = StorageProxy.getParty(player.getUUID());
            PCStorage pc = StorageProxy.getPCForPlayer(player.getUUID());
            for (Pokemon pokemon : pps.getAll()) {
                PlayerHelper.markPokemon(pokemon, team, data);
            }
            for (Pokemon pokemon : pc.getAll()) {
                PlayerHelper.markPokemon(pokemon, team, data);
            }
            p.setTeam(new Team(team, p.getTeam().isLocked()));
        }
        AquaGyms.CONFIG.save(Gym.class);
    }

    private static void markPokemon(Pokemon pokemon, Pokemon[] team, GymData data) {
        if(pokemon != null) {
            boolean marked = false;
            for(Pokemon teamPokemon : team) {
                if(pokemon == teamPokemon) {
                    pokemon.getPersistentData().putBoolean(data.getID(), true);
                    marked = true;
                }
            }
            if(!marked) {
                pokemon.getPersistentData().remove(data.getID());
            }
        }
    }

    public static void markTeam(Pokemon[] team, Player player, EliteFour e4) {
        PlayerPartyStorage pps = StorageProxy.getParty(player.getUUID());
        PCStorage pc = StorageProxy.getPCForPlayer(player.getUUID());
        for(Pokemon pokemon : pps.getAll()) {
            PlayerHelper.markPokemon(pokemon, team, e4);
        }
        for(Pokemon pokemon : pc.getAll()) {
            PlayerHelper.markPokemon(pokemon, team, e4);
        }
    }

    private static void markPokemon(Pokemon pokemon, Pokemon[] team, EliteFour e4) {
        if(pokemon != null) {
            boolean marked = false;
            for(Pokemon teamPokemon : team) {
                if(pokemon == teamPokemon) {
                    pokemon.getPersistentData().putBoolean(e4.getId().toString(), true);
                    marked = true;
                }
            }
            if(!marked) {
                pokemon.getPersistentData().remove(e4.getId().toString());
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
        if(y > 0) {
            if(dimension == null) {
                dimension = entity.serverLevel();
            }
            entity.xo = entity.yo = entity.zo = 0.0D;
            entity.fallDistance = 0;
            entity.teleportTo(dimension, x, y, z, yaw, pitch);
        }
    }

    public static void giveOutRewards(de.waterdu.aquagyms.gym.structures.data.Player player, List<RewardCommand> rewards) {
        if(player == null || rewards.isEmpty()) {
            return;
        }

        for(int i = 0; i < Config.settings().getWeightedRewardsCount(); i++) {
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
        PlayerData pd = AtlantisData.getPlayer(uuid).getNow(null);
        return pd == null ? new ItemStack(Items.PLAYER_HEAD) : pd.getSkullItemStack();
    }
}
