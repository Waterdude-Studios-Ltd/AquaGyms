package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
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
import de.waterdu.atlantis.util.level.LocalPosition;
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
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class GymData {

    public static final String GYM_ID = "GymID";
    public static final String IS_GYM_NPC = "IsGymNPC";

    public UUID uniqueID = UUID.randomUUID();
    public int difficulty;
    public UUID difficultyID;
    public int minLevel = 0;
    public int levelCap = 50;
    public int teamSize = 6;
    public UBattleFormat format = UBattleFormat.SINGLES;
    public boolean raiseToLevelCap = true;
    public boolean raiseToLevelCapLeadersOnly = false;
    public boolean previewTeams = true;
    public String ai = PokemonItems.isPixelmon() ? "advanced" : "5";
    public Team team = new Team();
    public boolean copyBaseTeam = false;
    public boolean usePlayerTeams = false;
    public String bossMode = "";
    public BattleRulesAG battleRulesPlayer = new BattleRulesAG();
    public BattleRulesAG battleRulesNPC = new BattleRulesAG();
    public boolean enforceTyping = true;
    public int cooldown = 43200000;
    public ConfigurableItemStack badge = PokemonItems.pick("pixelmon:thunder_badge", null, "minecraft:gold_nugget");
    public Text badgeName = Text.of("&eThunder Badge");
    public int displayIndex = 0;
    public List<String> requirements = new ArrayList<>();
    public int fee = 0;
    public int rebattleFee = 0;
    public boolean giveFeeToLeader = false;
    public List<RewardCommand> challengeCommandsPlayer = new ArrayList<>();
    public List<RewardCommand> challengeCommandsNPC = new ArrayList<>();
    public List<RewardCommand> startCommandsPlayer = new ArrayList<>();
    public List<RewardCommand> startCommandsNPC = new ArrayList<>();
    public List<RewardCommand> playerWinCommandsPlayer = new ArrayList<>();
    public List<RewardCommand> playerWinCommandsNPC = new ArrayList<>();
    public List<RewardCommand> playerLoseCommandsPlayer = new ArrayList<>();
    public List<RewardCommand> playerLoseCommandsNPC = new ArrayList<>();
    public List<de.waterdu.aquagyms.gym.structures.data.Player> leaders = new ArrayList<>();
    public Set<LastFought> lastFought = new HashSet<>();
    public boolean teleportBack = true;
    public boolean meetRequirementsToWarp = false;
    public UUID npc = null;
    public Text hologram = Text.empty();
    public Text npcName = Text.of("Lt. Surge");
    public Text greeting = Text.of("Hey, kid! What do you think you're doing here?");
    public Text winMessage = Text.of("Lt. Surge doesn't lose challenges, kid!");
    public Text loseMessage = Text.of("Whoa! You're the real deal, kid!");
    public String skin = "";
    public Text ruleString = Text.of(TextHelper.START + "Rule 1: You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 2: <italic>You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 3: Someone yells 'Forfeit!', Struggles, blacks out, the fight is over");
    public boolean allowRebattle = false;
    public String battleGimmick = "";
    public boolean maxPP = true;
    private GymStats stats = new GymStats();

    public transient Gym gym = null;
    public transient GymDataE4 e4 = null;
    public transient GymDataChampion champion = null;

    public GymData() {}

    public GymData(Difficulty difficultyID, NPCGym parent) {
        this.difficultyID = difficultyID.getUuid();
        if (parent instanceof Gym) {
            this.gym = (Gym)parent;
        } else if (parent instanceof GymDataE4) {
            this.e4 = (GymDataE4)parent;
        } else if (parent instanceof GymDataChampion) {
            this.champion = (GymDataChampion) parent;
        }
        this.playerWinCommandsPlayer.add(new RewardCommand("give @p " + PokemonItems.namespace() + ":rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
    }

    public GymData(Difficulty difficultyID) {
        this.difficultyID = difficultyID.getUuid();
        this.playerWinCommandsPlayer.add(new RewardCommand("give @p " + PokemonItems.namespace() + ":rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
    }

    public GymData(GymData data) {
        this.uniqueID = UUID.randomUUID();
        this.difficulty = data.difficulty;
        this.difficultyID = data.difficultyID;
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
        this.battleRulesPlayer = data.battleRulesPlayer.clone();
        this.battleRulesNPC = data.battleRulesNPC.clone();
        this.enforceTyping = data.enforceTyping;
        this.cooldown = data.cooldown;
        this.badge = ConfigurableItemStack.of(data.badge.originalString());
        this.badgeName = data.badgeName.copy();
        this.displayIndex = data.displayIndex;
        this.requirements = new ArrayList<>(data.requirements);
        this.fee = data.fee;
        this.rebattleFee = data.rebattleFee;
        this.giveFeeToLeader = data.giveFeeToLeader;
        this.challengeCommandsPlayer = new ArrayList<>();
        for (var rc : data.challengeCommandsPlayer) {
            this.challengeCommandsPlayer.add(new RewardCommand(rc));
        }
        for (var rc : data.challengeCommandsNPC) {
            this.challengeCommandsNPC.add(new RewardCommand(rc));
        }
        for (var rc : data.startCommandsPlayer) {
            this.startCommandsPlayer.add(new RewardCommand(rc));
        }
        for (var rc : data.startCommandsNPC) {
            this.startCommandsNPC.add(new RewardCommand(rc));
        }
        for (var rc : data.playerWinCommandsPlayer) {
            this.playerWinCommandsPlayer.add(new RewardCommand(rc));
        }
        for (var rc : data.playerWinCommandsNPC) {
            this.playerWinCommandsNPC.add(new RewardCommand(rc));
        }
        for (var rc : data.playerLoseCommandsPlayer) {
            this.playerLoseCommandsPlayer.add(new RewardCommand(rc));
        }
        for (var rc : data.playerLoseCommandsNPC) {
            this.playerLoseCommandsNPC.add(new RewardCommand(rc));
        }
        this.leaders = new ArrayList<>();
        this.lastFought = new HashSet<>();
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
        this.stats = new GymStats();
    }

    public Text getRuleString() {
        return this.ruleString;
    }

    public Text getBadgeNameFormatted() {
        return this.badgeName;
    }

    public Button.Builder getButton(int index) {
        var difficulty = this.getDifficulty();
        var r = "<reset><gray>";
        return Button.builder()
                .name(this.getVenueName())
                .loreLines(r + "Difficulty: <white>" + difficulty.getFormattedName())
                .item(this.generateBadge())
                .index(index);
    }

    public Text getBadgeName() {
        return this.getBadgeNameFormatted();
    }

    public NPCGym getParent() {
        if (this.gym != null) {
            return this.gym;
        }
        if (this.e4 != null) {
            return this.e4;
        }
        if (this.champion != null) {
            return this.champion;
        }

        for (var gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (var gymData : gym.gymData()) {
                if (this.getUUID().equals(gymData.getUUID())) {
                    this.gym = gym;
                    return this.gym;
                }
            }
        }
        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (var e4Data : eliteFour.eliteFourData()) {
                if (this.getUUID().equals(e4Data.data().getUUID())) {
                    this.e4 = e4Data;
                    return this.e4;
                }
            }
            for (var championData : eliteFour.championData()) {
                if (this.getUUID().equals(championData.data().getUUID())) {
                    this.champion = championData;
                    return this.champion;
                }
            }
        }

        if (this.gym != null || this.e4 != null || this.champion != null) {
            return this.getParent();
        }

        return null;
    }

    public EliteFour getEliteFourIfPresent() {
        var parent = this.getParent();
        if (parent instanceof GymDataE4) {
            return ((GymDataE4) parent).eliteFour();
        } else if (parent instanceof GymDataChampion) {
            return ((GymDataChampion) parent).eliteFour();
        } else {
            return null;
        }
    }

    public ConfigurableLevel getDimension() {
        return this.getParent().dimension();
    }

    public void addRequirement(GymData data) {
        this.requirements.add(data.getID());
    }

    public void removeRequirement(GymData data) {
        this.requirements.removeIf(id -> id.equals(data.getID()));
    }

    public boolean hasRequirements(Player gp) {
        for (var iterator = this.requirements.iterator(); iterator.hasNext();) {
            var requirement = iterator.next();
            var rq = Gyms.getData(requirement);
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
            this.getParent().save();
        }
    }

    public long isOnCooldown(UUID uuid) {
        for (var iterator = this.lastFought.iterator(); iterator.hasNext();) {
            var lf = iterator.next();
            if (!lf.expired(this)) {
                if (lf.player().equals(uuid)) {
                    this.getParent().save();
                    return (lf.time() + this.cooldown) - System.currentTimeMillis();
                }
            } else {
                iterator.remove();
            }
        }
        this.getParent().save();
        return -1;
    }

    public void clearCooldown(UUID uuid) {
        this.lastFought.removeIf(lf -> lf.player().equals(uuid));
    }

    public String getRequirementsLore(boolean start) {
        return this.getRequirementsLore(start, false);
    }

    public String getRequirementsLore(boolean start, boolean trim) {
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
                var data = Gyms.getData(requirement);
                if (data != null) {
                    if (!trim || !first) {
                        builder.append(TextHelper.NEWLINE);
                    }
                    first = false;
                    builder.append(TextHelper.NEWLINE).append(data.getBadgeName()).append(TextHelper.NEWLINE)
                            .append(data.getParent().getFacilityName()).append(": ").append(data.getParent().getQualifiedName())
                            .append(TextHelper.NEWLINE).append(Config.format("difficulty"))
                            .append(data.getDifficulty().getFormattedName());
                } else {
                    iterator.remove();
                }
            }
        }
        return builder.toString();
    }

    public Difficulty getDifficulty() {
        var config = Config.settings();
        var parent = this.getParent();
        if (parent instanceof Gym) {
            for (var difficulty : config.difficulties()) {
                if (this.difficultyID == null) {
                    this.difficultyID = config.difficulties().get(this.difficulty).getUuid();
                }
                if (difficulty.getUuid().equals(this.difficultyID)) {
                    return difficulty;
                }
            }
        } else {
            for (var difficulty : config.e4Difficulties()) {
                if (this.difficultyID == null) {
                    this.difficultyID = config.e4Difficulties().get(this.difficulty).getUuid();
                }
                if (difficulty.getUuid().equals(this.difficultyID)) {
                    return difficulty;
                }
            }
        }
        return null;
    }

    public BattleRulesAG getRules(Player ignore) {
        return this.isALeaderOnline(ignore) ? this.battleRulesPlayer : this.battleRulesNPC;
    }

    public ItemStack generateBadge() {
        return this.generateBadge(this.getParent());
    }

    public ItemStack generateBadge(NPCGym gym) {
        var item = this.badge.stack().getItem();
        if (item != null) {
            var stack = new ItemStack(item);
            ItemUtils.setDisplayName(stack, this.getBadgeNameFormatted());
            ItemUtils.setDisplayLore(stack, this.getItemLore(gym).split("\n"));
            return stack;
        }
        TridentLogger.error("Invalid badge {}", this.badge);
        return ItemStack.EMPTY;
    }

    public Text getItemLore() {
        return this.getItemLore(this.getParent());
    }

    public Text getItemLore(Badge badge) {
        return this.getItemLore(this.getParent(), badge);
    }

    public Text getItemLore(NPCGym gym) {
        var difficulty = this.getDifficulty();
        return Text.of(TextHelper.START)
                .append(gym.getFacilityName())
                .append(": ")
                .append(gym.getQualifiedName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("difficulty"))
                .append(difficulty == null ? "Not Set" : this.getDifficulty().getFormattedName());
    }

    public Text getItemLore(NPCGym gym, Badge badge) {
        return Text.of(TextHelper.START)
                .append(gym.getFacilityName())
                .append(": ")
                .append(gym.getQualifiedName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("difficulty")).append(this.getDifficulty().getFormattedName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("givenBy")).append("<white>").append(badge.leaderName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("obtained")).append("<white>").append(badge.obtainedAtStr())
                .append(TextHelper.NEWLINE)
                .append(Config.format("teamUsed")).append("<white>").append(badge.teamUsed());
    }

    public String getID() {
        return this.getID(this.getParent());
    }

    public String getID(NPCGym gym) {
        var nbtKey = gym.getID();
        return gym.getID() + (nbtKey.contains("#") ? "" : "-" + this.getDifficulty().getOrdinal(false) + "#G");
    }

    public Text getVenueName() {
        return Text.empty().append("<gray>").append(this.getParent().getQualifiedName())
                .append("<gray>").append(" - ").append(this.getDifficulty().getFormattedName()).append("<gray>");
    }

    public Text getNPCName() {
        return this.npcName;
    }

    public Text getHologram() {
        return this.hologram;
    }

    public void setupNPC(Player challenger, UTrainer<?> trainer, boolean async) throws PokemonImportException {
        if (trainer == null) {
            trainer = this.getNPCEntity();
        }
        if (trainer != null) {
            this.npc = trainer.entity().getUUID();
        }
        this.updateNPC(trainer, challenger, async);
    }

    //  1 = Success
    //  0 = In battle
    // -1 = Already dead
    public int killNPC() {
        var trainer = this.getNPCEntity();
        if (trainer != null) {
            trainer.entity().remove(Entity.RemovalReason.DISCARDED);
            return 1;
        }
        return -1;
    }

    public UTrainer<?> spawnNPC() {
        var world = this.getParent().dimension().getOrOverworld();
        return this.spawnNPC(world, this.getParent().leaderPosition(), this.getNPCName());
    }

    public UTrainer<?> spawnNPC(ServerLevel level, LocalPosition pos, Text name) {
        var displayName = this.hologram.isEmpty() ? name.compile() : this.getHologram().compile();
        var trainer = Mods.pokemon().spawnTrainer(level, pos.add(0, 1, 0), pos.yRot(), displayName);
        var data = EntityUtils.persistentData(trainer.entity());
        data.putString(GymData.GYM_ID, this.getID());
        data.putBoolean(GymData.IS_GYM_NPC, true);
        if (!this.skin.isBlank()) {
            trainer.setSkin(this.skin);
        }
        this.setNpc(trainer.entity().getUUID());
        this.getParent().save();
        return trainer;
    }

    public void updateNPC(UTrainer<?> trainer, Player challenger, boolean async) throws PokemonImportException {
        if (trainer == null) {
            trainer = this.spawnNPC(this.getParent().dimension().getOrOverworld(), this.getParent().leaderPosition(), this.getNPCName());
            this.npc = trainer.entity().getUUID();
        }
        if (!this.leaders.isEmpty() && this.usePlayerTeams) {
            var randomLeader = RandomUtils.element(this.leaders);
            if (randomLeader.getTeam().valid()) {
                randomLeader.getTeam().apply(trainer, this);
            } else {
                this.team.apply(trainer, this);
            }
        } else {
            this.team.apply(trainer, this);
        }
        var data = EntityUtils.persistentData(trainer.entity());
        data.putString(GymData.GYM_ID, this.getID());
        data.putBoolean(GymData.IS_GYM_NPC, true);
        if (!this.skin.isBlank()) {
            trainer.setSkin(this.skin);
        }
        this.getParent().save();
    }

    public TrainerSettings getTrainerSettings() {
        return new TrainerSettings(this.ai.isBlank() ? null : this.ai, this.bossMode.isBlank() ? null : this.bossMode);
    }

    public boolean isNPCInBattle() {
        var trainer = this.getNPCEntity();
        return trainer != null && trainer.isInBattle();
    }

    public boolean isALeaderOnline(Player ignore) {
        for (var leader : this.leaders) {
            var player = leader.getPlayer();
            if (player != null) {
                if (ignore == null || !player.getUUID().equals(ignore.getUUID())) {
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
        var parent = this.getParent();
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
        this.getParent().save();
        return true;
    }

    public boolean removeLeader(Player player) {
        var removed = this.leaders.removeIf(leader -> leader.equals(player));
        if (removed) {
            var parent = this.getParent();
            if (parent instanceof Gym) {
                player.removeLeadership(this);
            } else if (parent instanceof GymDataE4) {
                player.removeEliteFour(this);
            } else {
                player.setChampion(null);
            }
            player.removeLeadership(this);
        }
        this.getParent().save();
        return removed;
    }

    public boolean removeLeader(int index) {
        if (index >= 0 && index < this.leaders.size()) {
            return this.leaders.remove(index) != null;
        }
        return false;
    }

    public boolean removeLeader(String name) {
        var player = PlayerHelper.getPlayer(name).getNow(null);
        if (player != null) {
            return this.removeLeader(player);
        }
        return this.leaders.removeIf(leader -> leader.equals(name));
    }

    public boolean isLeader(Player player) {
        for (var p : this.leaders) {
            if (p.uuid().equals(player.getUUID())) {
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

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(Player player) {
        return this.getLeaderPlayerObject(player.getUUID());
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(UUID uuid) {
        for (var player : this.leaders) {
            if (player.uuid().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(String name) {
        for (var player : this.leaders) {
            if (player.name().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public List<String> getStringListOfLeaderNames() {
        List<String> names = new ArrayList<>();
        for (var p : this.leaders) {
            names.add(p.name());
        }
        return names;
    }

    public UTrainer<?> getNPCEntity() {
        if (this.npc == null) {
            return null;
        }
        var e = this.getDimension().getOrOverworld().getEntity(this.npc);
        return e == null || e.isRemoved() ? null : Mods.pokemon().trainer(e);
    }

    public boolean canRebattle() {
        return !(this.getParent() instanceof Gym) || this.allowRebattle;
    }

    public int getFee(boolean rebattle) {
        return rebattle ? this.rebattleFee : this.fee;
    }

    public int getFee(Player gp) {
        return this.getFee(gp.hasBadge(this, true));
    }

    public UUID getUUID() {
        return this.uniqueID;
    }

    public UUID difficultyID() {
        return this.difficultyID;
    }

    public void setDifficultyID(UUID difficultyID) {
        this.difficultyID = difficultyID;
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

    public boolean isRaiseToLevelCap() {
        return this.raiseToLevelCap;
    }

    public boolean isRaiseToLevelCapLeadersOnly() {
        return this.raiseToLevelCapLeadersOnly;
    }

    public boolean isPreviewTeams() {
        return this.previewTeams;
    }

    public String ai() {
        return this.ai;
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

    public boolean isUsePlayerTeams() {
        return this.usePlayerTeams;
    }

    public String bossMode() {
        return this.bossMode;
    }

    public BattleRulesAG battleRulesPlayer() {
        return this.battleRulesPlayer;
    }

    public void setBattleRulesPlayer(BattleRulesAG battleRulesPlayer) {
        this.battleRulesPlayer = battleRulesPlayer;
    }

    public BattleRulesAG battleRulesNPC() {
        return this.battleRulesNPC;
    }

    public void setBattleRulesNPC(BattleRulesAG battleRulesNPC) {
        this.battleRulesNPC = battleRulesNPC;
    }

    public boolean isEnforceTyping() {
        return this.enforceTyping;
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

    public List<RewardCommand> challengeCommandsPlayer() {
        return this.challengeCommandsPlayer;
    }

    public List<RewardCommand> challengeCommandsNPC() {
        return this.challengeCommandsNPC;
    }

    public List<RewardCommand> startCommandsPlayer() {
        return this.startCommandsPlayer;
    }

    public List<RewardCommand> startCommandsNPC() {
        return this.startCommandsNPC;
    }

    public List<RewardCommand> playerWinCommandsPlayer() {
        return this.playerWinCommandsPlayer;
    }

    public List<RewardCommand> playerWinCommandsNPC() {
        return this.playerWinCommandsNPC;
    }

    public List<RewardCommand> playerLoseCommandsPlayer() {
        return this.playerLoseCommandsPlayer;
    }

    public List<RewardCommand> playerLoseCommandsNPC() {
        return this.playerLoseCommandsNPC;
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

    public boolean isMeetRequirementsToWarp() {
        return this.meetRequirementsToWarp;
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

    public String battleGimmick() {
        return this.battleGimmick;
    }

    public boolean isMaxPP() {
        return this.maxPP;
    }

    public GymStats stats() {
        return this.stats;
    }

    public Gym gym() {
        return this.gym;
    }
}
