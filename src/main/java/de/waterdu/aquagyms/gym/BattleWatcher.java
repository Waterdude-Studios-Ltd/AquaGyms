package de.waterdu.aquagyms.gym;

import com.pixelmonmod.pixelmon.Pixelmon;
import com.pixelmonmod.pixelmon.api.battles.BattleEndCause;
import com.pixelmonmod.pixelmon.api.battles.BattleResults;
import com.pixelmonmod.pixelmon.api.events.ExperienceGainEvent;
import com.pixelmonmod.pixelmon.api.events.battles.BattleEndEvent;
import com.pixelmonmod.pixelmon.api.events.battles.BattleStartedEvent;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.battles.BattleRegistry;
import com.pixelmonmod.pixelmon.battles.controller.BattleController;
import com.pixelmonmod.pixelmon.battles.controller.participants.BattleParticipant;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import com.pixelmonmod.pixelmon.quests.exceptions.InvalidQuestArgsException;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.Logger;
import de.waterdu.aquagyms.api.EndBattleEvent;
import de.waterdu.aquagyms.api.quests.DefeatGymObjective;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class BattleWatcher {

    public BattleWatcher() {
        MinecraftForge.EVENT_BUS.register(this);
        Pixelmon.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onBattleStart(BattleStartedEvent.Pre event) {
        LivingEntity p1 = event.getTeamOne()[0].getEntity();
        LivingEntity p2 = event.getTeamTwo()[0].getEntity();
        if((p1 instanceof NPCTrainer && p2 instanceof ServerPlayer) || (p1 instanceof ServerPlayer && p2 instanceof NPCTrainer)) {
            NPCTrainer leader = (NPCTrainer)(p1 instanceof NPCTrainer ? p1 : p2);
            ServerPlayer challenger = (ServerPlayer)(p1 instanceof ServerPlayer ? p1 : p2);
            PlayerPartyStorage pps = StorageProxy.getParty(challenger);
            Player challengerGP = AquaGyms.CONFIG.getFor(Player.class, challenger.getUUID()).getNow(null);
            if(leader.getPersistentData().hasUUID(Gym.PERMANENT_NPC_ID)) {
                this.startPermanentGymLeaderBattle(leader, challenger, challengerGP, pps, event);
            } else if(leader.getPersistentData().hasUUID(EliteFour.PERMANENT_NPC_ID)) {
                this.startPermanentE4LeaderBattle(leader, challenger, challengerGP, pps, event);
            } else if(leader.getPersistentData().contains(GymData.IS_GYM_NPC)) {
                if (leader.getPersistentData().contains(GymData.GYM_ID) && leader.getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                    UUID challengerUUID = leader.getPersistentData().getUUID(GymData.GYM_CHALLENGER);
                    if(challengerUUID != null && challengerUUID.equals(challenger.getUUID())) {
                        this.initBattle(leader, challenger, true);
                    } else {
                        event.setCanceled(true);
                        this.send(challenger, Config.negative("battleMustQueue"));
                        challenger.closeContainer();
                        pps.retrieveAll(AquaGyms.MODNAME);
                    }
                }
            }
        } else if(p1 instanceof ServerPlayer && p2 instanceof ServerPlayer) {
            ServerPlayer player1 = (ServerPlayer) p1;
            ServerPlayer player2 = (ServerPlayer) p2;
            if((player1.getPersistentData().contains(GymData.GYM_ID) && player1.getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) ||
                    (player2.getPersistentData().contains(GymData.GYM_ID) && player2.getPersistentData().hasUUID(GymData.GYM_CHALLENGER))) {
                ServerPlayer leader = player1.getPersistentData().contains(GymData.GYM_ID) ? player1 : player2;
                ServerPlayer challenger = player1.getPersistentData().contains(GymData.GYM_ID) ? player2 : player1;
                this.initBattle(leader, challenger, false);
            }
        }
    }

    private void startPermanentGymLeaderBattle(NPCTrainer leader, ServerPlayer challenger, Player challengerGP,
                                               PlayerPartyStorage pps, BattleStartedEvent event) {
        Gym gym = AquaGyms.CONFIG.getFor(Gym.class, leader.getPersistentData().getUUID(Gym.PERMANENT_NPC_ID)).getNow(null);
        if(gym != null) {
            Iterator<GymData> iterator = gym.getGymData().iterator();
            GymData data = iterator.next();
            if(!challengerGP.hasBadge(data, false)) {
                if(data.hasRequirements(challengerGP)) {
                    if(data.hasQuestRequirements(challengerGP)) {
                        long cooldown = data.isOnCooldown(challenger.getUUID());
                        if (cooldown == -1) {
                            String validate = data.getBattleRulesNPC().validate(challenger, false);
                            if (validate.isEmpty()) {
                                leader.getPersistentData().putString(GymData.GYM_ID, data.getID());
                                leader.getPersistentData().putUUID(GymData.GYM_CHALLENGER, challenger.getUUID());
                                this.initBattle(leader, challenger, true);
                                this.send(challenger, Config.positive("battleStart", data.getNPCName(), data.getParent().getQualifiedName()));
                            } else {
                                event.setCanceled(true);
                                this.send(challenger, Config.negative("teamNotSuitable2", validate));
                                challenger.closeContainer();
                                pps.retrieveAll(AquaGyms.MODNAME);
                            }
                        } else {
                            event.setCanceled(true);
                            this.send(challenger, Config.negative("battleCooldown", data.getParent().getQualifiedName(), TimeHelper.millisecondsToHoursAndMinutes(cooldown)));
                            challenger.closeContainer();
                            pps.retrieveAll(AquaGyms.MODNAME);
                        }
                    } else {
                        event.setCanceled(true);
                        this.send(challenger, Config.negative("questRequirementsErr", data.getParent().getQualifiedName()));
                        challenger.closeContainer();
                        pps.retrieveAll(AquaGyms.MODNAME);
                    }
                } else {
                    event.setCanceled(true);
                    this.send(challenger, Config.negative("battleRequirements", data.getParent().getQualifiedName()));
                    challenger.closeContainer();
                    pps.retrieveAll(AquaGyms.MODNAME);
                }
            } else {
                event.setCanceled(true);
                this.send(challenger, Config.negative("alreadyDefeatedSpecific", data.getParent().getQualifiedName()));
                challenger.closeContainer();
                pps.retrieveAll(AquaGyms.MODNAME);
            }
        }
    }

    private void startPermanentE4LeaderBattle(NPCTrainer leader, ServerPlayer challenger, Player challengerGP,
                                               PlayerPartyStorage pps, BattleStartedEvent event) {
        EliteFour e4 = AquaGyms.CONFIG.getFor(EliteFour.class, leader.getPersistentData().getUUID(EliteFour.PERMANENT_NPC_ID)).getNow(null);
        if(e4 != null) {
            int ordinal = leader.getPersistentData().getInt(EliteFour.PERMANENT_NPC_ID_ORDINAL);
            Difficulty difficulty = Config.settings().getE4Difficulty(e4.getAllowedDifficultyIDs().get(0));
            GymDataE4 gde4 = e4.getDataEliteFour(difficulty, ordinal);
            if(gde4 != null) {
                GymData data = gde4.getData();
                if (!challengerGP.hasBadge(data, false)) {
                    if (data.hasRequirements(challengerGP)) {
                        if (data.hasQuestRequirements(challengerGP)) {
                            long cooldown = data.isOnCooldown(challenger.getUUID());
                            if (cooldown == -1) {
                                if(!e4.canFight(ordinal, challengerGP)) {
                                    event.setCanceled(true);
                                    challenger.closeContainer();
                                    pps.retrieveAll(AquaGyms.MODNAME);
                                    return;
                                }

                                String validate = data.getBattleRulesNPC().validate(challenger, false);
                                if (validate.isEmpty()) {
                                    leader.getPersistentData().putString(GymData.GYM_ID, data.getID());
                                    leader.getPersistentData().putUUID(GymData.GYM_CHALLENGER, challenger.getUUID());
                                    if(ordinal == 0) {
                                        challengerGP.setActiveE4Challenge(e4, difficulty);
                                    }
                                    this.initBattle(leader, challenger, true);
                                    this.send(challenger, Config.positive("battleStart", data.getNPCName(), data.getParent().getQualifiedName()));
                                } else {
                                    event.setCanceled(true);
                                    this.send(challenger, Config.negative("teamNotSuitable2", validate));
                                    challenger.closeContainer();
                                    pps.retrieveAll(AquaGyms.MODNAME);
                                }
                            } else {
                                event.setCanceled(true);
                                this.send(challenger, Config.negative("battleCooldown", data.getParent().getQualifiedName(), TimeHelper.millisecondsToHoursAndMinutes(cooldown)));
                                challenger.closeContainer();
                                pps.retrieveAll(AquaGyms.MODNAME);
                            }
                        } else {
                            event.setCanceled(true);
                            this.send(challenger, Config.negative("questRequirementsErr", data.getParent().getQualifiedName()));
                            challenger.closeContainer();
                            pps.retrieveAll(AquaGyms.MODNAME);
                        }
                    } else {
                        event.setCanceled(true);
                        this.send(challenger, Config.negative("battleRequirements", data.getParent().getQualifiedName()));
                        challenger.closeContainer();
                        pps.retrieveAll(AquaGyms.MODNAME);
                    }
                } else {
                    event.setCanceled(true);
                    this.send(challenger, Config.negative("wrongE4MemberPast"));
                    challenger.closeContainer();
                    pps.retrieveAll(AquaGyms.MODNAME);
                }
            }
        }
    }

    @SubscribeEvent
    public void onGainXP(ExperienceGainEvent event) {
        ServerPlayer player = event.pokemon.getPlayerOwner();
        if(player != null) {
            BattleController bc = BattleRegistry.getBattle(player);
            if (bc != null) {
                if (bc.participants.size() == 2) {
                    LivingEntity p1 = bc.participants.get(0).getEntity();
                    LivingEntity p2 = bc.participants.get(1).getEntity();
                    LivingEntity challenger = null;
                    LivingEntity leader = null;
                    if (p1.getPersistentData().contains(GymData.GYM_ID) && p1.getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                        leader = p1;
                        challenger = p2;
                    } else if (p2.getPersistentData().contains(GymData.GYM_ID) && p2.getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                        leader = p2;
                        challenger = p1;
                    }
                    if (challenger != null && leader != null) {
                        UUID challengerID = leader.getPersistentData().getUUID(GymData.GYM_CHALLENGER);
                        if (challengerID != null && challengerID.equals(challenger.getUUID())) {
                            Settings settings = Config.settings();
                            if (event.pokemon.getEntity().getOwner() == leader) {
                                if (!settings.leadersLevelInBattle) {
                                    event.setExperience(0);
                                    event.setCanceled(true);
                                }
                            } else {
                                if (!settings.playersLevelInBattle) {
                                    event.setExperience(0);
                                    event.setCanceled(true);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void initBattle(LivingEntity leader, ServerPlayer challenger, boolean npc) {
        GymData data = Gyms.getData(leader.getPersistentData().getString(GymData.GYM_ID));
        Player gp = AquaGyms.CONFIG.getFor(Player.class, challenger.getUUID()).getNow(null);

        if(data == null) {
            AquaGyms.LOG.error("Missing GymData: {}", leader.getPersistentData().getString(GymData.GYM_ID));
            return;
        }

        UUID challengerID = leader.getPersistentData().getUUID(GymData.GYM_CHALLENGER);

        if(challengerID != null && challengerID.equals(challenger.getUUID())) {
            data.setOnCooldown(gp);
            if(npc) {
                for(RewardCommand rc : data.getStartCommandsNPC()) {
                    CommandExecutor.run(rc, false, gp, data, null);
                }
            } else {
                for(RewardCommand rc : data.getStartCommandsPlayer()) {
                    CommandExecutor.run(rc, false, gp, data, (ServerPlayer)leader);
                }
            }

            Text e4Message = Config.format("fightingE4Message");
            Text championMessage = Config.format("fightingChampionMessage");
            Text message = Text.empty();
            if(!e4Message.isEmpty() && data.getParent() instanceof GymDataE4) {
                message = e4Message
                        .replace("%p", challenger.getName().getString())
                        .replace("%l", npc ? "NPC" : leader.getName().getString())
                        .replace("%g", data.getVenueName());
            } else if(!championMessage.isEmpty() && data.getParent() instanceof GymDataChampion) {
                message = championMessage
                        .replace("%p", challenger.getName().getString())
                        .replace("%l", npc ? "NPC" : leader.getName().getString())
                        .replace("%g", data.getVenueName());
            }
            message = message.trim();
            if(!message.isEmpty()) {
                MessageUtils.sendToAll(Config.format("prefixNeutral").append(message));
            }
        }
    }

    private void send(LivingEntity sender, String message) {
        this.send(sender.createCommandSourceStack(), message);
    }

    private void send(CommandSourceStack sender, String message) {
        if(!message.trim().isEmpty()) {
            MessageUtils.send(message, sender);
        }
    }

    private void send(LivingEntity sender, Text message) {
        this.send(sender.createCommandSourceStack(), message);
    }

    private void send(CommandSourceStack sender, Text message) {
        if(!message.trim().isEmpty()) {
            MessageUtils.send(message, sender);
        }
    }

    @SubscribeEvent
    public void onBattleEnd(BattleEndEvent event) throws InvalidQuestArgsException {
        if(event.getResults().size() == 2) {
            BattleParticipant bp1 = null;
            BattleParticipant bp2 = null;
            BattleResults br1 = null;
            BattleResults br2 = null;
            boolean firstDone = false;
            for(Map.Entry<BattleParticipant, BattleResults> entry : event.getResults().entrySet()) {
                if(firstDone) {
                    bp2 = entry.getKey();
                    br2 = entry.getValue();
                } else {
                    bp1 = entry.getKey();
                    br1 = entry.getValue();
                    firstDone = true;
                }
            }
            if(bp1 != null && bp2 != null && br1 != null && br2 != null && bp1.getEntity() != null && bp2.getEntity() != null) {
                LivingEntity leader;
                LivingEntity challenger;
                BattleResults challengerResults;

                if(bp1.getEntity().getPersistentData().contains(GymData.GYM_ID) && bp1.getEntity().getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                    leader = bp1.getEntity();
                    challenger = bp2.getEntity();
                    challengerResults = br2;
                } else if(bp2.getEntity().getPersistentData().contains(GymData.GYM_ID) && bp2.getEntity().getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                    leader = bp2.getEntity();
                    challenger = bp1.getEntity();
                    challengerResults = br1;
                } else {
                    return;
                }

                if(leader != null && challenger != null) {
                    GymData data = Gyms.getData(leader.getPersistentData().getString(GymData.GYM_ID));
                    NPCGym parent = data.getParent();
                    UUID challengerID = leader.getPersistentData().getUUID(GymData.GYM_CHALLENGER);
                    leader.getPersistentData().remove(GymData.GYM_ID);
                    leader.getPersistentData().remove(GymData.GYM_CHALLENGER);
                    if (challengerID.equals(challenger.getUUID()) && challenger instanceof ServerPlayer) {
                        ServerPlayer challengerPlayer = (ServerPlayer) challenger;
                        Player gp = Config.player(challengerPlayer).getNow(null);
                        boolean npc = leader instanceof NPCTrainer;
                        EliteFour e4 = null;
                        if (parent instanceof GymDataE4) {
                            e4 = ((GymDataE4) parent).getParent();
                        } else if (parent instanceof GymDataChampion) {
                            e4 = ((GymDataChampion) parent).getParent();
                        }

                        boolean abnormal = event.isAbnormal();

                        boolean forced = event.getCause() == BattleEndCause.FORCE;
                        boolean disqualified = event.getCause() == BattleEndCause.FLEE;
                        if (forced || disqualified) {
                            Settings settings = Config.settings();
                            if(forced ? settings.isChallengerLoseOnEndbattle() : settings.isChallengerLoseOnDisqualify()) {
                                challengerResults = BattleResults.DEFEAT;
                                abnormal = false;
                            } else if(forced ? settings.isStalemateOnEndbattle() : settings.isStalemateOnDisqualify()) {
                                abnormal = true;
                            }
                        }

                        if(challengerPlayer.hasDisconnected()) {
                            abnormal = false;
                            challengerResults = BattleResults.DEFEAT;
                        }

                        if (abnormal) {
                            data.clearCooldown(challenger.getUUID());
                            this.send(leader, Config.negative("battleErrorL"));
                            this.send(challenger, Config.negative("battleErrorC"));
                            this.resetLeader(leader, data, challengerResults);
                            this.resetChallenger(challenger);
                            gp.teleportToLastLocation(data);
                            AquaGyms.EVENT_BUS.post(new EndBattleEvent(challengerPlayer, challengerResults, leader, data, true));
                            data.getStats().addAbnormal(npc);
                        } else {
                            boolean draw = br1 == BattleResults.DRAW || br2 == BattleResults.DRAW;
                            if (!draw) {
                                if (challengerResults == BattleResults.VICTORY) {
                                    PlayerPartyStorage pps = StorageProxy.getParty(challengerPlayer);
                                    pps.getQuestData().receive("DEFEAT_GYM", data.getUUID());

                                    this.send(challenger, Config.neutral("battleVictoryC", leader.getName(), parent.getQualifiedName()));
                                    this.send(leader, Config.negative("battleDefeatL", challenger.getName()));
                                    if(!Config.format("battleVictoryO").isEmpty()) {
                                        MessageUtils.sendToAllExcept(Config.neutral("battleVictoryO", challenger.getName(), leader.getName(), parent.getQualifiedName()), p -> p.getUUID().equals(challengerID));
                                    }

                                    boolean addedBadge;
                                    if (e4 != null) {
                                        addedBadge = gp.onWinE4Battle(leader.getName().getString());
                                    } else {
                                        addedBadge = gp.addBadge(data, leader.getName().getString());
                                    }

                                    if (npc) {
                                        for (RewardCommand rc : data.getPlayerWinCommandsNPC()) {
                                            CommandExecutor.run(rc, !addedBadge, gp, data, null);
                                        }
                                    } else {
                                        for (RewardCommand rc : data.getPlayerWinCommandsPlayer()) {
                                            CommandExecutor.run(rc, !addedBadge, gp, data, (ServerPlayer) leader);
                                        }
                                    }

                                    gp.setLastFought(data);

                                    StorageProxy.getParty(challengerPlayer).getQuestData().receive(
                                            DefeatGymObjective.IDENTIFIER, data.getUUID());

                                    data.getStats().addLoss(npc);
                                } else {
                                    this.send(leader, Config.neutral("battleVictoryL", challenger.getName()));
                                    this.send(challenger, Config.negative("battleDefeatC", leader.getName(), parent.getQualifiedName()));

                                    if (npc) {
                                        for (RewardCommand rc : data.getPlayerLoseCommandsNPC()) {
                                            CommandExecutor.run(rc, false, gp, data, null);
                                        }
                                    } else {
                                        for (RewardCommand rc : data.getPlayerLoseCommandsPlayer()) {
                                            CommandExecutor.run(rc, false, gp, data, (ServerPlayer)leader);
                                        }
                                    }

                                    if (parent instanceof GymDataChampion || parent instanceof GymDataE4) {
                                        gp.onLoseE4Battle();
                                    }

                                    data.getStats().addWin(npc);
                                }
                            } else {
                                this.send(leader, Config.neutral("battleDrawL", challenger.getName()));
                                this.send(challenger, Config.neutral("battleDrawC", leader.getName(), parent.getQualifiedName()));
                                data.getStats().addDraw(npc);
                            }
                            this.resetLeader(leader, data, challengerResults);
                            this.resetChallenger(challenger);
                            gp.teleportToLastLocation(data);
                            Logger.log(leader, challengerPlayer, challengerResults);
                            AquaGyms.EVENT_BUS.post(new EndBattleEvent(challengerPlayer, challengerResults, leader, data, false));
                        }
                    }
                }
            }
        }
    }

    private void resetChallenger(LivingEntity challenger) {
        if(challenger instanceof ServerPlayer) {
            ServerPlayer challengerPlayer = (ServerPlayer) challenger;
            PlayerHelper.clearTempTeam(challengerPlayer);
        }
    }

    private void resetLeader(LivingEntity leader, GymData data, BattleResults challengerResults) {
        if (leader instanceof ServerPlayer) {
            ServerPlayer leaderPlayer = (ServerPlayer) leader;
            Player lgp = AquaGyms.CONFIG.getFor(Player.class, leaderPlayer.getUUID()).getNow(null);
            this.updatePlayer(data.getLeaderPlayerObject(lgp), challengerResults);
            lgp.teleportToLastLocation(data);
            PlayerHelper.clearTempTeam(leaderPlayer);
        } else {
            if (!data.getParent().hasPermanentNPCs()) {
                data.killNPC();
            }
        }
    }

    public void updatePlayer(de.waterdu.aquagyms.gym.structures.data.Player player, BattleResults opponentResults) {
        switch (opponentResults) {
            case VICTORY:
                player.onLose();
                break;
            case DRAW:
                player.onDraw();
                break;
            case FLEE:
            case DEFEAT:
                player.onWin();
                break;
        }
    }
}
