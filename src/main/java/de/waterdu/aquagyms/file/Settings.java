package de.waterdu.aquagyms.file;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.auto.LoadOrder;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.file.storage.Flatfile;
import de.waterdu.atlantis.file.storage.Storage;
import de.waterdu.atlantis.util.config.DatabaseSettings;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.PokemonItems;
import de.waterdu.atlantis.util.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@FileBackedObject(mod = AquaGyms.ID, path = "config.json", order = LoadOrder.FIRST)
public final class Settings implements Configuration {

    private boolean useDatabase = false;
    private DatabaseSettings databaseSettings = new DatabaseSettings.Explicit("127.0.0.1", 3306, "root", "admin");

    private boolean shouldPrintSaveMessage = true;

    private List<Difficulty> difficulties = new ArrayList<>();
    private List<Difficulty> e4Difficulties = new ArrayList<>();

    private List<Category> categories = new ArrayList<>();

    private short categoryScreenRows = 4;
    private short gymScreenRows = 3;
    private short e4ScreenRows = 3;
    private short badgeScreenRows = 6;
    private short leadersScreenRows = 3;
    private short manageGymsScreenRows = 3;

    private List<Integer> gymSlots = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14, 15, 16));
    private List<Integer> e4Slots = new ArrayList<>(List.of(2,4,6,12,14));

    private int prevPageGymsIndex = 18;
    private int nextPageGymsIndex = 26;
    private int categoriesGymsIndex = 22;
    private int prevPageE4Index = 18;
    private int nextPageE4Index = 26;
    private int categoriesE4Index = 22;

    private boolean takeE4BadgesOnLose = true;
    private boolean takeE4BadgesOnLoseToChampionOverride = true;
    private boolean forceSameTeam = true;
    private boolean changeOnCheckpoint = false;
    private boolean changeBeforeChampion = false;
    private boolean championsMustUseTeamFromE4 = true;

    private boolean announceGymOpenClose = true;
    private int gymOpenCloseSpamKick = 4;

    private ConfigurableItemStack leftButtonItem = PokemonItems.pick("pixelmon:trade_holder_left", null, "minecraft:spectral_arrow");
    private ConfigurableItemStack rightButtonItem = PokemonItems.pick("pixelmon:trade_holder_right", null, "minecraft:spectral_arrow");
    private String leftRightButtonColour = "<light_purple>";

    private ConfigurableItemStack categoryButtonItem = PokemonItems.pick("pixelmon:lustrous_orb", null, "minecraft:compass");
    private String categoryButtonColour = "<yellow>";
    private int categoryPageGoBackIndex = -1;

    private ConfigurableItemStack rulesButtonItem = ConfigurableItemStack.of("minecraft:book");

    private ConfigurableItemStack warpButtonItem = ConfigurableItemStack.of("minecraft:ender_eye");
    private ConfigurableItemStack cantWarpButtonItem = ConfigurableItemStack.of("minecraft:ender_pearl");

    private ConfigurableItemStack joinQueueButtonItem = PokemonItems.shared("metronome", "minecraft:lime_dye");
    private ConfigurableItemStack noQueueButtonItem = PokemonItems.shared("hard_stone", "minecraft:gray_dye");
    private ConfigurableItemStack leaveQueueButtonItem = PokemonItems.shared("eject_button", "minecraft:red_dye");
    private ConfigurableItemStack alreadyDefeatedButtonItem = PokemonItems.pick("pixelmon:nugget", null, "minecraft:gold_nugget");

    private ConfigurableItemStack gymsButtonItem = PokemonItems.shared("revive", "minecraft:totem_of_undying");
    private String gymsButtonColour = "<yellow>";

    private ConfigurableItemStack e4ButtonItem = PokemonItems.shared("max_revive", "minecraft:nether_star");
    private String e4ButtonColour = "<gold>";

    private ConfigurableItemStack e4CheckpointButtonItem = PokemonItems.shared("sticky_barb", "minecraft:lodestone");
    private String e4CheckpointButtonColour = "<dark_aqua>";

    private ConfigurableItemStack gymsOpenButtonItem = PokemonItems.pick("pixelmon:soul_dew", "cobblemon:rare_candy", "minecraft:lime_concrete");
    private String gymsOpenButtonColour = "<gold>";
    private ConfigurableItemStack gymsClosedButtonItem = PokemonItems.shared("iron_ball", "minecraft:red_concrete");
    private String gymsClosedButtonColour = "<red>";

    private int queueCheckInterval = 120;
    private int queueTeleportDelay = 2000;
    private int championValidationInterval = 6000;

    private int challengeExpiryTime = 60;
    private int teamSelectTime = 60;
    private int turnTime = 60;

    private int championNoLoginDemoteHours = 72;

    private int rewardIntervalHours = 168;
    private int weightedRewardsCount = 3;
    private List<RewardCommand> highestWinPercentageRewards = new ArrayList<>();
    private int winPercentageMatchMinimum = 5;
    private List<RewardCommand> highestBattleCountRewards = new ArrayList<>();
    private List<RewardCommand> winThresholdRewards = new ArrayList<>();

    private boolean showJoinMessages = true;

    private boolean skipToGyms = false;
    private boolean skipToEliteFours = false;

    private boolean showLeaderStats = true;

    private boolean challengerLoseOnEndbattle = false;
    private boolean stalemateOnEndbattle = true;
    private boolean challengerLoseOnDisqualify = true;
    private boolean stalemateOnDisqualify = false;

    private boolean removeCooldownLeaders = false;
    private boolean badgesLeaders = false;

    private String command = "aquagyms";
    private String aliases = "ag,gyms,gym";

    private boolean resetStats = true;
    private boolean giveLeaderRewards = true;

    private boolean challengersSkipTeamSelection = false;

    private boolean allowIllegalStats = false;

    private ConfigurableItemStack goBackButton = PokemonItems.shared("eject_button", "minecraft:red_dye");

    private boolean leadersLevelInBattle = false;
    private boolean playersLevelInBattle = true;

    private boolean leadersHaveGiveGymBadge = true;
    private boolean leadersHaveTakeGymBadge = true;

    private boolean allowEndBattle = true;
    private boolean allowEndBattleChallenger = true;

    private Map<String, String> formRemappings = new HashMap<>();

    public Settings() {
        this.difficulties.add(new Difficulty("Standard", "<green>"));
        this.difficulties.add(new Difficulty("Advanced", "<yellow>"));
        this.difficulties.add(new Difficulty("Expert", "<red>"));

        this.categories.add(new Category("Kanto", "<blue>", 11));
        this.categories.add(new Category("Johto", "<blue>", 12));
        this.categories.add(new Category("Hoenn", "<blue>", 13));
        this.categories.add(new Category("Sinnoh", "<blue>", 14));
        this.categories.add(new Category("Unova", "<blue>", 15));
        this.categories.add(new Category("Kalos", "<blue>", 21));
        this.categories.add(new Category("Alola", "<blue>", 22));
        this.categories.add(new Category("Galar", "<blue>", 23));

        this.e4Difficulties.add(new Difficulty("Standard", "<red>"));
        this.e4Difficulties.add(new Difficulty("Rematch", "<dark_red>"));

        this.highestWinPercentageRewards.add(new RewardCommand("give @p " + PokemonItems.namespace() + ":rare_candy 32",
                Text.of("You have earned 32 Rare Candy!"), Text.of("32x Rare Candy"), 5, false));
        this.highestBattleCountRewards.add(new RewardCommand("give @p " + PokemonItems.namespace() + ":rare_candy 32",
                Text.of("You have earned 32 Rare Candy!"), Text.of("32x Rare Candy"), 5, false));
        this.winThresholdRewards.add(new RewardCommand("give @p " + PokemonItems.namespace() + ":rare_candy 32",
                Text.of("You have earned 32 Rare Candy!"), Text.of("32x Rare Candy"), 5, false));

        this.formRemappings.put("alola", "Alolan");
        this.formRemappings.put("galar", "Galarian");
        this.formRemappings.put("hisui", "Hisuian");
        this.formRemappings.put("paldea", "Paldean");
    }

    public int queueTeleportDelay() {
        return Math.abs(this.queueTeleportDelay);
    }

    public Category category(String name) {
        name = name.replace("_", " ");
        for (var category : this.categories) {
            if (category.nameNoFormatting().equalsIgnoreCase(name)) {
                return category;
            }
        }
        return null;
    }

    public Category firstCategory() {
        return this.categories.get(0);
    }

    public Category category(UUID id) {
        for (var category : this.categories) {
            if (category.uuid().equals(id)) {
                return category;
            }
        }
        return null;
    }

    public Category onlyCategory(boolean e4) {
        Category c = null;
        var count = 0;
        for (var category : this.categories) {
            if ((category.isGym() && !e4) || (category.isE4() && e4)) {
                count++;
                c = category;
            }
        }
        return count == 1 ? c : null;
    }

    public Difficulty gymDifficulty(String name) {
        name = name.replace("_", " ");
        for (var difficulty : this.difficulties) {
            if (difficulty.name().equalsIgnoreCase(name)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty e4Difficulty(String name) {
        name = name.replace("_", " ");
        for (var difficulty : this.e4Difficulties) {
            if (difficulty.name().equalsIgnoreCase(name)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty gymDifficulty(UUID uuid) {
        for (var difficulty : this.difficulties) {
            if (difficulty.uuid().equals(uuid)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty e4Difficulty(UUID uuid) {
        for (var difficulty : this.e4Difficulties) {
            if (difficulty.uuid().equals(uuid)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty nextGymDifficulty(Difficulty difficulty) {
        var index = this.difficulties.indexOf(difficulty);
        index++;
        if (index == this.difficulties.size()) {
            index = 0;
        }
        return this.difficulties.get(index);
    }

    public Difficulty nextE4Difficulty(Difficulty difficulty) {
        var index = this.e4Difficulties.indexOf(difficulty);
        index++;
        if (index == this.e4Difficulties.size()) {
            index = 0;
        }
        return this.e4Difficulties.get(index);
    }

    public List<Text> listOfCategoryNames() {
        List<Text> names = new ArrayList<>();
        this.categories.forEach(cat -> names.add(cat.nameNoFormatting()));
        return names;
    }

    public List<Text> listOfDifficultyNames() {
        List<Text> names = new ArrayList<>();
        this.difficulties.forEach(dif -> names.add(dif.name()));
        return names;
    }

    public List<Text> listOfE4DifficultyNames() {
        List<Text> names = new ArrayList<>();
        this.e4Difficulties.forEach(dif -> names.add(dif.name()));
        return names;
    }

    public String remapFormName(String form) {
        return this.formRemappings.getOrDefault(form.toLowerCase(Locale.ROOT), form);
    }

    public Storage playerStorage(String modid) {
        return this.useDatabase ? this.databaseSettings.storage(modid) : new Flatfile();
    }

    public boolean isShouldPrintSaveMessage() {
        return this.shouldPrintSaveMessage;
    }

    public void setShouldPrintSaveMessage(boolean shouldPrintSaveMessage) {
        this.shouldPrintSaveMessage = shouldPrintSaveMessage;
    }

    public List<Difficulty> difficulties() {
        return this.difficulties;
    }

    public List<Difficulty> e4Difficulties() {
        return this.e4Difficulties;
    }

    public List<Category> categories() {
        return this.categories;
    }

    public short categoryScreenRows() {
        return this.categoryScreenRows;
    }

    public short gymScreenRows() {
        return this.gymScreenRows;
    }

    public short e4ScreenRows() {
        return this.e4ScreenRows;
    }

    public short badgeScreenRows() {
        return this.badgeScreenRows;
    }

    public short leadersScreenRows() {
        return this.leadersScreenRows;
    }

    public short manageGymsScreenRows() {
        return this.manageGymsScreenRows;
    }

    public boolean isTakeE4BadgesOnLose() {
        return this.takeE4BadgesOnLose;
    }

    public void setTakeE4BadgesOnLose(boolean takeE4BadgesOnLose) {
        this.takeE4BadgesOnLose = takeE4BadgesOnLose;
    }

    public boolean isTakeE4BadgesOnLoseToChampionOverride() {
        return this.takeE4BadgesOnLoseToChampionOverride;
    }

    public void setTakeE4BadgesOnLoseToChampionOverride(boolean takeE4BadgesOnLoseToChampionOverride) {
        this.takeE4BadgesOnLoseToChampionOverride = takeE4BadgesOnLoseToChampionOverride;
    }

    public boolean isForceSameTeam() {
        return this.forceSameTeam;
    }

    public boolean isChangeOnCheckpoint() {
        return this.changeOnCheckpoint;
    }

    public boolean isChangeBeforeChampion() {
        return this.changeBeforeChampion;
    }

    public boolean isChampionsMustUseTeamFromE4() {
        return this.championsMustUseTeamFromE4;
    }

    public boolean isAnnounceGymOpenClose() {
        return this.announceGymOpenClose;
    }

    public int gymOpenCloseSpamKick() {
        return this.gymOpenCloseSpamKick;
    }

    public ConfigurableItemStack leftButtonItem() {
        return this.leftButtonItem;
    }

    public ConfigurableItemStack rightButtonItem() {
        return this.rightButtonItem;
    }

    public String leftRightButtonColour() {
        return this.leftRightButtonColour;
    }

    public ConfigurableItemStack categoryButtonItem() {
        return this.categoryButtonItem;
    }

    public String categoryButtonColour() {
        return this.categoryButtonColour;
    }

    public int categoryPageGoBackIndex() {
        return this.categoryPageGoBackIndex;
    }

    public ConfigurableItemStack rulesButtonItem() {
        return this.rulesButtonItem;
    }

    public ConfigurableItemStack warpButtonItem() {
        return this.warpButtonItem;
    }

    public ConfigurableItemStack cantWarpButtonItem() {
        return this.cantWarpButtonItem;
    }

    public ConfigurableItemStack joinQueueButtonItem() {
        return this.joinQueueButtonItem;
    }

    public ConfigurableItemStack noQueueButtonItem() {
        return this.noQueueButtonItem;
    }

    public ConfigurableItemStack leaveQueueButtonItem() {
        return this.leaveQueueButtonItem;
    }

    public ConfigurableItemStack alreadyDefeatedButtonItem() {
        return this.alreadyDefeatedButtonItem;
    }

    public ConfigurableItemStack gymsButtonItem() {
        return this.gymsButtonItem;
    }

    public String gymsButtonColour() {
        return this.gymsButtonColour;
    }

    public ConfigurableItemStack e4ButtonItem() {
        return this.e4ButtonItem;
    }

    public String e4ButtonColour() {
        return this.e4ButtonColour;
    }

    public ConfigurableItemStack e4CheckpointButtonItem() {
        return this.e4CheckpointButtonItem;
    }

    public String e4CheckpointButtonColour() {
        return this.e4CheckpointButtonColour;
    }

    public ConfigurableItemStack gymsOpenButtonItem() {
        return this.gymsOpenButtonItem;
    }

    public String gymsOpenButtonColour() {
        return this.gymsOpenButtonColour;
    }

    public ConfigurableItemStack gymsClosedButtonItem() {
        return this.gymsClosedButtonItem;
    }

    public String gymsClosedButtonColour() {
        return this.gymsClosedButtonColour;
    }

    public int queueCheckInterval() {
        return this.queueCheckInterval;
    }

    public int championValidationInterval() {
        return this.championValidationInterval;
    }

    public int challengeExpiryTime() {
        return this.challengeExpiryTime;
    }

    public int teamSelectTime() {
        return this.teamSelectTime;
    }

    public int turnTime() {
        return this.turnTime;
    }

    public int championNoLoginDemoteHours() {
        return this.championNoLoginDemoteHours;
    }

    public int rewardIntervalHours() {
        return this.rewardIntervalHours;
    }

    public int weightedRewardsCount() {
        return this.weightedRewardsCount;
    }

    public List<RewardCommand> highestWinPercentageRewards() {
        return this.highestWinPercentageRewards;
    }

    public int winPercentageMatchMinimum() {
        return this.winPercentageMatchMinimum;
    }

    public List<RewardCommand> highestBattleCountRewards() {
        return this.highestBattleCountRewards;
    }

    public List<RewardCommand> winThresholdRewards() {
        return this.winThresholdRewards;
    }

    public boolean isShowJoinMessages() {
        return this.showJoinMessages;
    }

    public boolean isSkipToGyms() {
        return this.skipToGyms;
    }

    public boolean isSkipToEliteFours() {
        return this.skipToEliteFours;
    }

    public boolean isShowLeaderStats() {
        return this.showLeaderStats;
    }

    public boolean isChallengerLoseOnEndbattle() {
        return this.challengerLoseOnEndbattle;
    }

    public boolean isStalemateOnEndbattle() {
        return this.stalemateOnEndbattle;
    }

    public boolean isChallengerLoseOnDisqualify() {
        return this.challengerLoseOnDisqualify;
    }

    public boolean isStalemateOnDisqualify() {
        return this.stalemateOnDisqualify;
    }

    public boolean isRemoveCooldownLeaders() {
        return this.removeCooldownLeaders;
    }

    public boolean isBadgesLeaders() {
        return this.badgesLeaders;
    }

    public ConfigurableItemStack goBackButton() {
        return this.goBackButton;
    }

    public Map<String, String> formRemappings() {
        return this.formRemappings;
    }

    public String aliases() {
        return this.aliases;
    }

    public boolean isAllowEndBattle() {
        return this.allowEndBattle;
    }

    public void setAllowEndBattle(boolean allowEndBattle) {
        this.allowEndBattle = allowEndBattle;
    }

    public boolean isAllowEndBattleChallenger() {
        return this.allowEndBattleChallenger;
    }

    public void setAllowEndBattleChallenger(boolean allowEndBattleChallenger) {
        this.allowEndBattleChallenger = allowEndBattleChallenger;
    }

    public boolean isAllowIllegalStats() {
        return this.allowIllegalStats;
    }

    public void setAllowIllegalStats(boolean allowIllegalStats) {
        this.allowIllegalStats = allowIllegalStats;
    }

    public void setAnnounceGymOpenClose(boolean announceGymOpenClose) {
        this.announceGymOpenClose = announceGymOpenClose;
    }

    public void setBadgesLeaders(boolean badgesLeaders) {
        this.badgesLeaders = badgesLeaders;
    }

    public int categoriesE4Index() {
        return this.categoriesE4Index;
    }

    public int categoriesGymsIndex() {
        return this.categoriesGymsIndex;
    }

    public void setChallengerLoseOnDisqualify(boolean challengerLoseOnDisqualify) {
        this.challengerLoseOnDisqualify = challengerLoseOnDisqualify;
    }

    public void setChallengerLoseOnEndbattle(boolean challengerLoseOnEndbattle) {
        this.challengerLoseOnEndbattle = challengerLoseOnEndbattle;
    }

    public boolean isChallengersSkipTeamSelection() {
        return this.challengersSkipTeamSelection;
    }

    public void setChallengersSkipTeamSelection(boolean challengersSkipTeamSelection) {
        this.challengersSkipTeamSelection = challengersSkipTeamSelection;
    }

    public void setChampionsMustUseTeamFromE4(boolean championsMustUseTeamFromE4) {
        this.championsMustUseTeamFromE4 = championsMustUseTeamFromE4;
    }

    public void setChangeBeforeChampion(boolean changeBeforeChampion) {
        this.changeBeforeChampion = changeBeforeChampion;
    }

    public void setChangeOnCheckpoint(boolean changeOnCheckpoint) {
        this.changeOnCheckpoint = changeOnCheckpoint;
    }

    public String command() {
        return this.command;
    }

    public List<Integer> e4Slots() {
        return this.e4Slots;
    }

    public void setForceSameTeam(boolean forceSameTeam) {
        this.forceSameTeam = forceSameTeam;
    }

    public boolean isGiveLeaderRewards() {
        return this.giveLeaderRewards;
    }

    public void setGiveLeaderRewards(boolean giveLeaderRewards) {
        this.giveLeaderRewards = giveLeaderRewards;
    }

    public List<Integer> gymSlots() {
        return this.gymSlots;
    }

    public boolean isLeadersHaveGiveGymBadge() {
        return this.leadersHaveGiveGymBadge;
    }

    public void setLeadersHaveGiveGymBadge(boolean leadersHaveGiveGymBadge) {
        this.leadersHaveGiveGymBadge = leadersHaveGiveGymBadge;
    }

    public boolean isLeadersHaveTakeGymBadge() {
        return this.leadersHaveTakeGymBadge;
    }

    public void setLeadersHaveTakeGymBadge(boolean leadersHaveTakeGymBadge) {
        this.leadersHaveTakeGymBadge = leadersHaveTakeGymBadge;
    }

    public boolean isLeadersLevelInBattle() {
        return this.leadersLevelInBattle;
    }

    public void setLeadersLevelInBattle(boolean leadersLevelInBattle) {
        this.leadersLevelInBattle = leadersLevelInBattle;
    }

    public int nextPageE4Index() {
        return this.nextPageE4Index;
    }

    public int nextPageGymsIndex() {
        return this.nextPageGymsIndex;
    }

    public boolean isPlayersLevelInBattle() {
        return this.playersLevelInBattle;
    }

    public void setPlayersLevelInBattle(boolean playersLevelInBattle) {
        this.playersLevelInBattle = playersLevelInBattle;
    }

    public int prevPageE4Index() {
        return this.prevPageE4Index;
    }

    public int prevPageGymsIndex() {
        return this.prevPageGymsIndex;
    }

    public void setRemoveCooldownLeaders(boolean removeCooldownLeaders) {
        this.removeCooldownLeaders = removeCooldownLeaders;
    }

    public boolean isResetStats() {
        return this.resetStats;
    }

    public void setResetStats(boolean resetStats) {
        this.resetStats = resetStats;
    }

    public void setShowJoinMessages(boolean showJoinMessages) {
        this.showJoinMessages = showJoinMessages;
    }

    public void setShowLeaderStats(boolean showLeaderStats) {
        this.showLeaderStats = showLeaderStats;
    }

    public void setSkipToEliteFours(boolean skipToEliteFours) {
        this.skipToEliteFours = skipToEliteFours;
    }

    public void setSkipToGyms(boolean skipToGyms) {
        this.skipToGyms = skipToGyms;
    }

    public void setStalemateOnDisqualify(boolean stalemateOnDisqualify) {
        this.stalemateOnDisqualify = stalemateOnDisqualify;
    }

    public void setStalemateOnEndbattle(boolean stalemateOnEndbattle) {
        this.stalemateOnEndbattle = stalemateOnEndbattle;
    }
}
