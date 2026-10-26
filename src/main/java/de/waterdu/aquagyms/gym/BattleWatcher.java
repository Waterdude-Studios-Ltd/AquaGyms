package de.waterdu.aquagyms.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.Logger;
import de.waterdu.aquagyms.api.AquaGymsEvents;
import de.waterdu.aquagyms.api.EndBattleEvent;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.common.event.entity.InteractEntityEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.pokemon.BattleEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.pokemon.ExperienceGainEventPayload;
import de.waterdu.atlantis.mod.wrapper.modloader.event.UEvent;
import de.waterdu.atlantis.mod.wrapper.pokemon.entity.UTrainer;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.server.ServerUtils;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public class BattleWatcher {

    public BattleWatcher() {
        var loader = Mods.modLoader();
        loader.event(UEvent.PLAYER_INTERACT_ENTITY).listen(UEvent.Priority.HIGHEST, this::onInteract);
        loader.event(UEvent.POKEMON_BATTLE_START_PRE).listen(this::onBattleStartPre);
        loader.event(UEvent.POKEMON_BATTLE_START_POST).listen(this::onBattleStart);
        loader.event(UEvent.POKEMON_EXPERIENCE_GAIN).listen(this::onGainXP);
        loader.event(UEvent.POKEMON_BATTLE_END).listen(this::onBattleEnd);
    }

    /**
     * Gym NPCs never use the Pokémon mod's own interactions. Right-clicking a permanent NPC challenges it.
     */
    private InteractionResult onInteract(InteractEntityEventPayload payload) {
        var data = EntityUtils.persistentData(payload.entity());
        if (!data.contains(GymData.IS_GYM_NPC)) {
            return InteractionResult.PASS;
        }
        if (payload.action() == InteractEntityEventPayload.Action.INTERACT && payload.hand() == InteractionHand.MAIN_HAND) {
            var trainer = Mods.pokemon().trainer(payload.entity());
            if (trainer != null) {
                if (data.hasUUID(Gym.PERMANENT_NPC_ID)) {
                    this.challengePermanentGymLeader(trainer, payload.player(), data.getUUID(Gym.PERMANENT_NPC_ID));
                } else if (data.hasUUID(EliteFour.PERMANENT_NPC_ID)) {
                    this.challengePermanentE4Leader(trainer, payload.player(), data.getUUID(EliteFour.PERMANENT_NPC_ID), data.getInt(EliteFour.PERMANENT_NPC_ID_ORDINAL));
                }
            }
        }
        return InteractionResult.FAIL;
    }

    private boolean canChallenge(GymData data, ServerPlayer challenger, Player challengerGP) {
        if (Mods.pokemon().isInBattle(challenger) || GymBattles.isExpected(challenger.getUUID())) {
            return false;
        }
        if (challengerGP.hasBadge(data, false)) {
            this.send(challenger, Config.negative("alreadyDefeatedSpecific", data.getParent().getQualifiedName()));
            return false;
        }
        if (!data.hasRequirements(challengerGP)) {
            this.send(challenger, Config.negative("battleRequirements", data.getParent().getQualifiedName()));
            return false;
        }
        var cooldown = data.isOnCooldown(challenger.getUUID());
        if (cooldown != -1) {
            this.send(challenger, Config.negative("battleCooldown", data.getParent().getQualifiedName(), TimeHelper.millisecondsToHoursAndMinutes(cooldown)));
            return false;
        }
        var validate = data.getBattleRulesNPC().validate(challenger, false);
        if (!validate.isEmpty()) {
            this.send(challenger, Config.negative("teamNotSuitable2", validate));
            return false;
        }
        return true;
    }

    private void challengePermanentGymLeader(UTrainer<?> leader, ServerPlayer challenger, java.util.UUID gymID) {
        var gym = AquaGyms.CONFIG.now(Gym.class, gymID);
        var challengerGP = AquaGyms.CONFIG.now(Player.class, challenger.getUUID());
        if (gym == null || challengerGP == null || gym.getGymData().isEmpty()) {
            return;
        }
        var data = gym.getGymData().getFirst();
        if (this.canChallenge(data, challenger, challengerGP)) {
            this.startPermanentBattle(leader, challenger, data);
        }
    }

    private void challengePermanentE4Leader(UTrainer<?> leader, ServerPlayer challenger, java.util.UUID e4ID, int ordinal) {
        var e4 = AquaGyms.CONFIG.now(EliteFour.class, e4ID);
        var challengerGP = AquaGyms.CONFIG.now(Player.class, challenger.getUUID());
        if (e4 == null || challengerGP == null) {
            return;
        }
        Difficulty difficulty = Config.settings().getE4Difficulty(e4.getAllowedDifficultyIDs().getFirst());
        GymDataE4 gde4 = e4.getDataEliteFour(difficulty, ordinal);
        if (gde4 == null) {
            return;
        }
        var data = gde4.getData();
        if (challengerGP.hasBadge(data, false)) {
            this.send(challenger, Config.negative("wrongE4MemberPast"));
            return;
        }
        if (!e4.canFight(ordinal, challengerGP) || !this.canChallenge(data, challenger, challengerGP)) {
            return;
        }
        if (ordinal == 0) {
            challengerGP.setActiveE4Challenge(e4, difficulty);
        }
        this.startPermanentBattle(leader, challenger, data);
    }

    private void startPermanentBattle(UTrainer<?> leader, ServerPlayer challenger, GymData data) {
        GymBattles.expect(challenger, leader.entity(), data, true);
        var settings = data.getBattleRulesNPC().getBattleSettings(data, false);
        Mods.pokemon().startTrainerBattle(challenger, null, leader, data.getTrainerSettings(), settings).thenAccept(battle -> {
            if (battle == null) {
                GymBattles.forget(challenger.getUUID());
            } else {
                this.send(challenger, Config.positive("battleStart", data.getNPCName(), data.getParent().getQualifiedName()));
            }
        });
    }

    /**
     * Stops anyone fighting a gym NPC outside of a battle AquaGyms started.
     */
    private InteractionResult onBattleStartPre(BattleEventPayload.StartPre payload) {
        for (var participant : payload.battle().participants()) {
            var entity = participant.entity();
            if (participant.isTrainer() && entity != null && EntityUtils.persistentData(entity).contains(GymData.IS_GYM_NPC)) {
                for (var player : payload.battle().players()) {
                    if (!GymBattles.isExpected(player.getUUID())) {
                        this.send(player, Config.negative("battleMustQueue"));
                        return InteractionResult.FAIL;
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    private InteractionResult onBattleStart(BattleEventPayload.StartPost payload) {
        var context = GymBattles.start(payload.battle());
        if (context != null) {
            context.challengerPlayer().ifPresent(challenger -> this.initBattle(context, challenger));
        }
        return InteractionResult.PASS;
    }

    private InteractionResult onGainXP(ExperienceGainEventPayload payload) {
        var player = payload.player();
        if (player == null || !payload.fromBattle()) {
            return InteractionResult.PASS;
        }
        var context = GymBattles.of(player.getUUID());
        if (context.isPresent()) {
            Settings settings = Config.settings();
            var leader = context.get().leader().equals(player.getUUID());
            if (leader ? !settings.leadersLevelInBattle : !settings.playersLevelInBattle) {
                payload.setExperience(0);
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.PASS;
    }

    private void initBattle(GymBattles.Context context, ServerPlayer challenger) {
        var data = context.data();
        var gp = AquaGyms.CONFIG.now(Player.class, challenger.getUUID());
        if (gp == null) {
            TridentLogger.error("Missing player data for {}", challenger.getName().getString());
            return;
        }

        data.setOnCooldown(gp);
        if (context.npc()) {
            for (RewardCommand rc : data.getStartCommandsNPC()) {
                CommandExecutor.run(rc, false, gp, data, null);
            }
            if (!data.getGreeting().isEmpty()) {
                this.send(challenger, Text.of(data.getNPCName()).append(": ").append(data.getGreeting()));
            }
        } else {
            var leader = ServerUtils.player(context.leader()).orElse(null);
            for (RewardCommand rc : data.getStartCommandsPlayer()) {
                CommandExecutor.run(rc, false, gp, data, leader);
            }
        }

        Text e4Message = Config.format("fightingE4Message");
        Text championMessage = Config.format("fightingChampionMessage");
        Text message = Text.empty();
        var leaderName = context.npc() ? "NPC" : context.leaderName().getString();
        if (!e4Message.isEmpty() && data.getParent() instanceof GymDataE4) {
            message = e4Message
                    .replace("%p", challenger.getName().getString())
                    .replace("%l", leaderName)
                    .replace("%g", data.getVenueName());
        } else if (!championMessage.isEmpty() && data.getParent() instanceof GymDataChampion) {
            message = championMessage
                    .replace("%p", challenger.getName().getString())
                    .replace("%l", leaderName)
                    .replace("%g", data.getVenueName());
        }
        message = message.trim();
        if (!message.isEmpty()) {
            MessageUtils.sendToAll(Config.format("prefixNeutral").append(message));
        }
    }

    private void send(LivingEntity recipient, Text message) {
        if (recipient instanceof ServerPlayer player && !message.trim().isEmpty()) {
            MessageUtils.send(message, player);
        }
    }

    private InteractionResult onBattleEnd(BattleEventPayload.End payload) {
        var context = GymBattles.end(payload.battle());
        if (context == null) {
            return InteractionResult.PASS;
        }
        var data = context.data();
        var parent = data.getParent();
        var challengerPlayer = context.challengerPlayer().orElse(null);
        var gp = AquaGyms.CONFIG.now(Player.class, context.challenger());
        if (challengerPlayer == null || gp == null || parent == null) {
            return InteractionResult.PASS;
        }

        var challengerResults = GymResult.DRAW;
        var leaderResults = GymResult.DRAW;
        for (var entry : payload.results().entrySet()) {
            var participantPlayer = entry.getKey().player();
            var entity = entry.getKey().entity();
            if (participantPlayer != null && participantPlayer.getUUID().equals(context.challenger())) {
                challengerResults = GymResult.of(entry.getValue());
            } else if (entity != null && entity.getUUID().equals(context.leader())) {
                leaderResults = GymResult.of(entry.getValue());
            }
        }

        var leader = context.leaderEntity();
        var leaderName = context.leaderName();
        var npc = context.npc();
        EliteFour e4 = null;
        if (parent instanceof GymDataE4 gde4) {
            e4 = gde4.getParent();
        } else if (parent instanceof GymDataChampion champion) {
            e4 = champion.getParent();
        }

        var abnormal = challengerResults == GymResult.DRAW && leaderResults == GymResult.DRAW;
        if (challengerResults == GymResult.FLEE) {
            Settings settings = Config.settings();
            if (settings.isChallengerLoseOnDisqualify()) {
                challengerResults = GymResult.DEFEAT;
            } else if (settings.isStalemateOnDisqualify()) {
                abnormal = true;
            }
        }

        if (challengerPlayer.hasDisconnected()) {
            abnormal = false;
            challengerResults = GymResult.DEFEAT;
        }

        if (abnormal) {
            data.clearCooldown(context.challenger());
            if (leader != null) {
                this.send(leader, Config.negative("battleErrorL"));
            }
            this.send(challengerPlayer, Config.negative("battleErrorC"));
            this.resetLeader(context, leader, challengerResults);
            gp.teleportToLastLocation(data);
            AquaGymsEvents.post(new EndBattleEvent(challengerPlayer, challengerResults, leader, data, true));
            data.getStats().addAbnormal(npc);
            return InteractionResult.PASS;
        }

        if (challengerResults == GymResult.VICTORY) {
            this.send(challengerPlayer, Config.neutral("battleVictoryC", leaderName, parent.getQualifiedName()));
            if (leader != null) {
                this.send(leader, Config.negative("battleDefeatL", challengerPlayer.getName()));
            }
            if (!Config.format("battleVictoryO").isEmpty()) {
                var message = Config.neutral("battleVictoryO", challengerPlayer.getName(), leaderName, parent.getQualifiedName());
                for (var player : ServerUtils.players()) {
                    if (!player.getUUID().equals(context.challenger())) {
                        MessageUtils.send(message, player);
                    }
                }
            }
            if (npc && !data.getLoseMessage().isEmpty()) {
                this.send(challengerPlayer, Text.of(data.getNPCName()).append(": ").append(data.getLoseMessage()));
            }

            boolean addedBadge = e4 != null ? gp.onWinE4Battle(leaderName.getString()) : gp.addBadge(data, leaderName.getString());
            var leaderPlayer = npc ? null : ServerUtils.player(context.leader()).orElse(null);
            for (RewardCommand rc : npc ? data.getPlayerWinCommandsNPC() : data.getPlayerWinCommandsPlayer()) {
                CommandExecutor.run(rc, !addedBadge, gp, data, leaderPlayer);
            }
            gp.setLastFought(data);
            data.getStats().addLoss(npc);
        } else if (challengerResults == GymResult.DEFEAT) {
            if (leader != null) {
                this.send(leader, Config.neutral("battleVictoryL", challengerPlayer.getName()));
            }
            this.send(challengerPlayer, Config.negative("battleDefeatC", leaderName, parent.getQualifiedName()));
            if (npc && !data.getWinMessage().isEmpty()) {
                this.send(challengerPlayer, Text.of(data.getNPCName()).append(": ").append(data.getWinMessage()));
            }
            var leaderPlayer = npc ? null : ServerUtils.player(context.leader()).orElse(null);
            for (RewardCommand rc : npc ? data.getPlayerLoseCommandsNPC() : data.getPlayerLoseCommandsPlayer()) {
                CommandExecutor.run(rc, false, gp, data, leaderPlayer);
            }
            if (parent instanceof GymDataChampion || parent instanceof GymDataE4) {
                gp.onLoseE4Battle();
            }
            data.getStats().addWin(npc);
        } else {
            if (leader != null) {
                this.send(leader, Config.neutral("battleDrawL", challengerPlayer.getName()));
            }
            this.send(challengerPlayer, Config.neutral("battleDrawC", leaderName, parent.getQualifiedName()));
            data.getStats().addDraw(npc);
        }
        this.resetLeader(context, leader, challengerResults);
        gp.teleportToLastLocation(data);
        Logger.log(leaderName, context.leader(), npc, challengerPlayer, challengerResults);
        AquaGymsEvents.post(new EndBattleEvent(challengerPlayer, challengerResults, leader, data, false));
        return InteractionResult.PASS;
    }

    private void resetLeader(GymBattles.Context context, LivingEntity leader, GymResult challengerResults) {
        var data = context.data();
        if (!context.npc()) {
            var lgp = AquaGyms.CONFIG.now(Player.class, context.leader());
            if (lgp != null) {
                var leaderObject = data.getLeaderPlayerObject(lgp);
                if (leaderObject != null) {
                    this.updatePlayer(leaderObject, challengerResults);
                }
                if (leader != null) {
                    lgp.teleportToLastLocation(data);
                }
            }
        } else if (!data.getParent().hasPermanentNPCs()) {
            data.killNPC();
        }
    }

    public void updatePlayer(de.waterdu.aquagyms.gym.structures.data.Player player, GymResult opponentResults) {
        switch (opponentResults) {
            case VICTORY -> player.onLose();
            case DRAW -> player.onDraw();
            case FLEE, DEFEAT -> player.onWin();
        }
    }
}
