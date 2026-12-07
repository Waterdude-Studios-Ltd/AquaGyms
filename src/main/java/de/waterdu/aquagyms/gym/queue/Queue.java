package de.waterdu.aquagyms.gym.queue;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.api.AddChallengeEvent;
import de.waterdu.aquagyms.api.AquaGymsEvents;
import de.waterdu.aquagyms.api.CancelChallengeEvent;
import de.waterdu.aquagyms.api.JoinQueueEvent;
import de.waterdu.aquagyms.api.LeaveQueueEvent;
import de.waterdu.aquagyms.api.StartBattleEvent;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.GymBattles;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.EconomyHelper;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.ui.players.gym.TeamSelectionUI;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.common.event.entity.PlayerEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.server.ServerTickEventPayload;
import de.waterdu.atlantis.mod.wrapper.modloader.event.UEvent;
import de.waterdu.atlantis.mod.wrapper.pokemon.entity.UTrainer;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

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
        Mods.modLoader().event(UEvent.SERVER_TICK_PRE).listen(this::onTick);
        Mods.modLoader().event(UEvent.LOG_OUT).listen(this::onLogOff);
    }

    // empty = OK
    // else = error string
    public String addToQueue(UUID uuid, String name, GymData data) {
        ServerPlayer player = PlayerHelper.getPlayerForUUID(uuid);
        JoinQueueEvent event = new JoinQueueEvent(player, data);
        if (!AquaGymsEvents.post(event)) {
            if (player != null) {
                Player gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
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
        for (QueueData data : this.queue) {
            if (data.getPlayer().equals(uuid)) {
                return data.getData();
            }
        }
        return null;
    }

    public Challenge getActiveChallenge(ServerPlayer player) {
        return this.getActiveChallenge(player.getUUID());
    }

    public Challenge getActiveChallenge(UUID uuid) {
        for (Challenge challenge : this.challenges) {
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
        if (result) {
            AquaGymsEvents.post(new LeaveQueueEvent(player));
        }
        return result;
    }

    public void cancelChallenges(UUID uuid) {
        for (Challenge challenge : this.challenges) {
            if (challenge.getChallenger().equals(uuid)) {
                AquaGymsEvents.post(new CancelChallengeEvent(challenge, false));
                this.challenges.remove(challenge);
            } else if (challenge.getLeader().equals(uuid)) {
                AquaGymsEvents.post(new CancelChallengeEvent(challenge, true));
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
        for (Challenge challenge : this.challenges) {
            if (challenge.getLeader().equals(leader.getUUID())) {
                challenges.add(challenge);
            }
        }
        return challenges;
    }

    public boolean startBattle(Challenge challenge, List<? extends UPokemon<?>> challengerTeam, boolean npc, Player gp, EliteFour eliteFour) throws PokemonImportException {
        return this.startBattle(challenge, challengerTeam, npc, false, false, gp, eliteFour);
    }

    /**
     * Starts a challenge. The first call takes the fee and teleports both sides; the battle itself starts from a
     * delayed call once the teleport delay has passed, with {@code waited} set.
     */
    public boolean startBattle(Challenge challenge, List<? extends UPokemon<?>> challengerTeam, boolean npc, boolean waited, boolean feePaid, Player gp, EliteFour eliteFour) throws PokemonImportException {
        if (eliteFour != null) {
            PlayerHelper.markTeam(challengerTeam, gp, eliteFour);
        }

        ServerPlayer challenger = challenge.getChallengerPlayer();

        ServerPlayer leader = challenge.getLeaderPlayer();
        GymData data = challenge.getGymData();
        NPCGym parent = data.getParent();

        if (challenger != null) {
            if (!parent.isInUse()) {
                int fee = data.getFee(gp);
                if (!waited && !feePaid && fee > 0 && EconomyHelper.isAvailable()) {
                    var payer = challenger;
                    var payee = leader;
                    EconomyHelper.withdraw(payer, fee).thenAccept(paid -> Concurrency.sync(() -> {
                        if (!paid) {
                            MessageUtils.send(Config.negative("battleFeeCantAfford", fee), payer);
                            this.cancelChallenges(payer.getUUID());
                            return;
                        }
                        if (data.giveFeeToLeader && payee != null) {
                            EconomyHelper.deposit(payee, fee);
                            MessageUtils.send(Config.neutral("battleFeePaid", fee), payee);
                        }
                        MessageUtils.send(Config.neutral("battleFee", fee), payer);
                        try {
                            this.startBattle(challenge, challengerTeam, npc, false, true, gp, eliteFour);
                        } catch (PokemonImportException e) {
                            TridentLogger.error("Unable to start gym battle", e);
                        }
                    }));
                    return true;
                }

                if (npc && data.getParent().hasNPCLeaders()) {
                    BattleRulesAG rules = data.getBattleRulesNPC();
                    String validateChallenger = rules.validate(challenger, challengerTeam, false);
                    if (!validateChallenger.isEmpty()) {
                        MessageUtils.send(Config.negative("teamNotSuitable", validateChallenger), challenger);
                        this.cancelChallenges(challenger.getUUID());
                        return false;
                    }

                    UTrainer<?> trainer;
                    try {
                        challenger = parent.teleportToChallengerPos(challenger);
                        if (!waited) {
                            this.delayedChallenges.add(new DelayedChallenge(System.currentTimeMillis(), challenge, challengerTeam, true));
                            this.cancelChallenges(challenger.getUUID());
                            return false;
                        }
                        data.killNPC();
                        trainer = data.spawnNPC();
                        data.setupNPC(gp, trainer, false);
                    } catch (Exception e) {
                        TridentLogger.error("Unable to set up the gym NPC", e);
                        return false;
                    }

                    if (!(trainer.entity() instanceof LivingEntity trainerEntity) || AquaGymsEvents.post(new StartBattleEvent(challenger, trainerEntity, data))) {
                        gp.teleportToLastLocation(data);
                        return false;
                    }
                    Mods.pokemon().party(PlayerReference.get(challenger)).retrieveAll();
                    var battleChallenger = challenger;
                    GymBattles.expect(battleChallenger, trainerEntity, data, true);
                    Mods.pokemon().startTrainerBattle(battleChallenger, challengerTeam, trainer, data.getTrainerSettings(), rules.getBattleSettings(data, true)).thenAccept(battle -> {
                        if (battle == null) {
                            GymBattles.forget(battleChallenger.getUUID());
                            gp.teleportToLastLocation(data);
                        } else {
                            data.getStats().addMatch(true);
                            MessageUtils.send(Config.positive("battleStart", data.getNPCName(), parent.getQualifiedName()), battleChallenger);
                        }
                    });
                } else {
                    Player lp = AquaGyms.CONFIG.now(Player.class, leader.getUUID());
                    List<UPokemon<?>> leaderTeam = PlayerHelper.getMarkedTeam(lp, data, true);

                    BattleRulesAG rules = data.getBattleRulesPlayer();
                    String validateChallenger = rules.validate(challenger, challengerTeam, false);
                    if (!validateChallenger.isEmpty()) {
                        MessageUtils.send(Config.negative("teamNotSuitable", validateChallenger), challenger);
                        MessageUtils.send(Config.neutral("teamNotSuitableC"), leader);
                        return false;
                    }

                    if (!data.getParent().hasVirtualPokemon()) {
                        String validateLeader = rules.validate(leader, leaderTeam, true);
                        if (!validateLeader.isEmpty()) {
                            MessageUtils.send(Config.negative("teamNotSuitable", validateLeader), leader);
                            MessageUtils.send(Config.neutral("teamNotSuitableL"), challenger);
                            this.addToQueue(challenger, data);
                            return false;
                        }
                    }

                    if (!AquaGymsEvents.post(new StartBattleEvent(challenger, leader, data))) {
                        challenger = parent.teleportToChallengerPos(challenger);
                        data.killNPC();
                        leader = parent.teleportToLeaderPos(leader);

                        if (!waited) {
                            this.delayedChallenges.add(new DelayedChallenge(System.currentTimeMillis(), challenge, challengerTeam, npc));
                            this.cancelChallenges(challenger.getUUID());
                            return false;
                        }

                        var battleLeader = leader;
                        var battleChallenger = challenger;
                        GymBattles.expect(battleChallenger, battleLeader, data, false);
                        Mods.pokemon().startPlayerBattle(battleLeader, leaderTeam, battleChallenger, challengerTeam, rules.getBattleSettings(data, true)).thenAccept(battle -> {
                            if (battle == null) {
                                GymBattles.forget(battleChallenger.getUUID());
                            } else {
                                data.getStats().addMatch(false);
                                MessageUtils.send(Config.positive("battleStart", battleLeader.getName(), parent.getQualifiedName()), battleChallenger);
                                MessageUtils.send(Config.positive("battleStartL", battleChallenger.getName()), battleLeader);
                            }
                        });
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

    private InteractionResult onTick(ServerTickEventPayload.Pre payload) {
        try {
            this.tick();
        } catch (PokemonImportException e) {
            TridentLogger.error("Unable to process the gym queue", e);
        }
        return InteractionResult.PASS;
    }

    private void tick() throws PokemonImportException {
        {
            this.interval++;
            if (this.interval >= Config.settings().getQueueCheckInterval()) {
                this.interval = 0;
                for (QueueData queueData : this.queue) {
                    UUID uuid = queueData.getPlayer();
                    GymData data = queueData.getData();
                    ServerPlayer challengerPlayer = PlayerHelper.getPlayerForUUID(uuid);
                    if (challengerPlayer != null) {
                        Player cp = AquaGyms.CONFIG.get(Player.class, challengerPlayer.getUUID()).getNow(null);
                        if (!data.getParent().isInUse()) {
                            if (data.isALeaderOnline(cp)) {
                                for (de.waterdu.aquagyms.gym.structures.data.Player leader : data.getLeaders()) {
                                    ServerPlayer leaderPlayer = leader.getPlayer();
                                    if (leaderPlayer != null && leader.getTeam().valid()) {
                                        Player gp = AquaGyms.CONFIG.get(Player.class, leaderPlayer.getUUID()).getNow(null);
                                        if (gp.isOpen(data)) {
                                            boolean busy = false;
                                            for (Challenge challenge : this.challenges) {
                                                if (challenge.getLeader().equals(leaderPlayer.getUUID())) {
                                                    busy = true;
                                                    break;
                                                }
                                            }

                                            if (!busy) {
                                                if (!AquaGymsEvents.post(new AddChallengeEvent(challengerPlayer, leaderPlayer, data))) {
                                                    this.challenges.add(new Challenge(leader.getUuid(), leader.getName(), data.getID(),
                                                            challengerPlayer.getUUID(), challengerPlayer.getName().getString()));
                                                    for (RewardCommand rc : data.getChallengeCommandsPlayer()) {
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
                                if (!data.isNPCInBattle()) {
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
                                        Player pd = AquaGyms.CONFIG.get(Player.class, challengerPlayer.getUUID()).getNow(null);

                                        Challenge challenge = new Challenge(null, "", data.getID(),
                                                challengerPlayer.getUUID(), challengerPlayer.getName().getString());

                                        if (Config.settings().challengersSkipTeamSelection) {
                                            AquaGyms.QUEUE.startBattle(challenge, Mods.pokemon().party(PlayerReference.get(challengerPlayer)).all(),
                                                    true, pd, data.getEliteFourIfPresent());
                                        } else {
                                            AtlantisUI.open(challengerPlayer, new TeamSelectionUI(challenge, true), true);
                                        }

                                        for (RewardCommand rc : data.getChallengeCommandsNPC()) {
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

            for (DelayedChallenge delayedChallenge : this.delayedChallenges) {
                if (delayedChallenge.getTime() + Config.settings().getQueueTeleportDelay() < System.currentTimeMillis()) {
                    GymData data = delayedChallenge.getChallenge().getGymData();
                    this.startBattle(delayedChallenge.getChallenge(), delayedChallenge.getChallengerTeam(), delayedChallenge.isNpc(), true, true,
                            AquaGyms.CONFIG.get(Player.class, delayedChallenge.getChallenge().getChallenger()).getNow(null), data.getEliteFourIfPresent());
                    this.delayedChallenges.remove(delayedChallenge);
                }
            }

            for (Challenge challenge : this.challenges) {
                if (challenge.getCreatedAt() + Config.settings().challengeExpiryTime * 1000L < System.currentTimeMillis()) {
                    this.challenges.remove(challenge);
                    ServerPlayer leader = challenge.getLeaderPlayer();
                    ServerPlayer challenger = challenge.getChallengerPlayer();
                    if (leader != null) {
                        MessageUtils.send(Config.neutral("timeoutL"), leader);
                    }
                    if (challenger != null) {
                        MessageUtils.send(Config.neutral("timeoutC"), challenger);
                        AtlantisUI.open(challenger, null);
                    }
                }
            }
        }
    }

    public Challenge getChallengeForLeader(UUID leader) {
        for (Challenge challenge : this.challenges) {
            if (challenge.getLeader().equals(leader)) {
                return challenge;
            }
        }
        return null;
    }

    public List<QueueData> getQueueForLeader(UUID leader) {
        ArrayList<QueueData> queue = Lists.newArrayList();
        for (QueueData queueData : this.queue) {
            if (queueData.getData().isLeader(leader)) {
                queue.add(queueData);
            }
        }
        return queue;
    }

    private InteractionResult onLogOff(PlayerEventPayload.LogOut payload) {
        if (payload.player() instanceof ServerPlayer player) {
            this.cancelChallenges(player.getUUID());
            this.removeFromQueue(player);
        }
        return InteractionResult.PASS;
    }
}
