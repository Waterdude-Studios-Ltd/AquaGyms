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
public class Settings implements Configuration {

    private boolean useDatabase = false;
    private DatabaseSettings databaseSettings = new DatabaseSettings.Explicit("127.0.0.1", 3306, "root", "admin");

    public boolean shouldPrintSaveMessage = true;

    public List<Difficulty> difficulties = new ArrayList<>();
    public List<Difficulty> e4Difficulties = new ArrayList<>();

    public List<Category> categories = new ArrayList<>();

    public short categoryScreenRows = 4;
    public short gymScreenRows = 3;
    public short e4ScreenRows = 3;
    public short badgeScreenRows = 6;
    public short leadersScreenRows = 3;
    public short manageGymsScreenRows = 3;

    public List<Integer> gymSlots = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14, 15, 16));
    public List<Integer> e4Slots = new ArrayList<>(List.of(2,4,6,12,14));

    public int prevPageGymsIndex = 18;
    public int nextPageGymsIndex = 26;
    public int categoriesGymsIndex = 22;
    public int prevPageE4Index = 18;
    public int nextPageE4Index = 26;
    public int categoriesE4Index = 22;

    public boolean takeE4BadgesOnLose = true;
    public boolean takeE4BadgesOnLoseToChampionOverride = true;
    public boolean forceSameTeam = true;
    public boolean changeOnCheckpoint = false;
    public boolean changeBeforeChampion = false;
    public boolean championsMustUseTeamFromE4 = true;

    public boolean announceGymOpenClose = true;
    public int gymOpenCloseSpamKick = 4;

    public ConfigurableItemStack leftButtonItem = PokemonItems.pick("pixelmon:trade_holder_left", null, "minecraft:spectral_arrow");
    public ConfigurableItemStack rightButtonItem = PokemonItems.pick("pixelmon:trade_holder_right", null, "minecraft:spectral_arrow");
    public String leftRightButtonColour = "<light_purple>";

    public ConfigurableItemStack categoryButtonItem = PokemonItems.pick("pixelmon:lustrous_orb", null, "minecraft:compass");
    public String categoryButtonColour = "<yellow>";
    public int categoryPageGoBackIndex = -1;

    public ConfigurableItemStack rulesButtonItem = ConfigurableItemStack.of("minecraft:book");

    public ConfigurableItemStack warpButtonItem = ConfigurableItemStack.of("minecraft:ender_eye");
    public ConfigurableItemStack cantWarpButtonItem = ConfigurableItemStack.of("minecraft:ender_pearl");

    public ConfigurableItemStack joinQueueButtonItem = PokemonItems.shared("metronome", "minecraft:lime_dye");
    public ConfigurableItemStack noQueueButtonItem = PokemonItems.shared("hard_stone", "minecraft:gray_dye");
    public ConfigurableItemStack leaveQueueButtonItem = PokemonItems.shared("eject_button", "minecraft:red_dye");
    public ConfigurableItemStack alreadyDefeatedButtonItem = PokemonItems.pick("pixelmon:nugget", null, "minecraft:gold_nugget");

    public ConfigurableItemStack gymsButtonItem = PokemonItems.shared("revive", "minecraft:totem_of_undying");
    public String gymsButtonColour = "<yellow>";

    public ConfigurableItemStack e4ButtonItem = PokemonItems.shared("max_revive", "minecraft:nether_star");
    public String e4ButtonColour = "<gold>";

    public ConfigurableItemStack e4CheckpointButtonItem = PokemonItems.shared("sticky_barb", "minecraft:lodestone");
    public String e4CheckpointButtonColour = "<dark_aqua>";

    public ConfigurableItemStack gymsOpenButtonItem = PokemonItems.pick("pixelmon:soul_dew", "cobblemon:rare_candy", "minecraft:lime_concrete");
    public String gymsOpenButtonColour = "<gold>";
    public ConfigurableItemStack gymsClosedButtonItem = PokemonItems.shared("iron_ball", "minecraft:red_concrete");
    public String gymsClosedButtonColour = "<red>";

    public int queueCheckInterval = 120;
    public int queueTeleportDelay = 2000;
    public int championValidationInterval = 6000;

    public int challengeExpiryTime = 60;
    public int teamSelectTime = 60;
    public int turnTime = 60;

    public int championNoLoginDemoteHours = 72;

    public int rewardIntervalHours = 168;
    public int weightedRewardsCount = 3;
    public List<RewardCommand> highestWinPercentageRewards = new ArrayList<>();
    public int winPercentageMatchMinimum = 5;
    public List<RewardCommand> highestBattleCountRewards = new ArrayList<>();
    public List<RewardCommand> winThresholdRewards = new ArrayList<>();

    public boolean showJoinMessages = true;

    public boolean skipToGyms = false;
    public boolean skipToEliteFours = false;

    public boolean showLeaderStats = true;

    public boolean challengerLoseOnEndbattle = false;
    public boolean stalemateOnEndbattle = true;
    public boolean challengerLoseOnDisqualify = true;
    public boolean stalemateOnDisqualify = false;

    public boolean removeCooldownLeaders = false;
    public boolean badgesLeaders = false;

    public String command = "aquagyms";
    public String aliases = "ag,gyms,gym";

    public boolean resetStats = true;
    public boolean giveLeaderRewards = true;

    public boolean challengersSkipTeamSelection = false;

    public boolean allowIllegalStats = false;

    public ConfigurableItemStack goBackButton = PokemonItems.shared("eject_button", "minecraft:red_dye");

    public boolean leadersLevelInBattle = false;
    public boolean playersLevelInBattle = true;

    public boolean leadersHaveGiveGymBadge = true;
    public boolean leadersHaveTakeGymBadge = true;

    public boolean allowEndBattle = true;
    public boolean allowEndBattleChallenger = true;

    public Map<String, String> formRemappings = new HashMap<>();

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

    public int getQueueTeleportDelay() {
        return Math.abs(this.queueTeleportDelay);
    }

    public Category getCategory(String name) {
        name = name.replace("_", " ");
        for (var category : this.categories) {
            if (category.getNameNoFormatting().equalsIgnoreCase(name)) {
                return category;
            }
        }
        return null;
    }

    public Category getFirstCategory() {
        return this.categories.get(0);
    }

    public Category getCategory(UUID id) {
        for (var category : this.categories) {
            if (category.uuid().equals(id)) {
                return category;
            }
        }
        return null;
    }

    public Category getOnlyCategory(boolean e4) {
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

    public Difficulty getGymDifficulty(String name) {
        name = name.replace("_", " ");
        for (var difficulty : this.difficulties) {
            if (difficulty.getName().equalsIgnoreCase(name)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getE4Difficulty(String name) {
        name = name.replace("_", " ");
        for (var difficulty : this.e4Difficulties) {
            if (difficulty.getName().equalsIgnoreCase(name)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getGymDifficulty(UUID uuid) {
        for (var difficulty : this.difficulties) {
            if (difficulty.getUuid().equals(uuid)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getE4Difficulty(UUID uuid) {
        for (var difficulty : this.e4Difficulties) {
            if (difficulty.getUuid().equals(uuid)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getNextGymDifficulty(Difficulty difficulty) {
        var index = this.difficulties.indexOf(difficulty);
        index++;
        if (index == this.difficulties.size()) {
            index = 0;
        }
        return this.difficulties.get(index);
    }

    public Difficulty getNextE4Difficulty(Difficulty difficulty) {
        var index = this.e4Difficulties.indexOf(difficulty);
        index++;
        if (index == this.e4Difficulties.size()) {
            index = 0;
        }
        return this.e4Difficulties.get(index);
    }

    public List<Text> getListOfCategoryNames() {
        List<Text> names = new ArrayList<>();
        this.categories.forEach(cat -> names.add(cat.getNameNoFormatting()));
        return names;
    }

    public List<Text> getListOfDifficultyNames() {
        List<Text> names = new ArrayList<>();
        this.difficulties.forEach(dif -> names.add(dif.getName()));
        return names;
    }

    public List<Text> getListOfE4DifficultyNames() {
        List<Text> names = new ArrayList<>();
        this.e4Difficulties.forEach(dif -> names.add(dif.getName()));
        return names;
    }

    public String remapFormName(String form) {
        return this.formRemappings.getOrDefault(form.toLowerCase(Locale.ROOT), form);
    }

    public Storage getPlayerStorage(String modid) {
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
}
