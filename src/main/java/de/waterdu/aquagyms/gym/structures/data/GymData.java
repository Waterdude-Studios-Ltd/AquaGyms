package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.rewards.Badge;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.battle.TrainerSettings;
import de.waterdu.atlantis.mod.wrapper.pokemon.battle.UBattleFormat;
import de.waterdu.atlantis.mod.wrapper.pokemon.entity.UTrainer;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.ItemUtils;
import de.waterdu.atlantis.util.item.PokemonItems;
import de.waterdu.atlantis.util.java.RandomUtils;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class GymData {

    public static final String GYM_ID = "GymID";
    public static final String IS_GYM_NPC = "IsGymNPC";

    private UUID uuid = UUID.randomUUID();
    private UUID difficultyId;
    private int minLevel = 0;
    private int levelCap = 50;
    private int teamSize = 6;
    private UBattleFormat format = UBattleFormat.SINGLES;
    private boolean raiseToLevelCap = true;
    private boolean raiseToLevelCapLeadersOnly = false;
    private boolean previewTeams = true;
    private String ai = PokemonItems.isPixelmon() ? "advanced" : "5";
    private Team team = new Team();
    private boolean copyBaseTeam = false;
    private boolean usePlayerTeams = false;
    private String bossMode = "";
    private Versus vsPlayer = new Versus();
    private Versus vsNpc = new Versus();
    private boolean enforceTyping = true;
    private int cooldown = 43200000;
    private ConfigurableItemStack badge = PokemonItems.pick("pixelmon:thunder_badge", null, "minecraft:gold_nugget");
    private Text badgeName = Text.of("&eThunder Badge");
    private int displayIndex = 0;
    private List<String> requirements = new ArrayList<>();
    private int fee = 0;
    private int rebattleFee = 0;
    private boolean giveFeeToLeader = false;
    private List<de.waterdu.aquagyms.gym.structures.data.Player> leaders = new ArrayList<>();
    private Set<LastFought> lastFought = new HashSet<>();
    private boolean teleportBack = true;
    private boolean meetRequirementsToWarp = false;
    private UUID npc = null;
    private Text hologram = Text.empty();
    private Text npcName = Text.of("Lt. Surge");
    private Text greeting = Text.of("Hey, kid! What do you think you're doing here?");
    private Text winMessage = Text.of("Lt. Surge doesn't lose challenges, kid!");
    private Text loseMessage = Text.of("Whoa! You're the real deal, kid!");
    private String skin = "";
    private Text ruleString = Text.of(TextHelper.START + "Rule 1: You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 2: <italic>You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 3: Someone yells 'Forfeit!', Struggles, blacks out, the fight is over");
    private boolean allowRebattle = false;
    private String battleGimmick = "";
    private boolean maxPp = true;

    private transient Gym gym = null;
    private transient EliteFourStage stage = null;

    public GymData() {}

    public GymData(Difficulty difficulty, NPCGym parent) {
        this.difficultyId = difficulty.uuid();
        if (parent instanceof Gym gym) {
            this.gym = gym;
        } else if (parent instanceof EliteFourStage stage) {
            this.stage = stage;
        }
        this.vsPlayer.challengerWinCommands().add(new RewardCommand("give @p " + PokemonItems.namespace() + ":rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
    }

    /**
     * Copies the gym data with a new UUID. The copy has no leaders, cooldowns or stats.
     *
     * @param data the gym data to copy
     */
    public GymData(GymData data) {
        this.difficultyId = data.difficultyId;
        this.minLevel = data.minLevel;
        this.levelCap = data.levelCap;
        this.teamSize = data.teamSize;
        this.format = data.format;
        this.raiseToLevelCap = data.raiseToLevelCap;
        this.raiseToLevelCapLeadersOnly = data.raiseToLevelCapLeadersOnly;
        this.previewTeams = data.previewTeams;
        this.ai = data.ai;
        this.team = new Team(data.team);
        this.copyBaseTeam = data.copyBaseTeam;
        this.usePlayerTeams = data.usePlayerTeams;
        this.bossMode = data.bossMode;
        this.vsPlayer = new Versus(data.vsPlayer);
        this.vsNpc = new Versus(data.vsNpc);
        this.enforceTyping = data.enforceTyping;
        this.cooldown = data.cooldown;
        this.badge = ConfigurableItemStack.of(data.badge.originalString());
        this.badgeName = data.badgeName.copy();
        this.displayIndex = data.displayIndex;
        this.requirements = new ArrayList<>(data.requirements);
        this.fee = data.fee;
        this.rebattleFee = data.rebattleFee;
        this.giveFeeToLeader = data.giveFeeToLeader;
        this.teleportBack = data.teleportBack;
        this.meetRequirementsToWarp = data.meetRequirementsToWarp;
        this.npc = data.npc;
        this.hologram = data.hologram.copy();
        this.npcName = data.npcName.copy();
        this.greeting = data.greeting.copy();
        this.winMessage = data.winMessage.copy();
        this.loseMessage = data.loseMessage.copy();
        this.skin = data.skin;
        this.ruleString = data.ruleString.copy();
        this.allowRebattle = data.allowRebattle;
        this.battleGimmick = data.battleGimmick;
        this.maxPp = data.maxPp;
    }

    public Text ruleString() {
        return this.ruleString;
    }

    public Text badgeNameFormatted() {
        return this.badgeName;
    }

    public Button.Builder button(int index) {
        var difficulty = this.difficulty();
        var r = "<reset><gray>";
        return Button.builder()
                .name(this.venueName())
                .loreLines(r + "Difficulty: <white>" + difficulty.formattedName())
                .item(this.generateBadge())
                .index(index);
    }

    public Text badgeName() {
        return this.badgeNameFormatted();
    }

    public NPCGym parent() {
        if (this.gym != null) {
            return this.gym;
        }

        if (this.stage != null) {
            return this.stage;
        }

        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (var data : gym.gymData()) {
                if (this.uuid.equals(data.uuid())) {
                    this.gym = gym;
                    return gym;
                }
            }
        }
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var stage : eliteFour.stages()) {
                if (this.uuid.equals(stage.data().uuid())) {
                    this.stage = stage;
                    return stage;
                }
            }
        }
        return null;
    }

    public EliteFour eliteFourIfPresent() {
        return this.parent() instanceof EliteFourStage stage ? stage.parent() : null;
    }

    public ConfigurableLevel dimension() {
        return this.parent().dimension();
    }

    public void addRequirement(GymData data) {
        this.requirements.add(data.id());
    }

    public void removeRequirement(GymData data) {
        this.requirements.removeIf(id -> id.equals(data.id()));
    }

    public boolean hasRequirements(Player gp) {
        for (var iterator = this.requirements.iterator(); iterator.hasNext();) {
            var requirement = iterator.next();
            var rq = Gyms.data(requirement);
            if (rq == null) {
                iterator.remove();
                continue;
            }
            if (!gp.hasBadge(rq, true)) {
                return false;
            }
        }
        return true;
    }

    public void setOnCooldown(Player player) {
        if (this.cooldown > 0) {
            this.lastFought.add(new LastFought(player));
            this.parent().save();
        }
    }

    public long isOnCooldown(UUID uuid) {
        for (var iterator = this.lastFought.iterator(); iterator.hasNext();) {
            var lf = iterator.next();
            if (!lf.expired(this)) {
                if (lf.player().equals(uuid)) {
                    this.parent().save();
                    return (lf.time() + this.cooldown) - System.currentTimeMillis();
                }
            } else {
                iterator.remove();
            }
        }
        this.parent().save();
        return -1;
    }

    public void clearCooldown(UUID uuid) {
        this.lastFought.removeIf(lf -> lf.player().equals(uuid));
    }

    public String requirementsLore(boolean start) {
        return this.requirementsLore(start, false);
    }

    public String requirementsLore(boolean start, boolean trim) {
        var builder = new StringBuilder();
        if (!trim) {
            builder.append(start ? TextHelper.START : TextHelper.NEWLINE);
            builder.append(Config.format("badgeRequirements"));
        } else {
            builder.append(TextHelper.START);
        }
        if (this.requirements.isEmpty()) {
            if (!trim) {
                builder.append(TextHelper.NEWLINE);
                builder.append(TextHelper.NEWLINE);
            }
            builder.append(Config.format("none"));
        } else {
            var first = true;
            for (var iterator = this.requirements.iterator(); iterator.hasNext();) {
                var requirement = iterator.next();
                var data = Gyms.data(requirement);
                if (data != null) {
                    if (!trim || !first) {
                        builder.append(TextHelper.NEWLINE);
                    }
                    first = false;
                    builder.append(TextHelper.NEWLINE).append(data.badgeName()).append(TextHelper.NEWLINE)
                            .append(data.parent().facilityName()).append(": ").append(data.parent().qualifiedName())
                            .append(TextHelper.NEWLINE).append(Config.format("difficulty"))
                            .append(data.difficulty().formattedName());
                } else {
                    iterator.remove();
                }
            }
        }
        return builder.toString();
    }

    public Difficulty difficulty() {
        var config = Config.settings();
        return this.parent() instanceof Gym ? config.gymDifficulty(this.difficultyId) : config.e4Difficulty(this.difficultyId);
    }

    public BattleRulesAG rules(Player ignore) {
        return this.versus(!this.isALeaderOnline(ignore)).rules();
    }

    public ItemStack generateBadge() {
        return this.generateBadge(this.parent());
    }

    public ItemStack generateBadge(NPCGym gym) {
        var item = this.badge.stack().getItem();
        if (item != null) {
            var stack = new ItemStack(item);
            ItemUtils.setDisplayName(stack, this.badgeNameFormatted());
            ItemUtils.setDisplayLore(stack, this.itemLore(gym).split("\n"));
            return stack;
        }
        TridentLogger.error("Invalid badge {}", this.badge);
        return ItemStack.EMPTY;
    }

    public Text itemLore() {
        return this.itemLore(this.parent());
    }

    public Text itemLore(Badge badge) {
        return this.itemLore(this.parent(), badge);
    }

    public Text itemLore(NPCGym gym) {
        var difficulty = this.difficulty();
        return Text.of(TextHelper.START)
                .append(gym.facilityName())
                .append(": ")
                .append(gym.qualifiedName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("difficulty"))
                .append(difficulty == null ? "Not Set" : this.difficulty().formattedName());
    }

    public Text itemLore(NPCGym gym, Badge badge) {
        return Text.of(TextHelper.START)
                .append(gym.facilityName())
                .append(": ")
                .append(gym.qualifiedName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("difficulty")).append(this.difficulty().formattedName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("givenBy")).append("<white>").append(badge.leaderName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("obtained")).append("<white>").append(badge.obtainedAtText())
                .append(TextHelper.NEWLINE)
                .append(Config.format("teamUsed")).append("<white>").append(badge.teamUsed());
    }

    public String id() {
        return this.id(this.parent());
    }

    public String id(NPCGym gym) {
        var nbtKey = gym.id();
        return gym.id() + (nbtKey.contains("#") ? "" : "-" + this.difficulty().ordinal(false) + "#G");
    }

    public Text venueName() {
        return Text.empty().append("<gray>").append(this.parent().qualifiedName())
                .append("<gray>").append(" - ").append(this.difficulty().formattedName()).append("<gray>");
    }

    public Text npcName() {
        return this.npcName;
    }

    public Text hologram() {
        return this.hologram;
    }

    public void setupNpc(Player challenger, UTrainer<?> trainer, boolean async) throws PokemonImportException {
        if (trainer == null) {
            trainer = this.npcEntity();
        }
        if (trainer != null) {
            this.npc = trainer.entity().getUUID();
        }
        this.updateNpc(trainer, challenger, async);
    }

    //  1 = Success
    //  0 = In battle
    // -1 = Already dead
    public int killNpc() {
        var trainer = this.npcEntity();
        if (trainer != null) {
            trainer.entity().remove(Entity.RemovalReason.DISCARDED);
            return 1;
        }
        return -1;
    }

    public UTrainer<?> spawnNpc() {
        var world = this.parent().dimension().getOrOverworld();
        return this.spawnNpc(world, this.parent().leaderPosition(), this.npcName());
    }

    public UTrainer<?> spawnNpc(ServerLevel level, LocalPosition pos, Text name) {
        var displayName = this.hologram.isEmpty() ? name.compile() : this.hologram().compile();
        var trainer = Mods.pokemon().spawnTrainer(level, pos.add(0, 1, 0), pos.yRot(), displayName);
        var data = EntityUtils.persistentData(trainer.entity());
        data.putString(GymData.GYM_ID, this.id());
        data.putBoolean(GymData.IS_GYM_NPC, true);
        if (!this.skin.isBlank()) {
            trainer.setSkin(this.skin);
        }
        this.setNpc(trainer.entity().getUUID());
        this.parent().save();
        return trainer;
    }

    public void updateNpc(UTrainer<?> trainer, Player challenger, boolean async) throws PokemonImportException {
        if (trainer == null) {
            trainer = this.spawnNpc(this.parent().dimension().getOrOverworld(), this.parent().leaderPosition(), this.npcName());
            this.npc = trainer.entity().getUUID();
        }
        if (!this.leaders.isEmpty() && this.usePlayerTeams) {
            var randomLeader = RandomUtils.element(this.leaders);
            if (randomLeader.team().valid()) {
                randomLeader.team().apply(trainer, this);
            } else {
                this.team.apply(trainer, this);
            }
        } else {
            this.team.apply(trainer, this);
        }
        var data = EntityUtils.persistentData(trainer.entity());
        data.putString(GymData.GYM_ID, this.id());
        data.putBoolean(GymData.IS_GYM_NPC, true);
        if (!this.skin.isBlank()) {
            trainer.setSkin(this.skin);
        }
        this.parent().save();
    }

    public TrainerSettings trainerSettings() {
        return new TrainerSettings(this.ai.isBlank() ? null : this.ai, this.bossMode.isBlank() ? null : this.bossMode);
    }

    public boolean isNpcInBattle() {
        var trainer = this.npcEntity();
        return trainer != null && trainer.isInBattle();
    }

    public boolean isALeaderOnline(Player ignore) {
        for (var leader : this.leaders) {
            var player = leader.player();
            if (player != null) {
                if (ignore == null || !player.getUUID().equals(ignore.uuid())) {
                    var gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
                    if (gp.isOpen(this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // false = Already a leader of this gym
    // true = Success
    public boolean addLeader(Player player) {
        if (this.leaders.contains(player)) {
            return false;
        }
        var parent = this.parent();
        if (parent instanceof Gym) {
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.addLeadership(this);
        } else if (parent instanceof GymDataE4) {
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.addEliteFour(this);
        } else {
            for (var champion : this.leaders) {
                var data = AquaGyms.CONFIG.get(Player.class, champion.uuid()).getNow(null);
                if (data != null) {
                    data.setChampion(null);
                }
            }
            this.leaders.clear();
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.setChampion(this);
        }
        this.parent().save();
        return true;
    }

    public boolean removeLeader(Player player) {
        var removed = this.leaders.removeIf(leader -> leader.equals(player));
        if (removed) {
            var parent = this.parent();
            if (parent instanceof Gym) {
                player.removeLeadership(this);
            } else if (parent instanceof GymDataE4) {
                player.removeEliteFour(this);
            } else {
                player.setChampion(null);
            }
            player.removeLeadership(this);
        }
        this.parent().save();
        return removed;
    }

    public boolean removeLeader(int index) {
        if (index >= 0 && index < this.leaders.size()) {
            return this.leaders.remove(index) != null;
        }
        return false;
    }

    public boolean removeLeader(String name) {
        var player = PlayerHelper.player(name).getNow(null);
        if (player != null) {
            return this.removeLeader(player);
        }
        return this.leaders.removeIf(leader -> leader.equals(name));
    }

    public boolean isLeader(Player player) {
        for (var p : this.leaders) {
            if (p.uuid().equals(player.uuid())) {
                return true;
            }
        }
        return false;
    }

    public boolean isLeader(UUID uuid) {
        for (var p : this.leaders) {
            if (p.uuid().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player leaderPlayerObject(Player player) {
        return this.leaderPlayerObject(player.uuid());
    }

    public de.waterdu.aquagyms.gym.structures.data.Player leaderPlayerObject(UUID uuid) {
        for (var player : this.leaders) {
            if (player.uuid().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player leaderPlayerObject(String name) {
        for (var player : this.leaders) {
            if (player.name().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public List<String> stringListOfLeaderNames() {
        List<String> names = new ArrayList<>();
        for (var p : this.leaders) {
            names.add(p.name());
        }
        return names;
    }

    public UTrainer<?> npcEntity() {
        if (this.npc == null) {
            return null;
        }
        var e = this.dimension().getOrOverworld().getEntity(this.npc);
        return e == null || e.isRemoved() ? null : Mods.pokemon().trainer(e);
    }

    public boolean canRebattle() {
        return !(this.parent() instanceof Gym) || this.allowRebattle;
    }

    public int fee(boolean rebattle) {
        return rebattle ? this.rebattleFee : this.fee;
    }

    public int fee(Player gp) {
        return this.fee(gp.hasBadge(this, true));
    }

    /**
     * @param npc {@code true} for the settings against an NPC leader, {@code false} for a player leader
     * @return the rules, commands and stats against that type of leader
     */
    public Versus versus(boolean npc) {
        return npc ? this.vsNpc : this.vsPlayer;
    }

    public Versus vsPlayer() {
        return this.vsPlayer;
    }

    public Versus vsNpc() {
        return this.vsNpc;
    }

    public Button.Builder statsButton(int index) {
        var lore = new ArrayList<>(this.vsNpc.stats().lore("NPC"));
        lore.addAll(this.vsPlayer.stats().lore("Player"));
        lore.add("<dark_gray>Shift click to reset stats");
        return Button.builder()
                .index(index)
                .item(Items.END_CRYSTAL)
                .name("<gold>Stats")
                .lore(lore);
    }

    public void resetStats() {
        this.vsNpc.stats().reset();
        this.vsPlayer.stats().reset();
    }

    public UUID uuid() {
        return this.uuid;
    }

    public UUID difficultyId() {
        return this.difficultyId;
    }

    public void setDifficultyId(UUID difficultyId) {
        this.difficultyId = difficultyId;
    }

    public int minLevel() {
        return this.minLevel;
    }

    public int levelCap() {
        return this.levelCap;
    }

    public int teamSize() {
        return this.teamSize;
    }

    public UBattleFormat format() {
        return this.format;
    }

    public void setFormat(UBattleFormat format) {
        this.format = format;
    }

    public boolean isRaiseToLevelCap() {
        return this.raiseToLevelCap;
    }

    public void setRaiseToLevelCap(boolean raiseToLevelCap) {
        this.raiseToLevelCap = raiseToLevelCap;
    }

    public boolean isRaiseToLevelCapLeadersOnly() {
        return this.raiseToLevelCapLeadersOnly;
    }

    public void setRaiseToLevelCapLeadersOnly(boolean raiseToLevelCapLeadersOnly) {
        this.raiseToLevelCapLeadersOnly = raiseToLevelCapLeadersOnly;
    }

    public boolean isPreviewTeams() {
        return this.previewTeams;
    }

    public void setPreviewTeams(boolean previewTeams) {
        this.previewTeams = previewTeams;
    }

    public String ai() {
        return this.ai;
    }

    public void setAi(String ai) {
        this.ai = ai;
    }

    public Team team() {
        return this.team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public boolean isCopyBaseTeam() {
        return this.copyBaseTeam;
    }

    public void setCopyBaseTeam(boolean copyBaseTeam) {
        this.copyBaseTeam = copyBaseTeam;
    }

    public boolean isUsePlayerTeams() {
        return this.usePlayerTeams;
    }

    public void setUsePlayerTeams(boolean usePlayerTeams) {
        this.usePlayerTeams = usePlayerTeams;
    }

    public String bossMode() {
        return this.bossMode;
    }

    public void setBossMode(String bossMode) {
        this.bossMode = bossMode;
    }

    public boolean isEnforceTyping() {
        return this.enforceTyping;
    }

    public void setEnforceTyping(boolean enforceTyping) {
        this.enforceTyping = enforceTyping;
    }

    public int cooldown() {
        return this.cooldown;
    }

    public ConfigurableItemStack badge() {
        return this.badge;
    }

    public int displayIndex() {
        return this.displayIndex;
    }

    public List<String> requirements() {
        return this.requirements;
    }

    public int fee() {
        return this.fee;
    }

    public int rebattleFee() {
        return this.rebattleFee;
    }

    public boolean isGiveFeeToLeader() {
        return this.giveFeeToLeader;
    }

    public void setGiveFeeToLeader(boolean giveFeeToLeader) {
        this.giveFeeToLeader = giveFeeToLeader;
    }

    public List<de.waterdu.aquagyms.gym.structures.data.Player> leaders() {
        return this.leaders;
    }

    public Set<LastFought> lastFought() {
        return this.lastFought;
    }

    public boolean isTeleportBack() {
        return this.teleportBack;
    }

    public void setTeleportBack(boolean teleportBack) {
        this.teleportBack = teleportBack;
    }

    public boolean isMeetRequirementsToWarp() {
        return this.meetRequirementsToWarp;
    }

    public void setMeetRequirementsToWarp(boolean meetRequirementsToWarp) {
        this.meetRequirementsToWarp = meetRequirementsToWarp;
    }

    public UUID npc() {
        return this.npc;
    }

    public void setNpc(UUID npc) {
        this.npc = npc;
    }

    public Text greeting() {
        return this.greeting;
    }

    public Text winMessage() {
        return this.winMessage;
    }

    public Text loseMessage() {
        return this.loseMessage;
    }

    public String skin() {
        return this.skin;
    }

    public boolean isAllowRebattle() {
        return this.allowRebattle;
    }

    public void setAllowRebattle(boolean allowRebattle) {
        this.allowRebattle = allowRebattle;
    }

    public String battleGimmick() {
        return this.battleGimmick;
    }

    public void setBattleGimmick(String battleGimmick) {
        this.battleGimmick = battleGimmick;
    }

    public boolean isMaxPp() {
        return this.maxPp;
    }

    public void setMaxPp(boolean maxPp) {
        this.maxPp = maxPp;
    }
}
