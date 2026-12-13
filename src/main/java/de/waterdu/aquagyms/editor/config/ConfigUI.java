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
import de.waterdu.aquagyms.helper.Fields;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;

import java.util.function.Consumer;

public final class ConfigUI implements GatedPage {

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
        var fields = Buttons.gated(player, this);

        var config = Config.settings();

        buttons.collect(Buttons.goBack(49).sync().onClick(click -> AtlantisUI.open(player, new StartUI())));

        var i = 0;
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
            buttons.collect(fields.number("Category UI Rows", config.categoryScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Category UI Rows", this,
                            Settings.class, Fields.of(Settings.class, "categoryScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Gym UI Rows", config.gymScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym UI Rows", this,
                            Settings.class, Fields.of(Settings.class, "gymScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Badge UI Rows", config.badgeScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Badge UI Rows", this,
                            Settings.class, Fields.of(Settings.class, "badgeScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Leader UI Rows", config.leadersScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Leader UI Rows", this,
                            Settings.class, Fields.of(Settings.class, "leadersScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.number("Manage Gym UI Rows", config.manageGymsScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Manage Gym UI Rows", this,
                            Settings.class, Fields.of(Settings.class, "manageGymsScreenRows"), 1, 2, 3)))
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
                    .onClick(click -> this.toggle(player, settings -> settings.setForceSameTeam(!settings.isForceSameTeam())))
            );
            buttons.collect(fields.toggle("Team Change on Elite Four Checkpoint", config.isChangeOnCheckpoint(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setChangeOnCheckpoint(!settings.isChangeOnCheckpoint())))
            );
            buttons.collect(fields.toggle("Team Change Before Champion", config.isChangeBeforeChampion(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setChangeBeforeChampion(!settings.isChangeBeforeChampion())))
            );
            buttons.collect(fields.toggle("Champions Must Use Same Team", config.isChampionsMustUseTeamFromE4(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setChampionsMustUseTeamFromE4(!settings.isChampionsMustUseTeamFromE4())))
            );
            buttons.collect(fields.toggle("Announce Gym Open/Close", config.isAnnounceGymOpenClose(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setAnnounceGymOpenClose(!settings.isAnnounceGymOpenClose())))
            );
            buttons.collect(fields.number("Gym Open/Close Spam Until Kick", config.gymOpenCloseSpamKick(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Open/Close Spam Until Kick", this,
                            Settings.class, Fields.of(Settings.class, "gymOpenCloseSpamKick"), 1, 2, 3)))
            );
            buttons.collect(this.itemButton(player, "Previous Page Button", config.leftButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Previous Page Button", this,
                            Settings.class, Fields.of(Settings.class, "leftButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Next Page Button", config.rightButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Next Page Button", this,
                            Settings.class, Fields.of(Settings.class, "rightButtonItem"))))
            );
            buttons.collect(fields.colour("Page Button Colour", config.leftRightButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Page Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "leftRightButtonColour"))))
            );
            buttons.collect(this.itemButton(player, "Category Button", config.categoryButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Category Button", this,
                            Settings.class, Fields.of(Settings.class, "categoryButtonItem"))))
            );
            buttons.collect(fields.colour("Category Button Colour", config.categoryButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Category Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "categoryButtonColour"))))
            );
            buttons.collect(fields.number("Category UI Back Button Index", config.categoryPageGoBackIndex(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Category UI Back Button Index", this,
                            Settings.class, Fields.of(Settings.class, "categoryPageGoBackIndex"))))
            );
            buttons.collect(this.itemButton(player, "Rules Button", config.rulesButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Rules Button", this,
                            Settings.class, Fields.of(Settings.class, "rulesButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Warp Button", config.warpButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Warp Button", this,
                            Settings.class, Fields.of(Settings.class, "warpButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Can't Warp Button", config.cantWarpButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Can't Warp Button", this,
                            Settings.class, Fields.of(Settings.class, "cantWarpButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Join Queue Button", config.joinQueueButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Join Queue Button", this,
                            Settings.class, Fields.of(Settings.class, "joinQueueButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Can't Queue Button", config.noQueueButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Can't Queue Button", this,
                            Settings.class, Fields.of(Settings.class, "noQueueButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Leave Queue Button", config.leaveQueueButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Leave Queue Button", this,
                            Settings.class, Fields.of(Settings.class, "leaveQueueButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Already Defeated Button", config.alreadyDefeatedButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Already Defeated Button", this,
                            Settings.class, Fields.of(Settings.class, "alreadyDefeatedButtonItem"))))
            );
            buttons.collect(this.itemButton(player, "Gyms Button", config.gymsButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Gyms Button", this,
                            Settings.class, Fields.of(Settings.class, "gymsButtonItem"))))
            );
            buttons.collect(fields.colour("Gyms Button Colour", config.gymsButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Gyms Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "gymsButtonColour"))))
            );
            buttons.collect(this.itemButton(player, "Elite Fours Button", config.e4ButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Elite Fours Button", this,
                            Settings.class, Fields.of(Settings.class, "e4ButtonItem"))))
            );
            buttons.collect(fields.colour("Elite Fours Button Colour", config.e4ButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Elite Fours Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "e4ButtonColour"))))
            );
            buttons.collect(this.itemButton(player, "Elite Four Checkpoint Button", config.e4CheckpointButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Elite Four Checkpoint Button", this,
                            Settings.class, Fields.of(Settings.class, "e4CheckpointButtonItem"))))
            );
            buttons.collect(fields.colour("Elite Four Checkpoint Button Colour", config.e4CheckpointButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Elite Four Checkpoint Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "e4CheckpointButtonColour"))))
            );
            buttons.collect(this.itemButton(player, "Open Gyms Button", config.gymsOpenButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Open Gyms Button", this,
                            Settings.class, Fields.of(Settings.class, "gymsOpenButtonItem"))))
            );
            buttons.collect(fields.colour("Open Gyms Button Colour", config.gymsOpenButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Open Gyms Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "gymsOpenButtonColour"))))
            );
            buttons.collect(this.itemButton(player, "Close Gyms Button", config.gymsClosedButtonItem(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Close Gyms Button", this,
                            Settings.class, Fields.of(Settings.class, "gymsClosedButtonItem"))))
            );
            buttons.collect(fields.colour("Close Gyms Button Colour", config.gymsClosedButtonColour(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Close Gyms Button Colour", this,
                            Settings.class, Fields.of(Settings.class, "gymsClosedButtonColour"))))
            );
            buttons.collect(fields.number("Queue Check Interval (ticks)", config.queueCheckInterval(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Queue Check Interval (ticks)", this,
                            Settings.class, Fields.of(Settings.class, "queueCheckInterval"), 20, 40, 60)))
            );
            buttons.collect(fields.number("Queue Teleport Delay (milliseconds)", config.queueTeleportDelay(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Queue Teleport Delay (milliseconds)", this,
                            Settings.class, Fields.of(Settings.class, "queueTeleportDelay"), 500, 1000, 2000)))
            );
            buttons.collect(fields.number("Champion Validation Interval (ticks)", config.championValidationInterval(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Champion Validation Interval (ticks)", this,
                            Settings.class, Fields.of(Settings.class, "championValidationInterval"), 200, 600, 1200)))
            );
            buttons.collect(fields.number("Team Select Time (seconds)", config.teamSelectTime(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Team Select Time (seconds)", this,
                            Settings.class, Fields.of(Settings.class, "teamSelectTime"), 5, 10, 20)))
            );

            buttons.collect(Buttons.editorNextPage(53).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(1))));
        } else if (this.page == 1) {
            buttons.collect(fields.number("Turn Time (seconds)", config.turnTime(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Turn Time (seconds)", this,
                            Settings.class, Fields.of(Settings.class, "turnTime"), 5, 10, 20)))
            );
            buttons.collect(fields.number("Champion Inactivity Demote Time (hours)", config.championNoLoginDemoteHours(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Champion Inactivity Demote Time (hours)", this,
                            Settings.class, Fields.of(Settings.class, "championNoLoginDemoteHours"), 1, 4, 12)))
            );
            buttons.collect(fields.number("Gym Leader Reward Interval (hours)", config.rewardIntervalHours(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Interval (hours)", this,
                            Settings.class, Fields.of(Settings.class, "rewardIntervalHours"), 1, 4, 12)))
            );
            buttons.collect(fields.number("Gym Leader Reward Count", config.weightedRewardsCount(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Count", this,
                            Settings.class, Fields.of(Settings.class, "weightedRewardsCount"), 1, 2, 3)))
            );
            buttons.collect(fields.submenu("Highest Leader Winrate Rewards", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new RewardsUI(this, Config.settings().highestWinPercentageRewards())))
            );
            buttons.collect(fields.number("Gym Leader Reward Win Minimum", config.winPercentageMatchMinimum(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Win Minimum", this,
                            Settings.class, Fields.of(Settings.class, "winPercentageMatchMinimum"), 1, 2, 3)))
            );
            buttons.collect(fields.submenu("Most Gym Battles Rewards", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new RewardsUI(this, Config.settings().highestBattleCountRewards())))
            );
            buttons.collect(fields.submenu("Active Leader Rewards", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new RewardsUI(this, Config.settings().winThresholdRewards())))
            );
            buttons.collect(fields.toggle("Show Supporter Join Messages", config.isShowJoinMessages(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setShowJoinMessages(!settings.isShowJoinMessages())))
            );
            buttons.collect(fields.toggle("Skip to Gym Selection", config.isSkipToGyms(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setSkipToGyms(!settings.isSkipToGyms())))
            );
            buttons.collect(fields.toggle("Skip to Elite Four Selection", config.isSkipToEliteFours(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setSkipToEliteFours(!settings.isSkipToEliteFours())))
            );
            buttons.collect(fields.toggle("Show Leader Win/Loss Stats", config.isShowLeaderStats(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setShowLeaderStats(!settings.isShowLeaderStats())))
            );
            buttons.collect(fields.toggle("Challenger Loses on Endbattle/Disconnect", config.isChallengerLoseOnEndbattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setChallengerLoseOnEndbattle(!settings.isChallengerLoseOnEndbattle())))
            );
            buttons.collect(fields.toggle("Challenger Draws on Endbattle/Disconnect", config.isStalemateOnEndbattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setStalemateOnEndbattle(!settings.isStalemateOnEndbattle())))
            );
            buttons.collect(fields.toggle("Gym Leaders Can Use Remove Cooldown", config.isRemoveCooldownLeaders(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setRemoveCooldownLeaders(!settings.isRemoveCooldownLeaders())))
            );
            buttons.collect(fields.toggle("Gym Leaders Can Use Badges Other", config.isBadgesLeaders(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setBadgesLeaders(!settings.isBadgesLeaders())))
            );
            buttons.collect(fields.text("Command Name", config.command(), i++)
                    .sync()
                    .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, Settings.class, Fields.of(Settings.class, "command"), this))
            );
            buttons.collect(fields.text("Command Aliases (CSV)", config.aliases(), i++)
                    .sync()
                    .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, Settings.class, Fields.of(Settings.class, "aliases"), this))
            );
            buttons.collect(fields.toggle("Reset Leader Stats On Reward", config.isResetStats(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setResetStats(!settings.isResetStats())))
            );
            buttons.collect(fields.toggle("Give Leader Rewards", config.isGiveLeaderRewards(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setGiveLeaderRewards(!settings.isGiveLeaderRewards())))
            );
            buttons.collect(fields.number("Challenge Expiry Time (seconds)", config.challengeExpiryTime(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Challenge Expiry Time (seconds)", this,
                            Settings.class, Fields.of(Settings.class, "challengeExpiryTime"), 1, 5, 10)))
            );
            buttons.collect(fields.toggle("Challengers Skip Team Selection", config.isChallengersSkipTeamSelection(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setChallengersSkipTeamSelection(!settings.isChallengersSkipTeamSelection())))
            );
            buttons.collect(fields.toggle("Allow Illegal Stats", config.isAllowIllegalStats(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setAllowIllegalStats(!settings.isAllowIllegalStats())))
            );
            buttons.collect(this.itemButton(player, "Go Back Button", config.goBackButton(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Go Back Button", this,
                            Settings.class, Fields.of(Settings.class, "goBackButton"))))
            );
            buttons.collect(fields.toggle("Can Leaders Level In Battle", config.isLeadersLevelInBattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setLeadersLevelInBattle(!settings.isLeadersLevelInBattle())))
            );
            buttons.collect(fields.toggle("Can Players Level In Battle", config.isPlayersLevelInBattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setPlayersLevelInBattle(!settings.isPlayersLevelInBattle())))
            );
            buttons.collect(fields.submenu("Gym UI Slots", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotListFieldUI("Gym UI Slots", this,
                            Settings.class, Fields.of(Settings.class, "gymSlots"))))
            );
            buttons.collect(fields.submenu("Elite Four UI Slots", i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotListFieldUI("Elite Four UI Slots", this,
                            Settings.class, Fields.of(Settings.class, "e4Slots"))))
            );
            buttons.collect(fields.number("Prev Page Gyms Index", config.prevPageGymsIndex(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Prev Page Gyms Index", this,
                            Settings.class, Fields.of(Settings.class, "prevPageGymsIndex"))))
            );
            buttons.collect(fields.number("Next Page Gyms Index", config.nextPageGymsIndex(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Next Page Gyms Index", this,
                            Settings.class, Fields.of(Settings.class, "nextPageGymsIndex"))))
            );
            buttons.collect(fields.number("Categories Gyms Index", config.categoriesGymsIndex(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Categories Gyms Index", this,
                            Settings.class, Fields.of(Settings.class, "categoriesGymsIndex"))))
            );
            buttons.collect(fields.number("Prev Page Elite Fours Index", config.prevPageE4Index(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Prev Page Elite Fours Index", this,
                            Settings.class, Fields.of(Settings.class, "prevPageE4Index"))))
            );
            buttons.collect(fields.number("Next Page Elite Fours Index", config.nextPageE4Index(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Next Page Elite Fours Index", this,
                            Settings.class, Fields.of(Settings.class, "nextPageE4Index"))))
            );
            buttons.collect(fields.number("Categories Elite Fours Index", config.categoriesE4Index(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new SlotFieldUI("Categories Elite Fours Index", this,
                            Settings.class, Fields.of(Settings.class, "categoriesE4Index"))))
            );
            buttons.collect(fields.toggle("Leaders Have /ag givegymbadge", config.isLeadersHaveGiveGymBadge(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setLeadersHaveGiveGymBadge(!settings.isLeadersHaveGiveGymBadge())))
            );
            buttons.collect(fields.toggle("Leaders Have /ag takegymbadge", config.isLeadersHaveTakeGymBadge(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setLeadersHaveTakeGymBadge(!settings.isLeadersHaveTakeGymBadge())))
            );
            buttons.collect(fields.toggle("Challenger Loses on Disqualify", config.isChallengerLoseOnDisqualify(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setChallengerLoseOnDisqualify(!settings.isChallengerLoseOnDisqualify())))
            );
            buttons.collect(fields.toggle("Challenger Draws on Disqualify", config.isStalemateOnDisqualify(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setStalemateOnDisqualify(!settings.isStalemateOnDisqualify())))
            );
            buttons.collect(fields.toggle("Allow /endbattle", config.isAllowEndBattle(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setAllowEndBattle(!settings.isAllowEndBattle())))
            );
            buttons.collect(fields.number("E4 UI Rows", config.e4ScreenRows(), i++)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("E4 UI Rows", this,
                            Settings.class, Fields.of(Settings.class, "e4ScreenRows"), 1, 2, 3)))
            );
            buttons.collect(fields.toggle("Allow /endbattle as Challenger", config.isAllowEndBattleChallenger(), i++)
                    .sync()
                    .onClick(click -> this.toggle(player, settings -> settings.setAllowEndBattleChallenger(!settings.isAllowEndBattleChallenger())))
            );

            buttons.collect(Buttons.editorNextPage(53).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(2))));
            buttons.collect(Buttons.editorPreviousPage(45).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(0))));
        } else if (this.page == 2) {

            buttons.collect(Buttons.editorPreviousPage(45).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(1))));
        }
    }

    private Button.Builder itemButton(PlayerReference player, String name, ConfigurableItemStack value, int index) {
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
