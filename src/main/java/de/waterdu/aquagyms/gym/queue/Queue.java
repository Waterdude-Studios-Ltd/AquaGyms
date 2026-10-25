package de.waterdu.aquagyms.gym.queue;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.battles.BattleRegistry;
import com.pixelmonmod.pixelmon.battles.api.rules.BattleRuleRegistry;
import com.pixelmonmod.pixelmon.battles.api.rules.BattleRules;
import com.pixelmonmod.pixelmon.battles.api.rules.teamselection.TeamSelectionRegistry;
import com.pixelmonmod.pixelmon.battles.controller.participants.BattleParticipant;
import com.pixelmonmod.pixelmon.battles.controller.participants.PlayerParticipant;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.api.AddChallengeEvent;
import de.waterdu.aquagyms.api.CancelChallengeEvent;
import de.waterdu.aquagyms.api.JoinQueueEvent;
import de.waterdu.aquagyms.api.LeaveQueueEvent;
import de.waterdu.aquagyms.api.StartBattleEvent;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.pokemon.PokemonData;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.ui.players.gym.TeamSelectionUI;
import de.waterdu.atlantis.pixelmon.util.EconomyUtils;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public class Queue {

    private int interval = 0;
    private final CopyOnWriteArrayList<QueueData> queue = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<Challenge> challenges = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<DelayedChallenge> delayedChallenges = new CopyOnWriteArrayList<>();

    public Queue() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    // empty = OK
    // else = error string
    public String addToQueue(UUID uuid, String name, GymData data) {
        ServerPlayer player = PlayerHelper.getPlayerForUUID(uuid);
        JoinQueueEvent event = new JoinQueueEvent(player, data);
        if(!AquaGyms.EVENT_BUS.post(event)) {
            if (player != null) {
                Player gp = AquaGyms.CONFIG.getFor(Player.class, player.getUUID()).getNow(null);
                BattleRulesAG rules = data.getRules(gp);
                if (gp.hasBadge(data, false)) {
                    return Config.format("alreadyDefeatedGym").get();
                }
                String validationString = rules.validate(player, true);
                if (!validationString.isEmpty()) {
                    return validationString;
                }
                this.challenges.removeIf(entry -> entry.getChallenger().equals(uuid));
                data.getStats().addQueue(!data.isALeaderOnline(gp));
                this.queue.add(new QueueData(uuid, name, data));
                return "";
            } else {
                return "Error - ServerPlayer is null. You don't exist!";
            }
        }
        return event.getErrorMessage();
    }

    public void addChallenge(Challenge challenge) {
        this.challenges.add(challenge);
    }

    public String addToQueue(PlayerReference player, GymData data) {
        return this.addToQueue(player.uuid(), player.name(), data);
    }

    public String addToQueue(ServerPlayer player, GymData data) {
        return this.addToQueue(player.getUUID(), player.getName().getString(), data);
    }

    public GymData getActiveQueue(ServerPlayer player) {
        return this.getActiveQueue(player.getUUID());
    }

    public GymData getActiveQueue(UUID uuid) {
        for(QueueData data : this.queue) {
            if(data.getPlayer().equals(uuid)) {
                return data.getData();
            }
        }
        return null;
    }

    public Challenge getActiveChallenge(ServerPlayer player) {
        return this.getActiveChallenge(player.getUUID());
    }

    public Challenge getActiveChallenge(UUID uuid) {
        for(Challenge challenge : this.challenges) {
            if (challenge.getChallenger().equals(uuid)) {
                return challenge;
            }
        }
        return null;
    }

    // true = dropped out of queue
    // false = not in queue
    public boolean removeFromQueue(UUID uuid) {
        return this.queue.removeIf(entry -> entry.getPlayer().equals(uuid));
    }

    public boolean removeFromQueue(PlayerReference player) {
        return this.removeFromQueue(player.entityDirect());
    }

    public boolean removeFromQueue(ServerPlayer player) {
        boolean result = player != null && this.removeFromQueue(player.getUUID());
        if(result) {
            AquaGyms.EVENT_BUS.post(new LeaveQueueEvent(player));
        }
        return result;
    }

    public void cancelChallenges(UUID uuid) {
        for(Challenge challenge : this.challenges) {
            if(challenge.getChallenger().equals(uuid)) {
                AquaGyms.EVENT_BUS.post(new CancelChallengeEvent(challenge, false));
                this.challenges.remove(challenge);
            } else if(challenge.getLeader().equals(uuid)) {
                AquaGyms.EVENT_BUS.post(new CancelChallengeEvent(challenge, true));
                this.addToQueue(challenge.getChallenger(), challenge.getChallengerPlayerName(), challenge.getGymData());
                this.challenges.remove(challenge);
            }
        }
    }

    public Challenge getFirstChallenge(ServerPlayer leader) {
        for (Challenge challenge : this.challenges) {
            if (challenge.getLeader().equals(leader.getUUID())) {
                return challenge;
            }
        }
        return null;
    }

    public List<Challenge> getChallenges(ServerPlayer leader) {
        List<Challenge> challenges = Lists.newArrayList();
        for(Challenge challenge : this.challenges) {
            if(challenge.getLeader().equals(leader.getUUID())) {
                challenges.add(challenge);
            }
        }
        return challenges;
    }

    public boolean startBattle(Challenge challenge, Pokemon[] challengerTeam, boolean npc, Player gp, EliteFour eliteFour) throws PokemonImportException {
        return this.startBattle(challenge, challengerTeam, npc, false, gp, eliteFour);
    }

    public boolean startBattle(Challenge challenge, Pokemon[] challengerTeam, boolean npc, boolean waited, Player gp, EliteFour eliteFour) throws PokemonImportException {
        if(eliteFour != null) {
            PlayerHelper.markTeam(challengerTeam, gp, eliteFour);
        }

        ServerPlayer challenger = challenge.getChallengerPlayer();

        ServerPlayer leader = challenge.getLeaderPlayer();
        GymData data = challenge.getGymData();
        NPCGym parent = data.getParent();

        if (challenger != null) {
            if(!parent.isInUse()) {
                int fee = data.getFee(gp);
                if(!waited && fee > 0) {
                    if (!EconomyUtils.deductBalance(challenger, fee)) {
                        MessageUtils.send(Config.negative("battleFeeCantAfford", fee), challenger);
                        this.cancelChallenges(challenger.getUUID());
                        return false;
                    } else {
                        if(data.giveFeeToLeader) {
                            EconomyUtils.addBalance(leader, fee);
                            MessageUtils.send(Config.neutral("battleFeePaid", fee), leader);
                        }
                        MessageUtils.send(Config.neutral("battleFee", fee), challenger);
                    }
                }

                if (npc && data.getParent().hasNPCLeaders()) {

                    PlayerHelper.swapInTeam(challengerTeam, challenger);

                    String validateChallenger = data.getBattleRulesNPC().validate(challenger, false);
                    if(!validateChallenger.isEmpty()) {
                        MessageUtils.send(Config.negative("teamNotSuitable", validateChallenger), challenger);
                        PlayerHelper.clearTempTeam(challenger);
                        this.cancelChallenges(challenger.getUUID());
                        return false;
                    }

                    NPCTrainer trainer;
                    try {
                        challenger = parent.teleportToChallengerPos(challenger);
                        if(!waited) {
                            this.delayedChallenges.add(new DelayedChallenge(System.currentTimeMillis(), challenge, challengerTeam, true));
                            PlayerHelper.clearTempTeam(challenger);
                            this.cancelChallenges(challenger.getUUID());
                            return false;
                        }
                        data.killNPC();
                        trainer = data.spawnNPC(false);
                        data.setNpc(trainer.getUUID());
                        data.setupNPC(gp, trainer, false);
                    } catch (Exception e) {
                        AquaGyms.LOG.error(e.toString());
                        e.printStackTrace();
                        PlayerHelper.clearTempTeam(challenger);
                        return false;
                    }

                    if(!AquaGyms.EVENT_BUS.post(new StartBattleEvent(challenger, trainer, data))) {
                        PlayerPartyStorage pps = StorageProxy.getParty(challenger);
                        pps.retrieveAll(AquaGyms.MODNAME);
                        BattleRules rules = data.getBattleRulesNPC().getPixelmonBattleRulesObject(data);
                        trainer.setOldGenMode(rules.getOrDefault(BattleRuleRegistry.GEN_MODE));
                        TeamSelectionRegistry.addTeamSelection(rules, true,
                                trainer.getPokemonStorage(),
                                pps
                        );
                        data.getStats().addMatch(true);
                        MessageUtils.send(Config.positive("battleStart", trainer.getName(), parent.getQualifiedName()), challenger);
                    } else {
                        PlayerHelper.clearTempTeam(challenger);
                        gp.teleportToLastLocation(data);
                    }
                } else {
                    PlayerHelper.swapInTeam(challengerTeam, challenger);

                    Player lp = AquaGyms.CONFIG.getFor(Player.class, leader.getUUID()).getNow(null);
                    Object[] objects = PlayerHelper.getMarkedTeam(lp, data, true);
                    Pokemon[] team = new Pokemon[]{null, null, null, null, null, null};
                    int index = 0;
                    for(Object obj : objects) {
                        team[index++] = obj instanceof PokemonData ? ((PokemonData) obj).create(data) : (Pokemon) obj;
                    }

                    PlayerHelper.swapInTeam(team, leader);

                    String validateChallenger = data.getBattleRulesPlayer().validate(challenger, false);
                    if(!validateChallenger.isEmpty()) {
                        MessageUtils.send(Config.negative("teamNotSuitable", validateChallenger), challenger);
                        MessageUtils.send(Config.neutral("teamNotSuitableC"), leader);
                        PlayerHelper.clearTempTeam(leader);
                        PlayerHelper.clearTempTeam(challenger);
                        return false;
                    }

                    if(!data.getParent().hasVirtualPokemon()) {
                        String validateLeader = data.getBattleRulesPlayer().validate(leader, true);
                        if (!validateLeader.isEmpty()) {
                            MessageUtils.send(Config.negative("teamNotSuitable", validateLeader), leader);
                            MessageUtils.send(Config.neutral("teamNotSuitableL"), challenger);
                            this.addToQueue(challenger, data);
                            PlayerHelper.clearTempTeam(leader);
                            PlayerHelper.clearTempTeam(challenger);
                            return false;
                        }
                    }

                    if(!AquaGyms.EVENT_BUS.post(new StartBattleEvent(challenger, leader, data))) {
                        challenger = parent.teleportToChallengerPos(challenger);
                        data.killNPC();
                        leader = parent.teleportToLeaderPos(leader);

                        if(!waited) {
                            this.delayedChallenges.add(new DelayedChallenge(System.currentTimeMillis(), challenge, challengerTeam, npc));
                            this.cancelChallenges(challenger.getUUID());
                            PlayerHelper.clearTempTeam(leader);
                            PlayerHelper.clearTempTeam(challenger);
                            return false;
                        }

                        leader.getPersistentData().putUUID(GymData.GYM_CHALLENGER, challenger.getUUID());
                        leader.getPersistentData().putString(GymData.GYM_ID, data.getID());

                        BattleRules rules = data.getBattleRulesPlayer().getPixelmonBattleRulesObject(data);

                        PlayerPartyStorage leaderStorage = StorageProxy.getParty(leader);
                        PlayerPartyStorage challengerStorage = StorageProxy.getParty(challenger);
                        leaderStorage.heal();
                        challengerStorage.heal();

                        if(Boolean.TRUE.equals(rules.getOrDefault(BattleRuleRegistry.TEAM_PREVIEW))) {
                            TeamSelectionRegistry.addTeamSelection(rules, false, leaderStorage, challengerStorage);
                        } else {
                            PlayerParticipant leaderPart = new PlayerParticipant(leader, leaderStorage.getAndSendOutFirstAblePokemon(leader));
                            PlayerParticipant challengerPart = new PlayerParticipant(challenger, challengerStorage.getAndSendOutFirstAblePokemon(challenger));
                            challengerPart.startedBattle = true;
                            BattleRegistry.startBattle(new BattleParticipant[]{leaderPart}, new BattleParticipant[]{challengerPart}, rules);
                        }

                        data.getStats().addMatch(false);

                        MessageUtils.send(Config.positive("battleStart", leader.getName(), parent.getQualifiedName()), challenger);
                        MessageUtils.send(Config.positive("battleStartL", challenger.getName()), leader);
                    } else {
                        PlayerHelper.clearTempTeam(challenger);
                        PlayerHelper.clearTempTeam(leader);
                    }
                    this.cancelChallenges(challenger.getUUID());
                }
                return true;
            } else {
                if (leader != null) {
                    MessageUtils.send(Config.neutral("occupiedArenaL"), leader);
                }
                MessageUtils.send(Config.neutral("occupiedArenaC"), challenger);
                this.addToQueue(challenge.getChallenger(), challenge.getChallengerPlayerName(), data);
            }
        } else {
            this.cancelChallenges(challenge.getChallenger());
            if (leader != null) {
                MessageUtils.send(Config.neutral("cancelledChallenge"), leader);
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) throws PokemonImportException {
        if(event.phase == TickEvent.Phase.START) {
            this.interval++;
            if (this.interval >= Config.settings().getQueueCheckInterval()) {
                this.interval = 0;
                for (QueueData queueData : this.queue) {
                    UUID uuid = queueData.getPlayer();
                    GymData data = queueData.getData();
                    ServerPlayer challengerPlayer = PlayerHelper.getPlayerForUUID(uuid);
                    if (challengerPlayer != null) {
                        Player cp = AquaGyms.CONFIG.getFor(Player.class, challengerPlayer.getUUID()).getNow(null);
                        if (!data.getParent().isInUse()) {
                            if (data.isALeaderOnline(cp)) {
                                for (de.waterdu.aquagyms.gym.structures.data.Player leader : data.getLeaders()) {
                                    ServerPlayer leaderPlayer = leader.getPlayer();
                                    if (leaderPlayer != null && leader.getTeam().valid()) {
                                        Player gp = AquaGyms.CONFIG.getFor(Player.class, leaderPlayer.getUUID()).getNow(null);
                                        if(gp.isOpen(data)) {
                                            boolean busy = false;
                                            for(Challenge challenge : this.challenges) {
                                                if(challenge.getLeader().equals(leaderPlayer.getUUID())) {
                                                    busy = true;
                                                    break;
                                                }
                                            }

                                            if(!busy) {
                                                if (!AquaGyms.EVENT_BUS.post(new AddChallengeEvent(challengerPlayer, leaderPlayer, data))) {
                                                    this.challenges.add(new Challenge(leader.getUuid(), leader.getName(), data.getID(),
                                                            challengerPlayer.getUUID(), challengerPlayer.getName().getString()));
                                                    for(RewardCommand rc : data.getChallengeCommandsPlayer()) {
                                                        CommandExecutor.run(rc, false, cp, data, leaderPlayer);
                                                    }
                                                    MessageUtils.send(Config.neutral("challenge", challengerPlayer.getName(), data.getVenueName()), leaderPlayer);
                                                }
                                                this.queue.remove(queueData);
                                            }
                                        }
                                    }
                                }
                            } else if (data.getParent().hasNPCLeaders()) {
                                NPCTrainer npc = data.getNPCEntity();
                                if (npc == null || !data.isNPCInBattle()) {
                                    NPCGym parent = data.getParent();
                                    if (!parent.isInUse() && data.getTeam().valid()) {
                                        String message = Config.format("challengeAcceptedResponse",
                                                data.getNPCName(), data.getParent().getQualifiedName()).get();
                                        if (parent instanceof Gym) {
                                            message = ChatFormatting.AQUA + message.replace("%t",
                                                    Config.format("leader"));
                                        } else if (parent instanceof GymDataE4) {
                                            message = ChatFormatting.AQUA + message.replace("%t",
                                                    Config.format("eliteFour"));
                                        } else {
                                            message = ChatFormatting.AQUA + message.replace("%t",
                                                    Config.format("champion"));
                                        }
                                        message = Config.format("prefixNeutral").get() + ChatFormatting.GRAY + message;
                                        MessageUtils.send(Text.of(message), challengerPlayer);
                                        Player pd = AquaGyms.CONFIG.getFor(Player.class, challengerPlayer.getUUID()).getNow(null);

                                        Challenge challenge = new Challenge(null, "", data.getID(),
                                                challengerPlayer.getUUID(), challengerPlayer.getName().getString());

                                        if(Config.settings().challengersSkipTeamSelection) {
                                            AquaGyms.QUEUE.startBattle(challenge, StorageProxy.getParty(challengerPlayer).getAll(),
                                                    true, pd, data.getEliteFourIfPresent());
                                        } else {
                                            AtlantisUI.open(challengerPlayer, new TeamSelectionUI(challenge, true), true);
                                        }

                                        for(RewardCommand rc : data.getChallengeCommandsNPC()) {
                                            CommandExecutor.run(rc, false, cp, data, null);
                                        }
                                        this.cancelChallenges(challengerPlayer.getUUID());
                                        this.queue.remove(queueData);
                                    }
                                }
                            }
                        }
                    } else {
                        this.queue.remove(queueData);
                    }
                }
            }

            for(DelayedChallenge delayedChallenge : this.delayedChallenges) {
                if(delayedChallenge.getTime() + Config.settings().getQueueTeleportDelay() < System.currentTimeMillis()) {
                    GymData data = delayedChallenge.getChallenge().getGymData();
                    this.startBattle(delayedChallenge.getChallenge(), delayedChallenge.getChallengerTeam(), delayedChallenge.isNpc(), true,
                            AquaGyms.CONFIG.getFor(Player.class, delayedChallenge.getChallenge().getChallenger()).getNow(null), data.getEliteFourIfPresent());
                    this.delayedChallenges.remove(delayedChallenge);
                }
            }

            for(Challenge challenge : this.challenges) {
                if(challenge.getCreatedAt() + Config.settings().challengeExpiryTime * 1000L < System.currentTimeMillis()) {
                    this.challenges.remove(challenge);
                    ServerPlayer leader = challenge.getLeaderPlayer();
                    ServerPlayer challenger = challenge.getChallengerPlayer();
                    if (leader != null) {
                        MessageUtils.send(Config.neutral("timeoutL"), leader);
                    }
                    if(challenger != null) {
                        MessageUtils.send(Config.neutral("timeoutC"), challenger);
                        AtlantisUI.open(challenger, null);
                    }
                }
            }
        }
    }

    public Challenge getChallengeForLeader(UUID leader) {
        for(Challenge challenge : this.challenges) {
            if (challenge.getLeader().equals(leader)) {
                return challenge;
            }
        }
        return null;
    }

    public List<QueueData> getQueueForLeader(UUID leader) {
        ArrayList<QueueData> queue = Lists.newArrayList();
        for(QueueData queueData : this.queue) {
            if(queueData.getData().isLeader(leader)) {
                queue.add(queueData);
            }
        }
        return queue;
    }

    @SubscribeEvent
    public void onLogOff(PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {
            this.cancelChallenges(player.getUUID());
            this.removeFromQueue(player);
        }
    }
}
