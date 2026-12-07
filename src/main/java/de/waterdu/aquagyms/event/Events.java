package de.waterdu.aquagyms.event;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.api.AquaGymsEvents;
import de.waterdu.aquagyms.api.RemoveLeaderEvent;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.GymBattles;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.ui.leaders.GymManagerUI;
import de.waterdu.aquagyms.ui.leaders.TeamManagerUI;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.impl.common.event.entity.EntityJoinLevelEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.entity.PlayerEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.meta.PageEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.player.CommandEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.server.ServerLifecycleEventPayload;
import de.waterdu.atlantis.mod.impl.common.event.server.ServerTickEventPayload;
import de.waterdu.atlantis.mod.wrapper.modloader.event.UEvent;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.internal.AtlantisContainerMenuInternal;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

import java.util.List;
import java.util.Locale;
import java.util.Set;

public class Events {

    private static final Set<String> END_BATTLE_COMMANDS = Set.of("endbattle", "stopbattle");

    public Events() {
        var loader = Mods.modLoader();
        loader.event(UEvent.COMMAND).listen(this::onRunCommand);
        loader.event(UEvent.ENTITY_JOIN_LEVEL).listen(this::onJoinWorld);
        loader.event(UEvent.LOG_OUT).listen(this::onLogout);
        loader.event(UEvent.SERVER_TICK_PRE).listen(this::onTick);
        loader.event(UEvent.SERVER_STOPPING).listen(this::onServerStopping);
        loader.event(AquaGymsEvents.REMOVE_LEADER).listen(this::onRemoveLeader);
        loader.event(UEvent.PRESS_PAGE).listen(this::onPressPage);
    }

    /**
     * Turns the Pokémon mod's end battle command into a forfeit during gym battles, or blocks it.
     */
    private InteractionResult onRunCommand(CommandEventPayload payload) {
        if (Config.settings().allowEndBattle || !(payload.source().getEntity() instanceof ServerPlayer player)) {
            return InteractionResult.PASS;
        }
        var root = payload.rootLiteral();
        if (root == null || !END_BATTLE_COMMANDS.contains(root.toLowerCase(Locale.ROOT).replaceFirst("^[a-z]+:", ""))) {
            return InteractionResult.PASS;
        }
        var context = GymBattles.of(player.getUUID());
        var battle = Mods.pokemon().battle(player);
        if (context.isEmpty() || battle == null) {
            return InteractionResult.PASS;
        }
        var participant = battle.participant(player);
        var challenger = context.get().challenger().equals(player.getUUID());
        if (participant != null && (!challenger || Config.settings().allowEndBattleChallenger)) {
            battle.forfeit(participant);
        } else {
            MessageUtils.send(Config.negative("endBattleFailure1"), player);
            var leader = context.get().leaderEntity();
            if (leader instanceof ServerPlayer leaderPlayer) {
                MessageUtils.send(Config.neutral("endBattleFailure2"), leaderPlayer);
            }
        }
        return InteractionResult.FAIL;
    }

    /**
     * Keeps out gym NPCs left behind by a crash or by a gym that no longer exists.
     */
    private InteractionResult onJoinWorld(EntityJoinLevelEventPayload payload) {
        if (!payload.loadedFromDisk()) {
            return InteractionResult.PASS;
        }
        var data = EntityUtils.persistentData(payload.entity());
        if (data.contains(GymData.IS_GYM_NPC) && data.contains(GymData.GYM_ID)) {
            GymData gymData = Gyms.getData(data.getString(GymData.GYM_ID));
            if (gymData == null || gymData.getNpc() == null || !gymData.getNpc().equals(payload.entity().getUUID())) {
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.PASS;
    }

    private InteractionResult onLogout(PlayerEventPayload.LogOut payload) {
        if (payload.player() instanceof ServerPlayer player) {
            AquaGyms.QUEUE.removeFromQueue(player);
            AquaGyms.QUEUE.cancelChallenges(player.getUUID());
            GymBattles.forget(player.getUUID());
        }
        return InteractionResult.PASS;
    }

    /**
     * Removes the NPCs of gyms without permanent NPCs, which are only spawned for a battle.
     */
    private InteractionResult onServerStopping(ServerLifecycleEventPayload.Stopping payload) {
        for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
            if (!gym.hasPermanentNPCs()) {
                gym.getGymData().forEach(GymData::killNPC);
            }
        }
        for (EliteFour e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            if (!e4.hasPermanentNPCs()) {
                e4.getEliteFourData().forEach(data -> data.getData().killNPC());
                e4.getChampionData().forEach(data -> data.getData().killNPC());
            }
        }
        return InteractionResult.PASS;
    }

    private int championCheck = 0;
    private int reward = 0;

    private InteractionResult onTick(ServerTickEventPayload.Pre payload) {
        {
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
                if (config.giveLeaderRewards) {
                    MessageUtils.sendToAll(Config.neutral("rewardsDistributed"));
                    this.doWinPercentageRewards();
                    this.doBattleCountRewards();
                    this.doTotalWinsRewards();
                }
                if (config.resetStats) {
                    Gyms.resetAllStats();
                }
            }
        }
        return InteractionResult.PASS;
    }

    private void doWinPercentageRewards() {
        List<RewardCommand> rewards = Config.settings().getHighestWinPercentageRewards();
        if (rewards.isEmpty()) {
            return;
        }

        for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
            double highestWinPercentage = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for (GymData data : gym.getGymData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    if (player.getWinPercentage() > highestWinPercentage) {
                        highestWinPercentage = player.getWinPercentage();
                        winningPlayer = player;
                    }
                }
            }

            PlayerHelper.giveOutRewards(winningPlayer, rewards);
        }

        for (EliteFour e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            double highestWinPercentage = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for (GymDataE4 data : e4.getEliteFourData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if (player.getWinPercentage() > highestWinPercentage) {
                        highestWinPercentage = player.getWinPercentage();
                        winningPlayer = player;
                    }
                }
            }

            for (GymDataChampion data : e4.getChampionData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if (player.getWinPercentage() > highestWinPercentage) {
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
        if (rewards.isEmpty()) {
            return;
        }

        for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
            int highestBattleCount = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for (GymData data : gym.getGymData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    if (player.getMatchCount() > highestBattleCount && player.getMatchCount() >= Config.settings().getWinPercentageMatchMinimum()) {
                        highestBattleCount = player.getMatchCount();
                        winningPlayer = player;
                    }
                }
            }

            PlayerHelper.giveOutRewards(winningPlayer, rewards);
        }

        for (EliteFour e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            int highestBattleCount = 0;
            de.waterdu.aquagyms.gym.structures.data.Player winningPlayer = null;

            for (GymDataE4 data : e4.getEliteFourData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if (player.getMatchCount() > highestBattleCount && player.getMatchCount() >= Config.settings().getWinPercentageMatchMinimum()) {
                        highestBattleCount = player.getMatchCount();
                        winningPlayer = player;
                    }
                }
            }

            for (GymDataChampion data : e4.getChampionData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if (player.getMatchCount() > highestBattleCount && player.getMatchCount() >= Config.settings().getWinPercentageMatchMinimum()) {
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
        if (rewards.isEmpty()) {
            return;
        }

        for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (GymData data : gym.getGymData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getLeaders()) {
                    if (player.getMatchCount() >= data.getDifficulty().getWinsForReward()) {
                        PlayerHelper.giveOutRewards(player, rewards);
                    }
                }
            }
        }

        for (EliteFour e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (GymDataE4 data : e4.getEliteFourData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if (player.getMatchCount() >= data.getData().getDifficulty().getWinsForReward()) {
                        PlayerHelper.giveOutRewards(player, rewards);
                    }
                }
            }

            for (GymDataChampion data : e4.getChampionData()) {
                for (de.waterdu.aquagyms.gym.structures.data.Player player : data.getData().getLeaders()) {
                    if (player.getMatchCount() >= data.getData().getDifficulty().getWinsForReward()) {
                        PlayerHelper.giveOutRewards(player, rewards);
                    }
                }
            }
        }
    }

    private InteractionResult onRemoveLeader(RemoveLeaderEvent event) {
        ServerPlayer player = event.getPlayer().getPlayerEntity();
        if (player == null) {
            return InteractionResult.PASS;
        }

        AtlantisContainerMenuInternal container = AtlantisUI.currentContainer(player);
        if (container != null) {
            Page page = container.atlantisInventory().page();
            if (page instanceof GymManagerUI || page instanceof TeamManagerUI) {
                AtlantisUI.close(player);
            }
        }

        return InteractionResult.PASS;
    }

    /**
     * Stops a click on a slot of a {@link GatedPage} that {@link PermGates} locks for the player.
     */
    private InteractionResult onPressPage(PageEventPayload.Press payload) {
        if (payload.page() instanceof GatedPage page && !PermGates.hasPermission(payload.player(), page, page.gatePage(), payload.click().index())) {
            return InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }
}
