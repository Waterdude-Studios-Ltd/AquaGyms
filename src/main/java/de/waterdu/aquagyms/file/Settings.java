package de.waterdu.aquagyms.file;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.ModItems;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.auto.LoadOrder;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.file.storage.Flatfile;
import de.waterdu.atlantis.file.storage.Storage;
import de.waterdu.atlantis.util.config.DatabaseSettings;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Setter
@Getter
@FileBackedObject(mod = AquaGyms.ID, path = "config.json", order = LoadOrder.FIRST)
public class Settings implements Configuration {

    private boolean useDatabase = false;
    private DatabaseSettings databaseSettings = new DatabaseSettings.Explicit("127.0.0.1", 3306, "root", "admin");

    public boolean shouldPrintSaveMessage = true;

    public List<Difficulty> difficulties = Lists.newArrayList();
    public List<Difficulty> e4Difficulties = Lists.newArrayList();

    public List<Category> categories = Lists.newArrayList();

    public short categoryScreenRows = 4;
    public short gymScreenRows = 3;
    public short e4ScreenRows = 3;
    public short badgeScreenRows = 6;
    public short leadersScreenRows = 3;
    public short manageGymsScreenRows = 3;

    public List<Integer> gymSlots = Lists.newArrayList(1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14, 15, 16);
    public List<Integer> e4Slots = Lists.newArrayList(2,4,6,12,14);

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

    public ConfigurableItemStack leftButtonItem = ModItems.pick("pixelmon:trade_holder_left", null, "minecraft:spectral_arrow");
    public ConfigurableItemStack rightButtonItem = ModItems.pick("pixelmon:trade_holder_right", null, "minecraft:spectral_arrow");
    public ChatFormatting leftRightButtonColour = ChatFormatting.LIGHT_PURPLE;

    public ConfigurableItemStack categoryButtonItem = ModItems.pick("pixelmon:lustrous_orb", null, "minecraft:compass");
    public ChatFormatting categoryButtonColour = ChatFormatting.YELLOW;
    public int categoryPageGoBackIndex = -1;

    public ConfigurableItemStack rulesButtonItem = ConfigurableItemStack.of("minecraft:book");

    public ConfigurableItemStack warpButtonItem = ConfigurableItemStack.of("minecraft:ender_eye");
    public ConfigurableItemStack cantWarpButtonItem = ConfigurableItemStack.of("minecraft:ender_pearl");

    public ConfigurableItemStack joinQueueButtonItem = ModItems.shared("metronome", "minecraft:lime_dye");
    public ConfigurableItemStack noQueueButtonItem = ModItems.shared("hard_stone", "minecraft:gray_dye");
    public ConfigurableItemStack leaveQueueButtonItem = ModItems.shared("eject_button", "minecraft:red_dye");
    public ConfigurableItemStack alreadyDefeatedButtonItem = ModItems.pick("pixelmon:nugget", null, "minecraft:gold_nugget");

    public ConfigurableItemStack gymsButtonItem = ModItems.shared("revive", "minecraft:totem_of_undying");
    public ChatFormatting gymsButtonColour = ChatFormatting.YELLOW;

    public ConfigurableItemStack e4ButtonItem = ModItems.shared("max_revive", "minecraft:nether_star");
    public ChatFormatting e4ButtonColour = ChatFormatting.GOLD;

    public ConfigurableItemStack e4CheckpointButtonItem = ModItems.shared("sticky_barb", "minecraft:lodestone");
    public ChatFormatting e4CheckpointButtonColour = ChatFormatting.DARK_AQUA;

    public ConfigurableItemStack gymsOpenButtonItem = ModItems.pick("pixelmon:soul_dew", "cobblemon:rare_candy", "minecraft:lime_concrete");
    public ChatFormatting gymsOpenButtonColour = ChatFormatting.GOLD;
    public ConfigurableItemStack gymsClosedButtonItem = ModItems.shared("iron_ball", "minecraft:red_concrete");
    public ChatFormatting gymsClosedButtonColour = ChatFormatting.RED;

    public int queueCheckInterval = 120;
    public int queueTeleportDelay = 2000;
    public int championValidationInterval = 6000;

    public int challengeExpiryTime = 60;
    public int teamSelectTime = 60;
    public int turnTime = 60;

    public int championNoLoginDemoteHours = 72;

    public int rewardIntervalHours = 168;
    public int weightedRewardsCount = 3;
    public List<RewardCommand> highestWinPercentageRewards = Lists.newArrayList();
    public int winPercentageMatchMinimum = 5;
    public List<RewardCommand> highestBattleCountRewards = Lists.newArrayList();
    public List<RewardCommand> winThresholdRewards = Lists.newArrayList();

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

    public ConfigurableItemStack goBackButton = ModItems.shared("eject_button", "minecraft:red_dye");

    public boolean leadersLevelInBattle = false;
    public boolean playersLevelInBattle = true;

    public boolean leadersHaveGiveGymBadge = true;
    public boolean leadersHaveTakeGymBadge = true;

    public boolean allowEndBattle = true;
    public boolean allowEndBattleChallenger = true;

    public Map<String, String> formRemappings = Maps.newHashMap();

    public Settings() {
        this.difficulties.add(new Difficulty("Standard", ChatFormatting.GREEN));
        this.difficulties.add(new Difficulty("Advanced", ChatFormatting.YELLOW));
        this.difficulties.add(new Difficulty("Expert", ChatFormatting.RED));

        this.categories.add(new Category("Kanto", ChatFormatting.BLUE, 11));
        this.categories.add(new Category("Johto", ChatFormatting.BLUE, 12));
        this.categories.add(new Category("Hoenn", ChatFormatting.BLUE, 13));
        this.categories.add(new Category("Sinnoh", ChatFormatting.BLUE, 14));
        this.categories.add(new Category("Unova", ChatFormatting.BLUE, 15));
        this.categories.add(new Category("Kalos", ChatFormatting.BLUE, 21));
        this.categories.add(new Category("Alola", ChatFormatting.BLUE, 22));
        this.categories.add(new Category("Galar", ChatFormatting.BLUE, 23));

        this.e4Difficulties.add(new Difficulty("Standard", ChatFormatting.RED));
        this.e4Difficulties.add(new Difficulty("Rematch", ChatFormatting.DARK_RED));

        this.highestWinPercentageRewards.add(new RewardCommand("give @p " + ModItems.namespace() + ":rare_candy 32",
                Text.of("You have earned 32 Rare Candy!"), Text.of("32x Rare Candy"), 5, false));
        this.highestBattleCountRewards.add(new RewardCommand("give @p " + ModItems.namespace() + ":rare_candy 32",
                Text.of("You have earned 32 Rare Candy!"), Text.of("32x Rare Candy"), 5, false));
        this.winThresholdRewards.add(new RewardCommand("give @p " + ModItems.namespace() + ":rare_candy 32",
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
        for (Category category : this.categories) {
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
        for (Category category : this.categories) {
            if (category.getUuid().equals(id)) {
                return category;
            }
        }
        return null;
    }

    public Category getOnlyCategory(boolean e4) {
        Category c = null;
        int count = 0;
        for (Category category : this.categories) {
            if ((category.isGym() && !e4) || (category.isE4() && e4)) {
                count++;
                c = category;
            }
        }
        return count == 1 ? c : null;
    }

    public Difficulty getGymDifficulty(String name) {
        name = name.replace("_", " ");
        for (Difficulty difficulty : this.difficulties) {
            if (difficulty.getName().equalsIgnoreCase(name)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getE4Difficulty(String name) {
        name = name.replace("_", " ");
        for (Difficulty difficulty : this.e4Difficulties) {
            if (difficulty.getName().equalsIgnoreCase(name)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getGymDifficulty(UUID uuid) {
        for (Difficulty difficulty : this.difficulties) {
            if (difficulty.getUuid().equals(uuid)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getE4Difficulty(UUID uuid) {
        for (Difficulty difficulty : this.e4Difficulties) {
            if (difficulty.getUuid().equals(uuid)) {
                return difficulty;
            }
        }
        return null;
    }

    public Difficulty getNextGymDifficulty(Difficulty difficulty) {
        int index = this.difficulties.indexOf(difficulty);
        index++;
        if (index == this.difficulties.size()) {
            index = 0;
        }
        return this.difficulties.get(index);
    }

    public Difficulty getNextE4Difficulty(Difficulty difficulty) {
        int index = this.e4Difficulties.indexOf(difficulty);
        index++;
        if (index == this.e4Difficulties.size()) {
            index = 0;
        }
        return this.e4Difficulties.get(index);
    }

    public List<Text> getListOfCategoryNames() {
        List<Text> names = Lists.newArrayList();
        this.categories.forEach(cat -> names.add(cat.getNameNoFormatting()));
        return names;
    }

    public List<Text> getListOfDifficultyNames() {
        List<Text> names = Lists.newArrayList();
        this.difficulties.forEach(dif -> names.add(dif.getName()));
        return names;
    }

    public List<Text> getListOfE4DifficultyNames() {
        List<Text> names = Lists.newArrayList();
        this.e4Difficulties.forEach(dif -> names.add(dif.getName()));
        return names;
    }

    public String remapFormName(String form) {
        return this.formRemappings.getOrDefault(form.toLowerCase(Locale.ROOT), form);
    }

    public Storage getPlayerStorage(String modid) {
        return this.useDatabase ? this.databaseSettings.storage(modid) : new Flatfile();
    }
}
