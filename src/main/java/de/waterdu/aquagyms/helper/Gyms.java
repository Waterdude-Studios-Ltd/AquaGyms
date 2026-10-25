package de.waterdu.aquagyms.helper;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.ui.players.gym.TeamSelectionUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
public class Gyms {

    public static List<GymData> getEverything() {
        List<GymData> data = Lists.newArrayList();
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            data.addAll(gym.getGymData());
        }
        for(EliteFour e4 : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataE4 gde4 : e4.getEliteFourData()) {
                data.add(gde4.getData());
            }
            for(GymDataChampion gdc : e4.getChampionData()) {
                data.add(gdc.getData());
            }
        }
        return data;
    }

    public static List<Gym> getGymsForCategory(Category category) {
        List<Gym> gymsForCat = Lists.newArrayList();
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            if(gym.getCategoryObject().getUuid().equals(category.getUuid())) {
                gymsForCat.add(gym);
            }
        }
        return gymsForCat;
    }

    public static Gym getGym(String name) {
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            if(gym.getName().equalsIgnoreCase(name.replace("_", " "))) {
                return gym;
            }
        }
        return null;
    }

    public static GymData getData(String key) {
        if(key.isEmpty()) {
            return null;
        }
        GymData data = Gyms.getGymData(key);
        if(data == null) {
            data = Gyms.getEliteFourData(key);
            if(data == null) {
                data = Gyms.getChampionData(key);
            }
        }
        return data;
    }

    public static GymData getData(UUID uuid) {
        if(uuid == null) {
            return null;
        }
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            for(GymData data : gym.getGymData()) {
                if(data.getUUID().equals(uuid)) {
                    return data;
                }
            }
        }
        for(EliteFour e4 : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataE4 data : e4.getEliteFourData()) {
                if(data.getData().getUUID().equals(uuid)) {
                    return data.getData();
                }
            }
            for(GymDataChampion data : e4.getChampionData()) {
                if(data.getData().getUUID().equals(uuid)) {
                    return data.getData();
                }
            }
        }
        return null;
    }

    private static GymData getGymData(String key) {
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            for(GymData gymData : gym.getGymData()) {
                if(gymData.getID().equalsIgnoreCase(key)) {
                    return gymData;
                }
            }
        }
        return null;
    }

    public static GymData getLeaderFor(Player player) {
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            for(GymData data : gym.getGymData()) {
                if(data.isLeader(player)) {
                    return data;
                }
            }
        }
        return null;
    }

    public static ArrayList<EliteFour> getEliteFoursForCategory(Category category) {
        ArrayList<EliteFour> eliteFoursForCat = Lists.newArrayList();
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            if(eliteFour.getCategoryObject().getUuid().equals(category.getUuid())) {
                eliteFoursForCat.add(eliteFour);
            }
        }
        return eliteFoursForCat;
    }

    public static EliteFour getEliteFour(String name) {
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            if(eliteFour.getName().equalsIgnoreCase(name.replace("_", " "))) {
                return eliteFour;
            }
        }
        return null;
    }

    public static EliteFour getEliteFour(String uuid, boolean unused) {
        if(uuid.isEmpty()) {
            return null;
        }
        UUID id = UUID.fromString(uuid);
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            if(eliteFour.getId().equals(id)) {
                return eliteFour;
            }
        }
        return null;
    }

    private static GymData getEliteFourData(String key) {
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataE4 eliteFourData : eliteFour.getEliteFourData()) {
                if(eliteFourData.getID().equalsIgnoreCase(key)) {
                    return eliteFourData.getData();
                }
            }
        }
        return null;
    }

    private static GymData getChampionData(String key) {
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataChampion championData : eliteFour.getChampionData()) {
                if(championData.getID().equalsIgnoreCase(key)) {
                    return championData.getData();
                }
            }
        }
        return null;
    }

    public static List<Text> getListOfGymNames() {
        List<Text> names = Lists.newArrayList();
        AquaGyms.CONFIG.getAll(Gym.class).forEach(gym -> names.add(gym.getName().replace(" ", "_")));
        return names;
    }

    public static List<Text> getListOfE4Names() {
        List<Text> names = Lists.newArrayList();
        AquaGyms.CONFIG.getAll(EliteFour.class).forEach(e4 -> names.add(e4.getName().replace(" ", "_")));
        return names;
    }

    public static void validateChampions() {
        long expiryTime = Config.settings().getChampionNoLoginDemoteHours() * 3600000;
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataChampion gdc : eliteFour.getChampionData()) {
                GymData data = gdc.getData();
                for(Iterator<de.waterdu.aquagyms.gym.structures.data.Player> iterator = data.getLeaders().iterator(); iterator.hasNext();) {
                    de.waterdu.aquagyms.gym.structures.data.Player champion = iterator.next();
                    long currentTime = System.currentTimeMillis();
                    long lastLoginTime = champion.getLastLogin();
                    if(currentTime - lastLoginTime > expiryTime) {
                        iterator.remove();
                    }
                }
            }
        }
    }

    public static void resetAllStats() {
        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            for(GymData data : gym.getGymData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    player.resetStats();
                }
            }
        }
        for(EliteFour e4 : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataE4 data : e4.getEliteFourData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    player.resetStats();
                }
            }
            for(GymDataChampion data : e4.getChampionData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    player.resetStats();
                }
            }
        }
    }

    public static void acceptChallenge(ServerPlayer player, Player gp) throws PokemonImportException {
        Text negative = Config.format("prefixNegative");
        Text neutral = Config.format("prefixNeutral");

        Challenge challenge;
        do {
            challenge = AquaGyms.QUEUE.getFirstChallenge(player);
            if (challenge == null) {
                continue;
            }
            ServerPlayer challenger = challenge.getChallengerPlayer();
            GymData data = challenge.getGymData();
            if (!challenge.canBeAccepted()) {
                AquaGyms.QUEUE.cancelChallenges(challenge.getChallenger());
                if (challenger != null) {
                    Gyms.send(challenger, Config.neutral("cancelChallenge", data.getVenueName()));
                }
                continue;
            }
            if(!data.getParent().hasVirtualPokemon()) {
                String leaderValidation = data.getBattleRulesPlayer().validate(player, true);
                if (!leaderValidation.isEmpty()) {
                    Gyms.send(player, Config.negative("teamNeedsChanging", leaderValidation));
                    return;
                }
            }
            NPCGym parent = data.getParent();
            EliteFour eliteFour = null;
            Text message = Config.format("acceptChallenge", player.getName(), data.getParent().getQualifiedName());
            if (parent instanceof Gym) {
                message = Config.format("acceptChallengeG", message);
            } else if (parent instanceof GymDataE4) {
                message = Config.format("acceptChallengeE4", message);
                eliteFour = ((GymDataE4) parent).getEliteFour();
            } else {
                message = Config.format("acceptChallengeC", message);
                eliteFour = ((GymDataChampion) parent).getEliteFour();
            }
            message.prepend(ChatFormatting.GRAY).prepend(neutral);
            Gyms.send(challenger, message);
            Gyms.send(player, Config.format("challengeAccepted").prepend(ChatFormatting.GREEN).prepend(ChatFormatting.BOLD).prepend(neutral));
            Gyms.send(player, Config.format("challenger", challenger.getName()).prepend(neutral));
            Gyms.send(player, Config.format("venue", challenge.getGymData().getVenueName()).prepend(neutral));
            Gyms.send(player, Config.format("waitingForTeam1").prepend(neutral));
            Gyms.send(player, Config.format("waitingForTeam2").prepend(neutral));

            boolean pickTeam;

            if (eliteFour != null) {
                if (Config.settings().isForceSameTeam()) {
                    int ordinal = parent instanceof GymDataChampion ? 4 : ((GymDataE4) parent).getOrdinal();
                    if (ordinal == 0) {
                        pickTeam = true;
                    } else if (Config.settings().isChangeBeforeChampion() && parent instanceof GymDataChampion) {
                        pickTeam = true;
                    } else {
                        pickTeam = Config.settings().isChangeOnCheckpoint() && eliteFour.getCheckpoints().contains(ordinal);
                    }
                } else {
                    pickTeam = true;
                }
            } else {
                pickTeam = true;
            }

            if (pickTeam) {
                if(Config.settings().challengersSkipTeamSelection) {
                    AquaGyms.QUEUE.startBattle(challenge, StorageProxy.getParty(challenger).getAll(),
                            false, gp, data.getEliteFourIfPresent());
                } else {
                    AtlantisUI.open(challenger, new TeamSelectionUI(challenge, false), true);
                }
            } else {
                Pokemon[] team = PlayerHelper.getMarkedTeam(gp, eliteFour);
                AquaGyms.QUEUE.startBattle(challenge, team, false, gp, eliteFour);
            }
            return;
        } while (challenge != null);
        Gyms.send(player, Config.negative("noChallenges"));
    }

    private static void send(ServerPlayer recipient, String message) {
        Gyms.send(recipient, Text.of(message));
    }

    private static void send(ServerPlayer recipient, Text message) {
        Gyms.send(recipient, message.compile());
    }

    private static void send(ServerPlayer recipient, Component message) {
        Gyms.send(recipient.createCommandSourceStack(), message);
    }

    private static void send(CommandSourceStack recipient, Component message) {
        recipient.sendSystemMessage(message);
    }
}
