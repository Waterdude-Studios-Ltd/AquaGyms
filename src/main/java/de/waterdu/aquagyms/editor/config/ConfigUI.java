package de.waterdu.aquagyms.editor.config;

import de.waterdu.aquagyms.AquaGyms;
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
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class ConfigUI implements Page {

    private final int page;

    public ConfigUI() {
        this(0);
    }

    public ConfigUI(int page) {
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(6).title("Config Editor").inventoryHidden(true).build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        
        Settings config = Config.settings();

        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(49)
                .build()
        );

        int i = 0;
        if (this.page == 0) {
            buttons.collect(this.getSpecialButton(player, "---", i++));
            buttons.collect(this.getBooleanButton(player, "Log File Saves to Console", config.isShouldPrintSaveMessage(), i++));
            buttons.collect(this.getSpecialButton(player, "Gym Difficulties", i++));
            buttons.collect(this.getSpecialButton(player, "Elite Four Difficulties", i++));
            buttons.collect(this.getSpecialButton(player, "Categories", i++));
            buttons.collect(this.getNumberButton(player, "Category UI Rows", config.getCategoryScreenRows(), i++));
            buttons.collect(this.getNumberButton(player, "Gym UI Rows", config.getGymScreenRows(), i++));
            buttons.collect(this.getNumberButton(player, "Badge UI Rows", config.getBadgeScreenRows(), i++));
            buttons.collect(this.getNumberButton(player, "Leader UI Rows", config.getLeadersScreenRows(), i++));
            buttons.collect(this.getNumberButton(player, "Manage Gym UI Rows", config.getManageGymsScreenRows(), i++));
            buttons.collect(this.getBooleanButton(player, "Take Elite Four Badges on Lose", config.isTakeE4BadgesOnLose(), i++));
            buttons.collect(this.getBooleanButton(player, "Take Elite Four Badges on Lose (Champion)", config.isTakeE4BadgesOnLoseToChampionOverride(), i++));
            buttons.collect(this.getBooleanButton(player, "Force Same Elite Four Team", config.isForceSameTeam(), i++));
            buttons.collect(this.getBooleanButton(player, "Team Change on Elite Four Checkpoint", config.isChangeOnCheckpoint(), i++));
            buttons.collect(this.getBooleanButton(player, "Team Change Before Champion", config.isChangeBeforeChampion(), i++));
            buttons.collect(this.getBooleanButton(player, "Champions Must Use Same Team", config.isChampionsMustUseTeamFromE4(), i++));
            buttons.collect(this.getBooleanButton(player, "Announce Gym Open/Close", config.isAnnounceGymOpenClose(), i++));
            buttons.collect(this.getNumberButton(player, "Gym Open/Close Spam Until Kick", config.getGymOpenCloseSpamKick(), i++));
            buttons.collect(this.getItemButton(player, "Previous Page Button", config.getLeftButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Next Page Button", config.getRightButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Page Button Colour", config.getLeftRightButtonColour(), i++));
            buttons.collect(this.getItemButton(player, "Category Button", config.getCategoryButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Category Button Colour", config.getCategoryButtonColour(), i++));
            buttons.collect(this.getNumberButton(player, "Category UI Back Button Index", config.getCategoryPageGoBackIndex(), i++));
            buttons.collect(this.getItemButton(player, "Rules Button", config.getRulesButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Warp Button", config.getWarpButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Can't Warp Button", config.getCantWarpButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Join Queue Button", config.getJoinQueueButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Can't Queue Button", config.getNoQueueButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Leave Queue Button", config.getLeaveQueueButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Already Defeated Button", config.getAlreadyDefeatedButtonItem(), i++));
            buttons.collect(this.getItemButton(player, "Gyms Button", config.getGymsButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Gyms Button Colour", config.getGymsButtonColour(), i++));
            buttons.collect(this.getItemButton(player, "Elite Fours Button", config.getE4ButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Elite Fours Button Colour", config.getE4ButtonColour(), i++));
            buttons.collect(this.getItemButton(player, "Elite Four Checkpoint Button", config.getE4CheckpointButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Elite Four Checkpoint Button Colour", config.getE4CheckpointButtonColour(), i++));
            buttons.collect(this.getItemButton(player, "Open Gyms Button", config.getGymsOpenButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Open Gyms Button Colour", config.getGymsOpenButtonColour(), i++));
            buttons.collect(this.getItemButton(player, "Close Gyms Button", config.getGymsClosedButtonItem(), i++));
            buttons.collect(this.getColourButton(player, "Close Gyms Button Colour", config.getGymsClosedButtonColour(), i++));
            buttons.collect(this.getNumberButton(player, "Queue Check Interval (ticks)", config.getQueueCheckInterval(), i++));
            buttons.collect(this.getNumberButton(player, "Queue Teleport Delay (milliseconds)", config.getQueueTeleportDelay(), i++));
            buttons.collect(this.getNumberButton(player, "Champion Validation Interval (ticks)", config.getChampionValidationInterval(), i++));
            buttons.collect(this.getNumberButton(player, "Team Select Time (seconds)", config.getTeamSelectTime(), i++));
            
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Next Page")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(53)
                    .build()
            );
        } else if (this.page == 1) {
            buttons.collect(this.getNumberButton(player, "Turn Time (seconds)", config.getTurnTime(), i++));
            buttons.collect(this.getNumberButton(player, "Champion Inactivity Demote Time (hours)", config.getChampionNoLoginDemoteHours(), i++));
            buttons.collect(this.getNumberButton(player, "Gym Leader Reward Interval (hours)", config.getRewardIntervalHours(), i++));
            buttons.collect(this.getNumberButton(player, "Gym Leader Reward Count", config.getWeightedRewardsCount(), i++));
            buttons.collect(this.getSpecialButton(player, "Highest Leader Winrate Rewards", i++));
            buttons.collect(this.getNumberButton(player, "Gym Leader Reward Win Minimum", config.getWinPercentageMatchMinimum(), i++));
            buttons.collect(this.getSpecialButton(player, "Most Gym Battles Rewards", i++));
            buttons.collect(this.getSpecialButton(player, "Active Leader Rewards", i++));
            buttons.collect(this.getBooleanButton(player, "Show Supporter Join Messages", config.isShowJoinMessages(), i++));
            buttons.collect(this.getBooleanButton(player, "Skip to Gym Selection", config.isSkipToGyms(), i++));
            buttons.collect(this.getBooleanButton(player, "Skip to Elite Four Selection", config.isSkipToEliteFours(), i++));
            buttons.collect(this.getBooleanButton(player, "Show Leader Win/Loss Stats", config.isShowLeaderStats(), i++));
            buttons.collect(this.getBooleanButton(player, "Challenger Loses on Endbattle/Disconnect", config.isChallengerLoseOnEndbattle(), i++));
            buttons.collect(this.getBooleanButton(player, "Challenger Draws on Endbattle/Disconnect", config.isStalemateOnEndbattle(), i++));
            buttons.collect(this.getBooleanButton(player, "Gym Leaders Can Use Remove Cooldown", config.isRemoveCooldownLeaders(), i++));
            buttons.collect(this.getBooleanButton(player, "Gym Leaders Can Use Badges Other", config.isBadgesLeaders(), i++));
            buttons.collect(this.getStringButton(player, "Command Name", config.command, i++));
            buttons.collect(this.getStringButton(player, "Command Aliases (CSV)", config.aliases, i++));
            buttons.collect(this.getBooleanButton(player, "Reset Leader Stats On Reward", config.resetStats, i++));
            buttons.collect(this.getBooleanButton(player, "Give Leader Rewards", config.giveLeaderRewards, i++));
            buttons.collect(this.getNumberButton(player, "Challenge Expiry Time (seconds)", config.getChallengeExpiryTime(), i++));
            buttons.collect(this.getBooleanButton(player, "Challengers Skip Team Selection", config.challengersSkipTeamSelection, i++));
            buttons.collect(this.getBooleanButton(player, "Allow Illegal Stats", config.allowIllegalStats, i++));
            buttons.collect(this.getItemButton(player, "Go Back Button", config.getGoBackButton(), i++));
            buttons.collect(this.getBooleanButton(player, "Can Leaders Level In Battle", config.leadersLevelInBattle, i++));
            buttons.collect(this.getBooleanButton(player, "Can Players Level In Battle", config.playersLevelInBattle, i++));
            buttons.collect(this.getSpecialButton(player, "Gym UI Slots", i++));
            buttons.collect(this.getSpecialButton(player, "Elite Four UI Slots", i++));
            buttons.collect(this.getNumberButton(player, "Prev Page Gyms Index", config.prevPageGymsIndex, i++));
            buttons.collect(this.getNumberButton(player, "Next Page Gyms Index", config.nextPageGymsIndex, i++));
            buttons.collect(this.getNumberButton(player, "Categories Gyms Index", config.categoriesGymsIndex, i++));
            buttons.collect(this.getNumberButton(player, "Prev Page Elite Fours Index", config.prevPageE4Index, i++));
            buttons.collect(this.getNumberButton(player, "Next Page Elite Fours Index", config.nextPageE4Index, i++));
            buttons.collect(this.getNumberButton(player, "Categories Elite Fours Index", config.categoriesE4Index, i++));
            buttons.collect(this.getBooleanButton(player, "Leaders Have /ag givegymbadge", config.leadersHaveGiveGymBadge, i++));
            buttons.collect(this.getBooleanButton(player, "Leaders Have /ag takegymbadge", config.leadersHaveTakeGymBadge, i++));
            buttons.collect(this.getBooleanButton(player, "Challenger Loses on Disqualify", config.isChallengerLoseOnDisqualify(), i++));
            buttons.collect(this.getBooleanButton(player, "Challenger Draws on Disqualify", config.isStalemateOnDisqualify(), i++));
            buttons.collect(this.getBooleanButton(player, "Allow /endbattle", config.allowEndBattle, i++));
            buttons.collect(this.getNumberButton(player, "E4 UI Rows", config.getE4ScreenRows(), i++));
            buttons.collect(this.getBooleanButton(player, "Allow /endbattle as Challenger", config.allowEndBattleChallenger, i++));

            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Next Page")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(53)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Prev Page")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(45)
                    .build()
            );
        } else if (this.page == 2) {

            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Prev Page")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(45)
                    .build()
            );
        }
    }
    
    private Button getNumberButton(PlayerReference player, String name, int value, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.YELLOW + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getBooleanButton(PlayerReference player, String name, boolean value, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"))
                .item(new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getSpecialButton(PlayerReference player, String name, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getItemButton(PlayerReference player, String name, ConfigurableItemStack value, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString())
                .item(value)
                .index(index)
                .build();
    }

    private Button getStringButton(PlayerReference player, String name, Object value, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.DARK_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getColourButton(PlayerReference player, String name, ChatFormatting color, int index) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(color + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + color.getFriendlyName())
                .item(new ItemStack(GuiHelper.getWoolForMetadata(color.getMetadata())))
                .index(index)
                .build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (!PermGates.hasPermission(player, this, this.page, index)) {
            return;
        }
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 49) {
            AtlantisUI.open(player, new StartUI());
        } else {
            Settings config = Config.settings();
            if (this.page == 0) {
                switch (index) {
                    case 1:
                        config.setShouldPrintSaveMessage(!config.isShouldPrintSaveMessage());
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 2:
                        AtlantisUI.open(player, new DifficultyUI(this.page, false, null));
                        break;
                    case 3:
                        AtlantisUI.open(player, new DifficultyUI(this.page, true, null));
                        break;
                    case 4:
                        AtlantisUI.open(player, new CategoryUI(this.page, null));
                        break;
                    case 5:
                        AtlantisUI.open(player, new NumericalFieldUI("Category UI Rows", this,
                                Settings.class, Settings.class.getDeclaredField("categoryScreenRows"), 1, 2, 3));
                        break;
                    case 6:
                        AtlantisUI.open(player, new NumericalFieldUI("Gym UI Rows", this,
                                Settings.class, Settings.class.getDeclaredField("gymScreenRows"), 1, 2, 3));
                        break;
                    case 7:
                        AtlantisUI.open(player, new NumericalFieldUI("Badge UI Rows", this,
                                Settings.class, Settings.class.getDeclaredField("badgeScreenRows"), 1, 2, 3));
                        break;
                    case 8:
                        AtlantisUI.open(player, new NumericalFieldUI("Leader UI Rows", this,
                                Settings.class, Settings.class.getDeclaredField("leadersScreenRows"), 1, 2, 3));
                        break;
                    case 9:
                        AtlantisUI.open(player, new NumericalFieldUI("Manage Gym UI Rows", this,
                                Settings.class, Settings.class.getDeclaredField("manageGymsScreenRows"), 1, 2, 3));
                        break;
                    case 10:
                        config.setTakeE4BadgesOnLose(!config.isTakeE4BadgesOnLose());
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 11:
                        config.setTakeE4BadgesOnLoseToChampionOverride(!config.isTakeE4BadgesOnLoseToChampionOverride());
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 12:
                        config.forceSameTeam = !config.forceSameTeam;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 13:
                        config.changeOnCheckpoint = !config.changeOnCheckpoint;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 14:
                        config.changeBeforeChampion = !config.changeBeforeChampion;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 15:
                        config.championsMustUseTeamFromE4 = !config.championsMustUseTeamFromE4;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 16:
                        config.announceGymOpenClose = !config.announceGymOpenClose;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 17:
                        AtlantisUI.open(player, new NumericalFieldUI("Gym Open/Close Spam Until Kick", this,
                                Settings.class, Settings.class.getDeclaredField("gymOpenCloseSpamKick"), 1, 2, 3));
                        break;
                    case 18:
                        AtlantisUI.open(player, new ItemFieldUI("Previous Page Button", this,
                                Settings.class, Settings.class.getDeclaredField("leftButtonItem")));
                        break;
                    case 19:
                        AtlantisUI.open(player, new ItemFieldUI("Next Page Button", this,
                                Settings.class, Settings.class.getDeclaredField("rightButtonItem")));
                        break;
                    case 20:
                        AtlantisUI.open(player, new ColorFieldUI("Page Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("leftRightButtonColour")));
                        break;
                    case 21:
                        AtlantisUI.open(player, new ItemFieldUI("Category Button", this,
                                Settings.class, Settings.class.getDeclaredField("categoryButtonItem")));
                        break;
                    case 22:
                        AtlantisUI.open(player, new ColorFieldUI("Category Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("categoryButtonColour")));
                        break;
                    case 23:
                        AtlantisUI.open(player, new SlotFieldUI("Category UI Back Button Index", this,
                                Settings.class, Settings.class.getDeclaredField("categoryPageGoBackIndex")));
                        break;
                    case 24:
                        AtlantisUI.open(player, new ItemFieldUI("Rules Button", this,
                                Settings.class, Settings.class.getDeclaredField("rulesButtonItem")));
                        break;
                    case 25:
                        AtlantisUI.open(player, new ItemFieldUI("Warp Button", this,
                                Settings.class, Settings.class.getDeclaredField("warpButtonItem")));
                        break;
                    case 26:
                        AtlantisUI.open(player, new ItemFieldUI("Can't Warp Button", this,
                                Settings.class, Settings.class.getDeclaredField("cantWarpButtonItem")));
                        break;
                    case 27:
                        AtlantisUI.open(player, new ItemFieldUI("Join Queue Button", this,
                                Settings.class, Settings.class.getDeclaredField("joinQueueButtonItem")));
                        break;
                    case 28:
                        AtlantisUI.open(player, new ItemFieldUI("Can't Queue Button", this,
                                Settings.class, Settings.class.getDeclaredField("noQueueButtonItem")));
                        break;
                    case 29:
                        AtlantisUI.open(player, new ItemFieldUI("Leave Queue Button", this,
                                Settings.class, Settings.class.getDeclaredField("leaveQueueButtonItem")));
                        break;
                    case 30:
                        AtlantisUI.open(player, new ItemFieldUI("Already Defeated Button", this,
                                Settings.class, Settings.class.getDeclaredField("alreadyDefeatedButtonItem")));
                        break;
                    case 31:
                        AtlantisUI.open(player, new ItemFieldUI("Gyms Button", this,
                                Settings.class, Settings.class.getDeclaredField("gymsButtonItem")));
                        break;
                    case 32:
                        AtlantisUI.open(player, new ColorFieldUI("Gyms Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("gymsButtonColour")));
                        break;
                    case 33:
                        AtlantisUI.open(player, new ItemFieldUI("Elite Fours Button", this,
                                Settings.class, Settings.class.getDeclaredField("e4ButtonItem")));
                        break;
                    case 34:
                        AtlantisUI.open(player, new ColorFieldUI("Elite Fours Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("e4ButtonColour")));
                        break;
                    case 35:
                        AtlantisUI.open(player, new ItemFieldUI("Elite Four Checkpoint Button", this,
                                Settings.class, Settings.class.getDeclaredField("e4CheckpointButtonItem")));
                        break;
                    case 36:
                        AtlantisUI.open(player, new ColorFieldUI("Elite Four Checkpoint Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("e4CheckpointButtonColour")));
                        break;
                    case 37:
                        AtlantisUI.open(player, new ItemFieldUI("Open Gyms Button", this,
                                Settings.class, Settings.class.getDeclaredField("gymsOpenButtonItem")));
                        break;
                    case 38:
                        AtlantisUI.open(player, new ColorFieldUI("Open Gyms Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("gymsOpenButtonColour")));
                        break;
                    case 39:
                        AtlantisUI.open(player, new ItemFieldUI("Close Gyms Button", this,
                                Settings.class, Settings.class.getDeclaredField("gymsClosedButtonItem")));
                        break;
                    case 40:
                        AtlantisUI.open(player, new ColorFieldUI("Close Gyms Button Colour", this,
                                Settings.class, Settings.class.getDeclaredField("gymsClosedButtonColour")));
                        break;
                    case 41:
                        AtlantisUI.open(player, new NumericalFieldUI("Queue Check Interval (ticks)", this,
                                Settings.class, Settings.class.getDeclaredField("queueCheckInterval"), 20, 40, 60));
                        break;
                    case 42:
                        AtlantisUI.open(player, new NumericalFieldUI("Queue Teleport Delay (milliseconds)", this,
                                Settings.class, Settings.class.getDeclaredField("queueTeleportDelay"), 500, 1000, 2000));
                        break;
                    case 43:
                        AtlantisUI.open(player, new NumericalFieldUI("Champion Validation Interval (ticks)", this,
                                Settings.class, Settings.class.getDeclaredField("championValidationInterval"), 200, 600, 1200));
                        break;
                    case 44:
                        AtlantisUI.open(player, new NumericalFieldUI("Team Select Time (seconds)", this,
                                Settings.class, Settings.class.getDeclaredField("teamSelectTime"), 5, 10, 20));
                        break;
                    case 53:
                        AtlantisUI.open(player, new ConfigUI(1));
                        break;
                }
            } else if (this.page == 1) {
                switch (index) {
                    case 0:
                        AtlantisUI.open(player, new NumericalFieldUI("Turn Time (seconds)", this,
                                Settings.class, Settings.class.getDeclaredField("turnTime"), 5, 10, 20));
                        break;
                    case 1:
                        AtlantisUI.open(player, new NumericalFieldUI("Champion Inactivity Demote Time (hours)", this,
                                Settings.class, Settings.class.getDeclaredField("championNoLoginDemoteHours"), 1, 4, 12));
                        break;
                    case 2:
                        AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Interval (hours)", this,
                                Settings.class, Settings.class.getDeclaredField("rewardIntervalHours"), 1, 4, 12));
                        break;
                    case 3:
                        AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Count", this,
                                Settings.class, Settings.class.getDeclaredField("weightedRewardsCount"), 1, 2, 3));
                        break;
                    case 4:
                        AtlantisUI.open(player, new RewardsUI(this, config.highestWinPercentageRewards));
                        break;
                    case 5:
                        AtlantisUI.open(player, new NumericalFieldUI("Gym Leader Reward Win Minimum", this,
                                Settings.class, Settings.class.getDeclaredField("winPercentageMatchMinimum"), 1, 2, 3));
                        break;
                    case 6:
                        AtlantisUI.open(player, new RewardsUI(this, config.highestBattleCountRewards));
                        break;
                    case 7:
                        AtlantisUI.open(player, new RewardsUI(this, config.winThresholdRewards));
                        break;
                    case 8:
                        config.showJoinMessages = !config.showJoinMessages;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 9:
                        config.skipToGyms = !config.skipToGyms;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 10:
                        config.skipToEliteFours = !config.skipToEliteFours;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 11:
                        config.showLeaderStats = !config.showLeaderStats;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 12:
                        config.challengerLoseOnEndbattle = !config.challengerLoseOnEndbattle;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 13:
                        config.stalemateOnEndbattle = !config.stalemateOnEndbattle;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 14:
                        config.removeCooldownLeaders = !config.removeCooldownLeaders;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 15:
                        config.badgesLeaders = !config.badgesLeaders;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 16:
                        AquaGyms.TEXT_LISTENER.put(player, Settings.class, Settings.class.getDeclaredField("command"), this);
                        break;
                    case 17:
                        AquaGyms.TEXT_LISTENER.put(player, Settings.class, Settings.class.getDeclaredField("aliases"), this);
                        break;
                    case 18:
                        config.resetStats = !config.resetStats;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 19:
                        config.giveLeaderRewards = !config.giveLeaderRewards;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 20:
                        AtlantisUI.open(player, new NumericalFieldUI("Challenge Expiry Time (seconds)", this,
                                Settings.class, Settings.class.getDeclaredField("challengeExpiryTime"), 1, 5, 10));
                        break;
                    case 21:
                        config.challengersSkipTeamSelection = !config.challengersSkipTeamSelection;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 22:
                        config.allowIllegalStats = !config.allowIllegalStats;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 23:
                        AtlantisUI.open(player, new ItemFieldUI("Go Back Button", this,
                                Settings.class, Settings.class.getDeclaredField("goBackButton")));
                        break;
                    case 24:
                        config.leadersLevelInBattle = !config.leadersLevelInBattle;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 25:
                        config.playersLevelInBattle = !config.playersLevelInBattle;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 26:
                        AtlantisUI.open(player, new SlotListFieldUI("Gym UI Slots", this,
                                Settings.class, Settings.class.getDeclaredField("gymSlots")));
                        break;
                    case 27:
                        AtlantisUI.open(player, new SlotListFieldUI("Elite Four UI Slots", this,
                                Settings.class, Settings.class.getDeclaredField("e4Slots")));
                        break;
                    case 28:
                        AtlantisUI.open(player, new SlotFieldUI("Prev Page Gyms Index", this,
                                Settings.class, Settings.class.getDeclaredField("prevPageGymsIndex")));
                        break;
                    case 29:
                        AtlantisUI.open(player, new SlotFieldUI("Next Page Gyms Index", this,
                                Settings.class, Settings.class.getDeclaredField("nextPageGymsIndex")));
                        break;
                    case 30:
                        AtlantisUI.open(player, new SlotFieldUI("Categories Gyms Index", this,
                                Settings.class, Settings.class.getDeclaredField("categoriesGymsIndex")));
                        break;
                    case 31:
                        AtlantisUI.open(player, new SlotFieldUI("Prev Page Elite Fours Index", this,
                                Settings.class, Settings.class.getDeclaredField("prevPageE4Index")));
                        break;
                    case 32:
                        AtlantisUI.open(player, new SlotFieldUI("Next Page Elite Fours Index", this,
                                Settings.class, Settings.class.getDeclaredField("nextPageE4Index")));
                        break;
                    case 33:
                        AtlantisUI.open(player, new SlotFieldUI("Categories Elite Fours Index", this,
                                Settings.class, Settings.class.getDeclaredField("categoriesE4Index")));
                        break;
                    case 34:
                        config.leadersHaveGiveGymBadge = !config.leadersHaveGiveGymBadge;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 35:
                        config.leadersHaveTakeGymBadge = !config.leadersHaveTakeGymBadge;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 36:
                        config.challengerLoseOnDisqualify = !config.challengerLoseOnDisqualify;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 37:
                        config.stalemateOnDisqualify = !config.stalemateOnDisqualify;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 38:
                        config.allowEndBattle = !config.allowEndBattle;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 39:
                        AtlantisUI.open(player, new NumericalFieldUI("E4 UI Rows", this,
                                Settings.class, Settings.class.getDeclaredField("e4ScreenRows"), 1, 2, 3));
                        break;
                    case 40:
                        config.allowEndBattleChallenger = !config.allowEndBattleChallenger;
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new ConfigUI(this.page));
                        break;
                    case 45:
                        AtlantisUI.open(player, new ConfigUI(0));
                        break;
                    case 53:
                        AtlantisUI.open(player, new ConfigUI(2));
                        break;
                }
            } else if (this.page == 2) {
                switch (index) {
                    case 45:
                        AtlantisUI.open(player, new ConfigUI(1));
                        break;
                }
            }
        }
    }
}
