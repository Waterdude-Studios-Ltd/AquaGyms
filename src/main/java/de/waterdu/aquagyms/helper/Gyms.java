package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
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
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class Gyms {

    public static List<GymData> getEverything() {
        List<GymData> data = new ArrayList<>();
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            data.addAll(gym.gymData());
        }
        for (var e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var gde4 : e4.eliteFourData()) {
                data.add(gde4.data());
            }
            for (var gdc : e4.championData()) {
                data.add(gdc.data());
            }
        }
        return data;
    }

    public static List<Gym> getGymsForCategory(Category category) {
        List<Gym> gymsForCat = new ArrayList<>();
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            if (gym.getCategoryObject().uuid().equals(category.uuid())) {
                gymsForCat.add(gym);
            }
        }
        return gymsForCat;
    }

    public static Gym getGym(String name) {
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            if (gym.name().equalsIgnoreCase(name.replace("_", " "))) {
                return gym;
            }
        }
        return null;
    }

    public static GymData getData(String key) {
        if (key.isEmpty()) {
            return null;
        }
        var data = Gyms.getGymData(key);
        if (data == null) {
            data = Gyms.getEliteFourData(key);
            if (data == null) {
                data = Gyms.getChampionData(key);
            }
        }
        return data;
    }

    public static GymData getData(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (var data : gym.gymData()) {
                if (data.getUUID().equals(uuid)) {
                    return data;
                }
            }
        }
        for (var e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var data : e4.eliteFourData()) {
                if (data.data().getUUID().equals(uuid)) {
                    return data.data();
                }
            }
            for (var data : e4.championData()) {
                if (data.data().getUUID().equals(uuid)) {
                    return data.data();
                }
            }
        }
        return null;
    }

    private static GymData getGymData(String key) {
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (var gymData : gym.gymData()) {
                if (gymData.getID().equalsIgnoreCase(key)) {
                    return gymData;
                }
            }
        }
        return null;
    }

    public static GymData getLeaderFor(Player player) {
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (var data : gym.gymData()) {
                if (data.isLeader(player)) {
                    return data;
                }
            }
        }
        return null;
    }

    public static ArrayList<EliteFour> getEliteFoursForCategory(Category category) {
        ArrayList<EliteFour> eliteFoursForCat = new ArrayList<>();
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            if (eliteFour.getCategoryObject().uuid().equals(category.uuid())) {
                eliteFoursForCat.add(eliteFour);
            }
        }
        return eliteFoursForCat;
    }

    public static EliteFour getEliteFour(String name) {
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            if (eliteFour.name().equalsIgnoreCase(name.replace("_", " "))) {
                return eliteFour;
            }
        }
        return null;
    }

    public static EliteFour getEliteFour(String uuid, boolean unused) {
        if (uuid.isEmpty()) {
            return null;
        }
        var id = UUID.fromString(uuid);
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            if (eliteFour.id().equals(id)) {
                return eliteFour;
            }
        }
        return null;
    }

    private static GymData getEliteFourData(String key) {
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var eliteFourData : eliteFour.eliteFourData()) {
                if (eliteFourData.getID().equalsIgnoreCase(key)) {
                    return eliteFourData.data();
                }
            }
        }
        return null;
    }

    private static GymData getChampionData(String key) {
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var championData : eliteFour.championData()) {
                if (championData.getID().equalsIgnoreCase(key)) {
                    return championData.data();
                }
            }
        }
        return null;
    }

    public static List<Text> getListOfGymNames() {
        List<Text> names = new ArrayList<>();
        AquaGyms.CONFIG.all(Gym.class).forEach(gym -> names.add(gym.name().replace(" ", "_")));
        return names;
    }

    public static List<Text> getListOfE4Names() {
        List<Text> names = new ArrayList<>();
        AquaGyms.CONFIG.all(EliteFour.class).forEach(e4 -> names.add(e4.name().replace(" ", "_")));
        return names;
    }

    public static void validateChampions() {
        long expiryTime = Config.settings().championNoLoginDemoteHours() * 3600000;
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var gdc : eliteFour.championData()) {
                var data = gdc.data();
                for (var iterator = data.leaders().iterator(); iterator.hasNext();) {
                    var champion = iterator.next();
                    var currentTime = System.currentTimeMillis();
                    var lastLoginTime = champion.lastLogin();
                    if (currentTime - lastLoginTime > expiryTime) {
                        iterator.remove();
                    }
                }
            }
        }
    }

    public static void resetAllStats() {
        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (var data : gym.gymData()) {
                for (var player : data.leaders()) {
                    player.resetStats();
                }
            }
        }
        for (var e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var data : e4.eliteFourData()) {
                for (var player : data.data().leaders()) {
                    player.resetStats();
                }
            }
            for (var data : e4.championData()) {
                for (var player : data.data().leaders()) {
                    player.resetStats();
                }
            }
        }
    }

    public static void acceptChallenge(ServerPlayer player, Player gp) throws PokemonImportException {
        var negative = Config.format("prefixNegative");
        var neutral = Config.format("prefixNeutral");

        Challenge challenge;
        do {
            challenge = AquaGyms.QUEUE.getFirstChallenge(player);
            if (challenge == null) {
                continue;
            }
            var challenger = challenge.getChallengerPlayer();
            var data = challenge.getGymData();
            if (!challenge.canBeAccepted()) {
                AquaGyms.QUEUE.cancelChallenges(challenge.challenger());
                if (challenger != null) {
                    Gyms.send(challenger, Config.neutral("cancelChallenge", data.getVenueName()));
                }
                continue;
            }
            if (!data.getParent().hasVirtualPokemon()) {
                var leaderValidation = data.battleRulesPlayer().validate(player, true);
                if (!leaderValidation.isEmpty()) {
                    Gyms.send(player, Config.negative("teamNeedsChanging", leaderValidation));
                    return;
                }
            }
            var parent = data.getParent();
            EliteFour eliteFour = null;
            var message = Config.format("acceptChallenge", player.getName(), data.getParent().getQualifiedName());
            if (parent instanceof Gym) {
                message = Config.format("acceptChallengeG", message);
            } else if (parent instanceof GymDataE4) {
                message = Config.format("acceptChallengeE4", message);
                eliteFour = ((GymDataE4) parent).eliteFour();
            } else {
                message = Config.format("acceptChallengeC", message);
                eliteFour = ((GymDataChampion) parent).eliteFour();
            }
            message.prepend("<gray>").prepend(neutral);
            Gyms.send(challenger, message);
            Gyms.send(player, Config.format("challengeAccepted").prepend("<green>").prepend(neutral));
            Gyms.send(player, Config.format("challenger", challenger.getName()).prepend(neutral));
            Gyms.send(player, Config.format("venue", challenge.getGymData().getVenueName()).prepend(neutral));
            Gyms.send(player, Config.format("waitingForTeam1").prepend(neutral));
            Gyms.send(player, Config.format("waitingForTeam2").prepend(neutral));

            boolean pickTeam;

            if (eliteFour != null) {
                if (Config.settings().isForceSameTeam()) {
                    var ordinal = parent instanceof GymDataChampion ? 4 : ((GymDataE4) parent).ordinal();
                    if (ordinal == 0) {
                        pickTeam = true;
                    } else if (Config.settings().isChangeBeforeChampion() && parent instanceof GymDataChampion) {
                        pickTeam = true;
                    } else {
                        pickTeam = Config.settings().isChangeOnCheckpoint() && eliteFour.checkpoints().contains(ordinal);
                    }
                } else {
                    pickTeam = true;
                }
            } else {
                pickTeam = true;
            }

            if (pickTeam) {
                if (Config.settings().challengersSkipTeamSelection) {
                    AquaGyms.QUEUE.startBattle(challenge, Mods.pokemon().party(PlayerReference.get(challenger)).all(),
                            false, gp, data.getEliteFourIfPresent());
                } else {
                    AtlantisUI.open(challenger, new TeamSelectionUI(challenge, false), true);
                }
            } else {
                var team = PlayerHelper.getMarkedTeam(gp, eliteFour);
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
