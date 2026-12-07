package de.waterdu.aquagyms.editor.config;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.ColorFieldUI;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.generic.SlotFieldUI;
import de.waterdu.aquagyms.editor.generic.SlotListFieldUI;
import de.waterdu.aquagyms.editor.gym.RewardsUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;

import de.waterdu.atlantis.util.java.ReflectionUtils;
import java.util.function.Consumer;

public class ConfigUI implements GatedPage {

    private final int page;

    public ConfigUI() {
        this(0);
    }

    public ConfigUI(int page) {
        this.page = page;
    }

    @Override
    public int gatePage() {
        return this.page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Config Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Buttons.Gated fields = Buttons.gated(player, this);
        
        Settings config = Config.settings();

        buttons.collect(Buttons.goBack(49).sync().onClick(click -> AtlantisUI.open(player, new StartUI())));

        int i = 0;
        if (this.page == 0) {
            buttons.collect(fields.submenu("---", i++));
            buttons.collect(fields.toggle("Log File Saves to Console", config.isShouldPrintSaveMessage(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setShouldPrintSaveMessage(!settings.isShouldPrintSaveMessage())))
            );
            buttons.collect(fields.submenu("Gym Difficulties", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new DifficultyUI(this.page, false, null)))
            );
            buttons.collect(fields.submenu("Elite Four Difficulties", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new DifficultyUI(this.page, true, null)))
            );
            buttons.collect(fields.submenu("Categories", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new CategoryUI(this.page, null)))
            );
            buttons.collect(fields.number("Category UI Rows", config.getCategoryScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Category UI Rows", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "categoryScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Gym UI Rows", config.getGymScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym UI Rows", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Badge UI Rows", config.getBadgeScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Badge UI Rows", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "badgeScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Leader UI Rows", config.getLeadersScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Leader UI Rows", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "leadersScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Manage Gym UI Rows", config.getManageGymsScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Manage Gym UI Rows", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "manageGymsScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.toggle("Take Elite Four Badges on Lose", config.isTakeE4BadgesOnLose(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setTakeE4BadgesOnLose(!settings.isTakeE4BadgesOnLose())))
            );
            buttons.collect(fields.toggle("Take Elite Four Badges on Lose (Champion)", config.isTakeE4BadgesOnLoseToChampionOverride(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setTakeE4BadgesOnLoseToChampionOverride(!settings.isTakeE4BadgesOnLoseToChampionOverride())))
            );
            buttons.collect(fields.toggle("Force Same Elite Four Team", config.isForceSameTeam(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.forceSameTeam = !settings.forceSameTeam))
            );
            buttons.collect(fields.toggle("Team Change on Elite Four Checkpoint", config.isChangeOnCheckpoint(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.changeOnCheckpoint = !settings.changeOnCheckpoint))
            );
            buttons.collect(fields.toggle("Team Change Before Champion", config.isChangeBeforeChampion(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.changeBeforeChampion = !settings.changeBeforeChampion))
            );
            buttons.collect(fields.toggle("Champions Must Use Same Team", config.isChampionsMustUseTeamFromE4(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.championsMustUseTeamFromE4 = !settings.championsMustUseTeamFromE4))
            );
            buttons.collect(fields.toggle("Announce Gym Open/Close", config.isAnnounceGymOpenClose(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.announceGymOpenClose = !settings.announceGymOpenClose))
            );
            buttons.collect(fields.number("Gym Open/Close Spam Until Kick", config.getGymOpenCloseSpamKick(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Open/Close Spam Until Kick", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymOpenCloseSpamKick"), 1, 2, 3)))
            );
            buttons.collect(this.getItemButton(player, "Previous Page Button", config.getLeftButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Previous Page Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "leftButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Next Page Button", config.getRightButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Next Page Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "rightButtonItem"))))
            );
            buttons.collect(fields.colour("Page Button Colour", config.getLeftRightButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Page Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "leftRightButtonColour"))))
            );
            buttons.collect(this.getItemButton(player, "Category Button", config.getCategoryButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Category Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "categoryButtonItem"))))
            );
            buttons.collect(fields.colour("Category Button Colour", config.getCategoryButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Category Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "categoryButtonColour"))))
            );
            buttons.collect(fields.number("Category UI Back Button Index", config.getCategoryPageGoBackIndex(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Category UI Back Button Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "categoryPageGoBackIndex"))))
            );
            buttons.collect(this.getItemButton(player, "Rules Button", config.getRulesButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Rules Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "rulesButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Warp Button", config.getWarpButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Warp Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "warpButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Can't Warp Button", config.getCantWarpButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Can't Warp Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "cantWarpButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Join Queue Button", config.getJoinQueueButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Join Queue Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "joinQueueButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Can't Queue Button", config.getNoQueueButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Can't Queue Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "noQueueButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Leave Queue Button", config.getLeaveQueueButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Leave Queue Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "leaveQueueButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Already Defeated Button", config.getAlreadyDefeatedButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Already Defeated Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "alreadyDefeatedButtonItem"))))
            );
            buttons.collect(this.getItemButton(player, "Gyms Button", config.getGymsButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Gyms Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymsButtonItem"))))
            );
            buttons.collect(fields.colour("Gyms Button Colour", config.getGymsButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Gyms Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymsButtonColour"))))
            );
            buttons.collect(this.getItemButton(player, "Elite Fours Button", config.getE4ButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Elite Fours Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "e4ButtonItem"))))
            );
            buttons.collect(fields.colour("Elite Fours Button Colour", config.getE4ButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Elite Fours Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "e4ButtonColour"))))
            );
            buttons.collect(this.getItemButton(player, "Elite Four Checkpoint Button", config.getE4CheckpointButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Elite Four Checkpoint Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "e4CheckpointButtonItem"))))
            );
            buttons.collect(fields.colour("Elite Four Checkpoint Button Colour", config.getE4CheckpointButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Elite Four Checkpoint Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "e4CheckpointButtonColour"))))
            );
            buttons.collect(this.getItemButton(player, "Open Gyms Button", config.getGymsOpenButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Open Gyms Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymsOpenButtonItem"))))
            );
            buttons.collect(fields.colour("Open Gyms Button Colour", config.getGymsOpenButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Open Gyms Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymsOpenButtonColour"))))
            );
            buttons.collect(this.getItemButton(player, "Close Gyms Button", config.getGymsClosedButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Close Gyms Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymsClosedButtonItem"))))
            );
            buttons.collect(fields.colour("Close Gyms Button Colour", config.getGymsClosedButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Close Gyms Button Colour", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymsClosedButtonColour"))))
            );
            buttons.collect(fields.number("Queue Check Interval (ticks)", config.getQueueCheckInterval(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Queue Check Interval (ticks)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "queueCheckInterval"), 20, 40, 60)))
            );
            buttons.collect(fields.number("Queue Teleport Delay (milliseconds)", config.getQueueTeleportDelay(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Queue Teleport Delay (milliseconds)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "queueTeleportDelay"), 500, 1000, 2000)))
            );
            buttons.collect(fields.number("Champion Validation Interval (ticks)", config.getChampionValidationInterval(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Champion Validation Interval (ticks)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "championValidationInterval"), 200, 600, 1200)))
            );
            buttons.collect(fields.number("Team Select Time (seconds)", config.getTeamSelectTime(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Team Select Time (seconds)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "teamSelectTime"), 5, 10, 20)))
            );
            
            buttons.collect(Buttons.editorNextPage(53).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(1))));
        } else if (this.page == 1) {
            buttons.collect(fields.number("Turn Time (seconds)", config.getTurnTime(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Turn Time (seconds)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "turnTime"), 5, 10, 20)))
            );
            buttons.collect(fields.number("Champion Inactivity Demote Time (hours)", config.getChampionNoLoginDemoteHours(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Champion Inactivity Demote Time (hours)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "championNoLoginDemoteHours"), 1, 4, 12)))
            );
            buttons.collect(fields.number("Gym Leader Reward Interval (hours)", config.getRewardIntervalHours(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Interval (hours)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "rewardIntervalHours"), 1, 4, 12)))
            );
            buttons.collect(fields.number("Gym Leader Reward Count", config.getWeightedRewardsCount(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Count", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "weightedRewardsCount"), 1, 2, 3)))
            );
            buttons.collect(fields.submenu("Highest Leader Winrate Rewards", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new RewardsUI(this, Config.settings().highestWinPercentageRewards)))
            );
            buttons.collect(fields.number("Gym Leader Reward Win Minimum", config.getWinPercentageMatchMinimum(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Win Minimum", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "winPercentageMatchMinimum"), 1, 2, 3)))
            );
            buttons.collect(fields.submenu("Most Gym Battles Rewards", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new RewardsUI(this, Config.settings().highestBattleCountRewards)))
            );
            buttons.collect(fields.submenu("Active Leader Rewards", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new RewardsUI(this, Config.settings().winThresholdRewards)))
            );
            buttons.collect(fields.toggle("Show Supporter Join Messages", config.isShowJoinMessages(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.showJoinMessages = !settings.showJoinMessages))
            );
            buttons.collect(fields.toggle("Skip to Gym Selection", config.isSkipToGyms(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.skipToGyms = !settings.skipToGyms))
            );
            buttons.collect(fields.toggle("Skip to Elite Four Selection", config.isSkipToEliteFours(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.skipToEliteFours = !settings.skipToEliteFours))
            );
            buttons.collect(fields.toggle("Show Leader Win/Loss Stats", config.isShowLeaderStats(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.showLeaderStats = !settings.showLeaderStats))
            );
            buttons.collect(fields.toggle("Challenger Loses on Endbattle/Disconnect", config.isChallengerLoseOnEndbattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.challengerLoseOnEndbattle = !settings.challengerLoseOnEndbattle))
            );
            buttons.collect(fields.toggle("Challenger Draws on Endbattle/Disconnect", config.isStalemateOnEndbattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.stalemateOnEndbattle = !settings.stalemateOnEndbattle))
            );
            buttons.collect(fields.toggle("Gym Leaders Can Use Remove Cooldown", config.isRemoveCooldownLeaders(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.removeCooldownLeaders = !settings.removeCooldownLeaders))
            );
            buttons.collect(fields.toggle("Gym Leaders Can Use Badges Other", config.isBadgesLeaders(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.badgesLeaders = !settings.badgesLeaders))
            );
            buttons.collect(fields.text("Command Name", config.command, i++)
                    .sync()
                    .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, Settings.class, ReflectionUtils.declaredField(Settings.class, "command"), this))
            );
            buttons.collect(fields.text("Command Aliases (CSV)", config.aliases, i++)
                    .sync()
                    .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, Settings.class, ReflectionUtils.declaredField(Settings.class, "aliases"), this))
            );
            buttons.collect(fields.toggle("Reset Leader Stats On Reward", config.resetStats, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.resetStats = !settings.resetStats))
            );
            buttons.collect(fields.toggle("Give Leader Rewards", config.giveLeaderRewards, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.giveLeaderRewards = !settings.giveLeaderRewards))
            );
            buttons.collect(fields.number("Challenge Expiry Time (seconds)", config.getChallengeExpiryTime(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Challenge Expiry Time (seconds)", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "challengeExpiryTime"), 1, 5, 10)))
            );
            buttons.collect(fields.toggle("Challengers Skip Team Selection", config.challengersSkipTeamSelection, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.challengersSkipTeamSelection = !settings.challengersSkipTeamSelection))
            );
            buttons.collect(fields.toggle("Allow Illegal Stats", config.allowIllegalStats, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.allowIllegalStats = !settings.allowIllegalStats))
            );
            buttons.collect(this.getItemButton(player, "Go Back Button", config.getGoBackButton(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Go Back Button", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "goBackButton"))))
            );
            buttons.collect(fields.toggle("Can Leaders Level In Battle", config.leadersLevelInBattle, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.leadersLevelInBattle = !settings.leadersLevelInBattle))
            );
            buttons.collect(fields.toggle("Can Players Level In Battle", config.playersLevelInBattle, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.playersLevelInBattle = !settings.playersLevelInBattle))
            );
            buttons.collect(fields.submenu("Gym UI Slots", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotListFieldUI("Gym UI Slots", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "gymSlots"))))
            );
            buttons.collect(fields.submenu("Elite Four UI Slots", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotListFieldUI("Elite Four UI Slots", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "e4Slots"))))
            );
            buttons.collect(fields.number("Prev Page Gyms Index", config.prevPageGymsIndex, i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Prev Page Gyms Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "prevPageGymsIndex"))))
            );
            buttons.collect(fields.number("Next Page Gyms Index", config.nextPageGymsIndex, i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Next Page Gyms Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "nextPageGymsIndex"))))
            );
            buttons.collect(fields.number("Categories Gyms Index", config.categoriesGymsIndex, i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Categories Gyms Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "categoriesGymsIndex"))))
            );
            buttons.collect(fields.number("Prev Page Elite Fours Index", config.prevPageE4Index, i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Prev Page Elite Fours Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "prevPageE4Index"))))
            );
            buttons.collect(fields.number("Next Page Elite Fours Index", config.nextPageE4Index, i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Next Page Elite Fours Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "nextPageE4Index"))))
            );
            buttons.collect(fields.number("Categories Elite Fours Index", config.categoriesE4Index, i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Categories Elite Fours Index", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "categoriesE4Index"))))
            );
            buttons.collect(fields.toggle("Leaders Have /ag givegymbadge", config.leadersHaveGiveGymBadge, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.leadersHaveGiveGymBadge = !settings.leadersHaveGiveGymBadge))
            );
            buttons.collect(fields.toggle("Leaders Have /ag takegymbadge", config.leadersHaveTakeGymBadge, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.leadersHaveTakeGymBadge = !settings.leadersHaveTakeGymBadge))
            );
            buttons.collect(fields.toggle("Challenger Loses on Disqualify", config.isChallengerLoseOnDisqualify(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.challengerLoseOnDisqualify = !settings.challengerLoseOnDisqualify))
            );
            buttons.collect(fields.toggle("Challenger Draws on Disqualify", config.isStalemateOnDisqualify(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.stalemateOnDisqualify = !settings.stalemateOnDisqualify))
            );
            buttons.collect(fields.toggle("Allow /endbattle", config.allowEndBattle, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.allowEndBattle = !settings.allowEndBattle))
            );
            buttons.collect(fields.number("E4 UI Rows", config.getE4ScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("E4 UI Rows", this,
                            Settings.class, ReflectionUtils.declaredField(Settings.class, "e4ScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.toggle("Allow /endbattle as Challenger", config.allowEndBattleChallenger, i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.allowEndBattleChallenger = !settings.allowEndBattleChallenger))
            );

            buttons.collect(Buttons.editorNextPage(53).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(2))));
            buttons.collect(Buttons.editorPreviousPage(45).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(0))));
        } else if (this.page == 2) {

            buttons.collect(Buttons.editorPreviousPage(45).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(1))));
        }
    }

    private Button.Builder getItemButton(PlayerReference player, String name, ConfigurableItemStack value, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Buttons.noPermission(index);
        }
        return Button.builder()
                .name("<aqua>" + name)
                .loreLines("<gray>" + value.originalString())
                .item(value)
                .index(index);
    }

    private void toggle(PlayerReference player, Consumer<Settings> change) {
        change.accept(Config.settings());
        AquaGyms.CONFIG.save(Settings.class);
        AtlantisUI.open(player, new ConfigUI(this.page));
    }
}
