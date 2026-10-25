package de.waterdu.aquagyms.event;

import com.mojang.brigadier.Command;
import com.pixelmonmod.pixelmon.Pixelmon;
import com.pixelmonmod.pixelmon.api.battles.BattleEndCause;
import com.pixelmonmod.pixelmon.api.battles.BattleResults;
import com.pixelmonmod.pixelmon.battles.BattleRegistry;
import com.pixelmonmod.pixelmon.battles.controller.BattleController;
import com.pixelmonmod.pixelmon.battles.controller.participants.BattleParticipant;
import com.pixelmonmod.pixelmon.command.impl.EndBattleCommand;
import com.pixelmonmod.pixelmon.entities.npcs.NPCEntity;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.api.RemoveLeaderEvent;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.ui.leaders.GymManagerUI;
import de.waterdu.aquagyms.ui.leaders.TeamManagerUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.List;

public class Events {

    public Events() {
        MinecraftForge.EVENT_BUS.register(this);
        Pixelmon.EVENT_BUS.register(this);
        AquaGyms.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRunCommand(CommandEvent event) {
        CommandSourceStack sender = event.getParseResults().getContext().getSource();
        Command<CommandSourceStack> command = event.getParseResults().getContext().getCommand();
        if(Config.settings().allowEndBattle) {
            return;
        }
        if(sender.getEntity() instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) sender.getEntity();
            BattleController bc = BattleRegistry.getBattle(player);
            if (bc != null && bc.participants != null && bc.participants.size() == 2) {
                LivingEntity p1 = bc.participants.get(0).getEntity();
                LivingEntity p2 = bc.participants.get(1).getEntity();
                LivingEntity opponent = null;
                BattleParticipant me = null;
                BattleParticipant them = null;
                if (p1.getUUID().equals(player.getUUID())) {
                    opponent = p2;
                    me = bc.participants.get(0);
                    them = bc.participants.get(1);
                } else if (p2.getUUID().equals(player.getUUID())) {
                    opponent = p1;
                    me = bc.participants.get(1);
                    them = bc.participants.get(0);
                }
                if (opponent != null) {
                    if (opponent.getPersistentData().contains(GymData.GYM_ID) && opponent.getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                        if (command instanceof EndBattleCommand) {
                            if(Config.settings().allowEndBattleChallenger) {
                                this.forfeitBattle(bc, me, them);
                            } else {
                                MessageUtils.send(Config.negative("endBattleFailure1"), player);
                                MessageUtils.send(Config.neutral("endBattleFailure2"), opponent);
                            }
                            event.setCanceled(true);
                        }
                    } else if(player.getPersistentData().contains(GymData.GYM_ID) && player.getPersistentData().hasUUID(GymData.GYM_CHALLENGER)) {
                        if (!(command instanceof EndBattleCommand)) {
                            if(Config.settings().allowEndBattleChallenger) {
                                this.forfeitBattle(bc, me, them);
                            } else {
                                MessageUtils.send(Config.negative("endBattleFailure1"), player);
                            }
                            event.setCanceled(true);
                        }
                    }
                }
            }
        }
    }

    private void forfeitBattle(BattleController bc, BattleParticipant forfeiter, BattleParticipant other) {
        HashMap<BattleParticipant, BattleResults> results = new HashMap<>();
        results.put(forfeiter, BattleResults.DEFEAT);
        results.put(other, BattleResults.VICTORY);
        bc.endBattle(BattleEndCause.FORFEIT, results);
    }

    @SubscribeEvent
    public void onJoinWorld(EntityJoinLevelEvent event) {
        if(event.getEntity() instanceof NPCEntity) {
            if (event.getEntity().getPersistentData().getBoolean("Unloaded")) {
                event.setCanceled(true);
            } else if (event.getEntity().getPersistentData().contains(GymData.GYM_ID)) {
                GymData data = Gyms.getData(event.getEntity().getPersistentData().getString(GymData.GYM_ID));
                if (data == null || (data.getNpc() != null && !data.getNpc().equals(event.getEntity().getUUID()))) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {
            player.getPersistentData().remove(GymData.GYM_CHALLENGER);
            player.getPersistentData().remove(GymData.GYM_ID);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();
        AquaGyms.QUEUE.removeFromQueue(player);
        AquaGyms.QUEUE.cancelChallenges(player.getUUID());
    }

    private int championCheck = 0;
    private int reward = 0;

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if(event.phase == TickEvent.Phase.START) {
            Settings config = Config.settings();

            this.championCheck++;
            if (this.championCheck >= config.getChampionValidationInterval()) {
                this.championCheck = 0;
                Gyms.validateChampions();
            }

            long rewardInterval = config.getRewardIntervalHours() * 72000L;

            this.reward++;
            if (this.reward >= rewardInterval) {
                this.reward = 0;
                if(config.giveLeaderRewards) {
                    MessageUtils.sendToAll(Config.neutral("rewardsDistributed"));
                    this.doWinPercentageRewards();
                    this.doBattleCountRewards();
                    this.doTotalWinsRewards();
                }
                if(config.resetStats) {
                    Gyms.resetAllStats();
                }
            }
        }
    }

    private void doWinPercentageRewards() {
        List<RewardCommand> rewards = Config.settings().getHighestWinPercentageRewards();
        if(rewards.isEmpty()) {
            return;
        }

        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            double highestWinPercentage = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for(GymData data : gym.getGymData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    if(player.getWinPercentage() > highestWinPercentage) {
                        highestWinPercentage = player.getWinPercentage();
                        winningPlayer = player;
                    }
                }
            }

            PlayerHelper.giveOutRewards(winningPlayer, rewards);
        }

        for(EliteFour e4 : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            double highestWinPercentage = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for(GymDataE4 data : e4.getEliteFourData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if(player.getWinPercentage() > highestWinPercentage) {
                        highestWinPercentage = player.getWinPercentage();
                        winningPlayer = player;
                    }
                }
            }

            for(GymDataChampion data : e4.getChampionData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if(player.getWinPercentage() > highestWinPercentage) {
                        highestWinPercentage = player.getWinPercentage();
                        winningPlayer = player;
                    }
                }
            }

            PlayerHelper.giveOutRewards(winningPlayer, rewards);
        }
    }

    private void doBattleCountRewards() {
        List<RewardCommand> rewards = Config.settings().getHighestBattleCountRewards();
        if(rewards.isEmpty()) {
            return;
        }

        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            int highestBattleCount = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for(GymData data : gym.getGymData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    if(player.getMatchCount() > highestBattleCount && player.getMatchCount() >= Config.settings().getWinPercentageMatchMinimum()) {
                        highestBattleCount = player.getMatchCount();
                        winningPlayer = player;
                    }
                }
            }

            PlayerHelper.giveOutRewards(winningPlayer, rewards);
        }

        for(EliteFour e4 : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            int highestBattleCount = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for(GymDataE4 data : e4.getEliteFourData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if(player.getMatchCount() > highestBattleCount && player.getMatchCount() >= Config.settings().getWinPercentageMatchMinimum()) {
                        highestBattleCount = player.getMatchCount();
                        winningPlayer = player;
                    }
                }
            }

            for(GymDataChampion data : e4.getChampionData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if(player.getMatchCount() > highestBattleCount && player.getMatchCount() >= Config.settings().getWinPercentageMatchMinimum()) {
                        highestBattleCount = player.getMatchCount();
                        winningPlayer = player;
                    }
                }
            }

            PlayerHelper.giveOutRewards(winningPlayer, rewards);
        }
    }

    private void doTotalWinsRewards() {
        List<RewardCommand> rewards = Config.settings().getWinThresholdRewards();
        if(rewards.isEmpty()) {
            return;
        }

        for(Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            for(GymData data : gym.getGymData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    if(player.getMatchCount() >= data.getDifficulty().getWinsForReward()) {
                        PlayerHelper.giveOutRewards(player, rewards);
                    }
                }
            }
        }

        for(EliteFour e4 : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataE4 data : e4.getEliteFourData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if(player.getMatchCount() >= data.getData().getDifficulty().getWinsForReward()) {
                        PlayerHelper.giveOutRewards(player, rewards);
                    }
                }
            }

            for(GymDataChampion data : e4.getChampionData()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if(player.getMatchCount() >= data.getData().getDifficulty().getWinsForReward()) {
                        PlayerHelper.giveOutRewards(player, rewards);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onRemoveLeader(RemoveLeaderEvent event) {
        ServerPlayer player = event.getPlayer().getPlayerEntity();
        if(player != null) {
            AtlantisUI.currentContainer(player).ifPresent(container -> {
                Page page = container.getInnerContainer().getPage();
                if(page instanceof GymManagerUI || page instanceof TeamManagerUI) {
                    AtlantisUI.close(player);
                }
            });
        }
    }
}
