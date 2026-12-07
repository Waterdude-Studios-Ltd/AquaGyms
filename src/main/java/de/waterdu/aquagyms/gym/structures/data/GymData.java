package de.waterdu.aquagyms.gym.structures.data;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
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
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.LevelHelper;
import de.waterdu.aquagyms.helper.ModItems;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.RandomHelper;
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
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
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
    public String ai = ModItems.isPixelmon() ? "advanced" : "5";
    public Team team = new Team();
    public boolean copyBaseTeam = false;
    public boolean usePlayerTeams = false;
    public String bossMode = "";
    public BattleRulesAG battleRulesPlayer = new BattleRulesAG();
    public BattleRulesAG battleRulesNPC = new BattleRulesAG();
    public boolean enforceTyping = true;
    public int cooldown = 43200000;
    public ConfigurableItemStack badge = ModItems.pick("pixelmon:thunder_badge", null, "minecraft:gold_nugget");
    public Text badgeName = Text.of("&eThunder Badge");
    public int displayIndex = 0;
    public List<String> requirements = Lists.newArrayList();
    public int fee = 0;
    public int rebattleFee = 0;
    public boolean giveFeeToLeader = false;
    public List<RewardCommand> challengeCommandsPlayer = Lists.newArrayList();
    public List<RewardCommand> challengeCommandsNPC = Lists.newArrayList();
    public List<RewardCommand> startCommandsPlayer = Lists.newArrayList();
    public List<RewardCommand> startCommandsNPC = Lists.newArrayList();
    public List<RewardCommand> playerWinCommandsPlayer = Lists.newArrayList();
    public List<RewardCommand> playerWinCommandsNPC = Lists.newArrayList();
    public List<RewardCommand> playerLoseCommandsPlayer = Lists.newArrayList();
    public List<RewardCommand> playerLoseCommandsNPC = Lists.newArrayList();
    public List<de.waterdu.aquagyms.gym.structures.data.Player> leaders = Lists.newArrayList();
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
            TextHelper.NEWLINE + "Rule 2: " + ChatFormatting.ITALIC + "You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 3: Someone yells 'Forfeit!', Struggles, blacks out, the fight is over");
    public boolean allowRebattle = false;
    public String battleGimmick = "";
    public boolean maxPP = true;
    private GymStats stats = new GymStats();

    public transient Gym gym = null;
    public transient GymDataE4 e4 = null;
    public transient GymDataChampion champion = null;

    public GymData(Difficulty difficultyID, NPCGym parent) {
        this.difficultyID = difficultyID.getUuid();
        if (parent instanceof Gym) {
            this.gym = (Gym)parent;
        } else if (parent instanceof GymDataE4) {
            this.e4 = (GymDataE4)parent;
        } else if (parent instanceof GymDataChampion) {
            this.champion = (GymDataChampion) parent;
        }
        this.playerWinCommandsPlayer.add(new RewardCommand("give @p " + ModItems.namespace() + ":rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
    }

    public GymData(Difficulty difficultyID) {
        this.difficultyID = difficultyID.getUuid();
        this.playerWinCommandsPlayer.add(new RewardCommand("give @p " + ModItems.namespace() + ":rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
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
        this.requirements = Lists.newArrayList(data.requirements);
        this.fee = data.fee;
        this.rebattleFee = data.rebattleFee;
        this.giveFeeToLeader = data.giveFeeToLeader;
        this.challengeCommandsPlayer = Lists.newArrayList();
        for (RewardCommand rc : data.challengeCommandsPlayer) {
            this.challengeCommandsPlayer.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.challengeCommandsNPC) {
            this.challengeCommandsNPC.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.startCommandsPlayer) {
            this.startCommandsPlayer.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.startCommandsNPC) {
            this.startCommandsNPC.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.playerWinCommandsPlayer) {
            this.playerWinCommandsPlayer.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.playerWinCommandsNPC) {
            this.playerWinCommandsNPC.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.playerLoseCommandsPlayer) {
            this.playerLoseCommandsPlayer.add(new RewardCommand(rc));
        }
        for (RewardCommand rc : data.playerLoseCommandsNPC) {
            this.playerLoseCommandsNPC.add(new RewardCommand(rc));
        }
        this.leaders = Lists.newArrayList();
        this.lastFought = Sets.newHashSet();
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

    public Button getButton(int index) {
        Difficulty difficulty = this.getDifficulty();
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        return Button.builder()
                .name(this.getVenueName())
                .lore(r + "Difficulty: " + ChatFormatting.WHITE + difficulty.getFormattedName())
                .item(this.generateBadge())
                .index(index)
                .build();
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

        for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
            for (GymData gymData : gym.getGymData()) {
                if (this.getUUID().equals(gymData.getUUID())) {
                    this.gym = gym;
                    return this.gym;
                }
            }
        }
        for (EliteFour eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            for (GymDataE4 e4Data : eliteFour.getEliteFourData()) {
                if (this.getUUID().equals(e4Data.getData().getUUID())) {
                    this.e4 = e4Data;
                    return this.e4;
                }
            }
            for (GymDataChampion championData : eliteFour.getChampionData()) {
                if (this.getUUID().equals(championData.getData().getUUID())) {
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
        NPCGym parent = this.getParent();
        if (parent instanceof GymDataE4) {
            return ((GymDataE4) parent).getEliteFour();
        } else if (parent instanceof GymDataChampion) {
            return ((GymDataChampion) parent).getEliteFour();
        } else {
            return null;
        }
    }

    public ConfigurableLevel getDimension() {
        return this.getParent().getDimension();
    }

    public void addRequirement(GymData data) {
        this.requirements.add(data.getID());
    }

    public void removeRequirement(GymData data) {
        this.requirements.removeIf(id -> id.equals(data.getID()));
    }

    public boolean hasRequirements(Player gp) {
        for (Iterator<String> iterator = this.requirements.iterator(); iterator.hasNext();) {
            String requirement = iterator.next();
            GymData rq = Gyms.getData(requirement);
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
        for (Iterator<LastFought> iterator = this.lastFought.iterator(); iterator.hasNext();) {
            LastFought lf = iterator.next();
            if (!lf.expired(this)) {
                if (lf.getPlayer().equals(uuid)) {
                    this.getParent().save();
                    return (lf.getTime() + this.cooldown) - System.currentTimeMillis();
                }
            } else {
                iterator.remove();
            }
        }
        this.getParent().save();
        return -1;
    }

    public void clearCooldown(UUID uuid) {
        this.lastFought.removeIf(lf -> lf.getPlayer().equals(uuid));
    }

    public String getRequirementsLore(boolean start) {
        return this.getRequirementsLore(start, false);
    }

    public String getRequirementsLore(boolean start, boolean trim) {
        StringBuilder builder = new StringBuilder();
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
            boolean first = true;
            for (Iterator<String> iterator = this.requirements.iterator(); iterator.hasNext();) {
                String requirement = iterator.next();
                GymData data = Gyms.getData(requirement);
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
        Settings config = Config.settings();
        NPCGym parent = this.getParent();
        if (parent instanceof Gym) {
            for (Difficulty difficulty : config.getDifficulties()) {
                if (this.difficultyID == null) {
                    this.difficultyID = config.getDifficulties().get(this.difficulty).getUuid();
                }
                if (difficulty.getUuid().equals(this.difficultyID)) {
                    return difficulty;
                }
            }
        } else {
            for (Difficulty difficulty : config.getE4Difficulties()) {
                if (this.difficultyID == null) {
                    this.difficultyID = config.getE4Difficulties().get(this.difficulty).getUuid();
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
        Item item = this.badge.stack().getItem();
        if (item != null) {
            ItemStack stack = new ItemStack(item);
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
        Difficulty difficulty = this.getDifficulty();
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
                .append(Config.format("givenBy")).append(ChatFormatting.WHITE).append(badge.getLeaderName())
                .append(TextHelper.NEWLINE)
                .append(Config.format("obtained")).append(ChatFormatting.WHITE).append(badge.getObtainedAtStr())
                .append(TextHelper.NEWLINE)
                .append(Config.format("teamUsed")).append(ChatFormatting.WHITE).append(badge.getTeamUsed());
    }

    public String getID() {
        return this.getID(this.getParent());
    }

    public String getID(NPCGym gym) {
        String nbtKey = gym.getID();
        return gym.getID() + (nbtKey.contains("#") ? "" : "-" + this.getDifficulty().getOrdinal(false) + "#G");
    }

    public Text getVenueName() {
        return Text.empty().append(ChatFormatting.GRAY).append(this.getParent().getQualifiedName())
                .append(ChatFormatting.GRAY).append(" - ").append(this.getDifficulty().getFormattedName()).append(ChatFormatting.GRAY);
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
        UTrainer<?> trainer = this.getNPCEntity();
        if (trainer != null) {
            trainer.entity().remove(Entity.RemovalReason.DISCARDED);
            return 1;
        }
        return -1;
    }

    public UTrainer<?> spawnNPC() {
        ServerLevel world = LevelHelper.getWorldOrOverworld(this.getParent().getDimension());
        return this.spawnNPC(world, this.getParent().getLeaderPosition(), this.getNPCName());
    }

    public UTrainer<?> spawnNPC(ServerLevel level, Position pos, Text name) {
        var displayName = this.hologram.isEmpty() ? name.compile() : this.getHologram().compile();
        var trainer = Mods.pokemon().spawnTrainer(level, new Vec3(pos.getX(), pos.getY() + 1, pos.getZ()), pos.getYaw(), displayName);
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
            trainer = this.spawnNPC(LevelHelper.getWorldOrOverworld(this.getParent().getDimension()), this.getParent().getLeaderPosition(), this.getNPCName());
            this.npc = trainer.entity().getUUID();
        }
        if (!this.leaders.isEmpty() && this.usePlayerTeams) {
            de.waterdu.aquagyms.gym.structures.data.Player randomLeader = RandomHelper.getRandomElementFromCollection(this.leaders);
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
        UTrainer<?> trainer = this.getNPCEntity();
        return trainer != null && trainer.isInBattle();
    }

    public boolean isALeaderOnline(Player ignore) {
        for (de.waterdu.aquagyms.gym.structures.data.Player leader : this.leaders) {
            ServerPlayer player = leader.getPlayer();
            if (player != null) {
                if (ignore == null || !player.getUUID().equals(ignore.getUUID())) {
                    Player gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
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
        NPCGym parent = this.getParent();
        if (parent instanceof Gym) {
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.addLeadership(this);
        } else if (parent instanceof GymDataE4) {
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.addEliteFour(this);
        } else {
            for (de.waterdu.aquagyms.gym.structures.data.Player champion : this.leaders) {
                Player data = AquaGyms.CONFIG.get(Player.class, champion.getUuid()).getNow(null);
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
        boolean removed = this.leaders.removeIf(leader -> leader.equals(player));
        if (removed) {
            NPCGym parent = this.getParent();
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
        Player player = PlayerHelper.getPlayer(name).getNow(null);
        if (player != null) {
            return this.removeLeader(player);
        }
        return this.leaders.removeIf(leader -> leader.equals(name));
    }

    public boolean isLeader(Player player) {
        for (de.waterdu.aquagyms.gym.structures.data.Player p : this.leaders) {
            if (p.getUuid().equals(player.getUUID())) {
                return true;
            }
        }
        return false;
    }

    public boolean isLeader(UUID uuid) {
        for (de.waterdu.aquagyms.gym.structures.data.Player p : this.leaders) {
            if (p.getUuid().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(Player player) {
        return this.getLeaderPlayerObject(player.getUUID());
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(UUID uuid) {
        for (de.waterdu.aquagyms.gym.structures.data.Player player : this.leaders) {
            if (player.getUuid().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(String name) {
        for (de.waterdu.aquagyms.gym.structures.data.Player player : this.leaders) {
            if (player.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public List<String> getStringListOfLeaderNames() {
        List<String> names = Lists.newArrayList();
        for (de.waterdu.aquagyms.gym.structures.data.Player p : this.leaders) {
            names.add(p.getName());
        }
        return names;
    }

    public UTrainer<?> getNPCEntity() {
        if (this.npc == null) {
            return null;
        }
        Entity e = LevelHelper.getWorldOrOverworld(this.getDimension()).getEntity(this.npc);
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
}
