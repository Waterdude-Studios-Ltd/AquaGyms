package de.waterdu.aquagyms.gym.structures.data;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.pixelmonmod.pixelmon.api.battles.BattleAIMode;
import com.pixelmonmod.pixelmon.api.battles.BattleType;
import com.pixelmonmod.pixelmon.api.pokemon.boss.BossTierRegistry;
import com.pixelmonmod.pixelmon.api.pokemon.boss.BossTiers;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import com.pixelmonmod.pixelmon.entities.npcs.registry.NPCRegistryTrainers;
import com.pixelmonmod.pixelmon.enums.EnumEncounterMode;
import com.pixelmonmod.pixelmon.enums.EnumMegaItemsUnlocked;
import com.pixelmonmod.pixelmon.enums.EnumOldGenMode;
import com.pixelmonmod.pixelmon.enums.EnumTrainerAI;
import com.pixelmonmod.pixelmon.quests.QuestProgress;
import com.pixelmonmod.pixelmon.quests.QuestRegistry;
import com.pixelmonmod.pixelmon.quests.quest.Quest;
import de.waterdu.aquagyms.AquaGyms;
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
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.RandomHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.item.ItemUtils;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import de.waterdu.atlantis.util.level.LazyLevel;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
public class GymData {

    public static final String GYM_CHALLENGER = "GymChallenger";
    public static final String GYM_ID = "GymID";
    public static final String IS_GYM_NPC = "IsGymNPC";
    public static final String GYM_TEMP_POKEMON = "GymTempPokemon";

    public UUID uniqueID = UUID.randomUUID();
    public int difficulty;
    public UUID difficultyID;
    public int minLevel = 0;
    public int levelCap = 50;
    public int teamSize = 6;
    public BattleType battleType = BattleType.SINGLE;
    public boolean raiseToLevelCap = true;
    public boolean raiseToLevelCapLeadersOnly = false;
    public boolean previewTeams = true;
    public BattleAIMode ai = BattleAIMode.ADVANCED;
    public Team team = new Team();
    public boolean copyBaseTeam = false;
    public boolean usePlayerTeams = false;
    public String bossMode = BossTiers.NOT_BOSS;
    public BattleRulesAG battleRulesPlayer = new BattleRulesAG();
    public BattleRulesAG battleRulesNPC = new BattleRulesAG();
    public boolean enforceTyping = true;
    public int cooldown = 43200000;
    public ParsedItemStack badge = ParsedItemStack.of("pixelmon:thunder_badge");
    public Text badgeName = Text.of("&eThunder Badge");
    public int displayIndex = 0;
    public List<String> requirements = Lists.newArrayList();
    public List<String> questRequirements = Lists.newArrayList();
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
    public String texture = "Isi";
    public int textureIndex = 5;
    public Text ruleString = Text.of(TextHelper.START + "Rule 1: You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 2: " + ChatFormatting.ITALIC + "You do not talk about AquaGyms" +
            TextHelper.NEWLINE + "Rule 3: Someone yells 'Forfeit!', Struggles, blacks out, the fight is over");
    public boolean allowRebattle = false;
    public EnumOldGenMode battleGimmick = EnumOldGenMode.World;
    public boolean maxPP = true;
    private GymStats stats = new GymStats();

    public transient Gym gym = null;
    public transient GymDataE4 e4 = null;
    public transient GymDataChampion champion = null;

    public GymData(Difficulty difficultyID, NPCGym parent) {
        this.difficultyID = difficultyID.getUuid();
        if(parent instanceof Gym) {
            this.gym = (Gym)parent;
        } else if(parent instanceof GymDataE4) {
            this.e4 = (GymDataE4)parent;
        } else if(parent instanceof GymDataChampion) {
            this.champion = (GymDataChampion) parent;
        }
        this.playerWinCommandsPlayer.add(new RewardCommand("give @p pixelmon:rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
    }

    public GymData(Difficulty difficultyID) {
        this.difficultyID = difficultyID.getUuid();
        this.playerWinCommandsPlayer.add(new RewardCommand("give @p pixelmon:rare_candy 5", "You have won 5 Rare Candy!", "5x Rare Candy"));
    }

    public GymData(GymData data) {
        this.uniqueID = UUID.randomUUID();
        this.difficulty = data.difficulty;
        this.difficultyID = data.difficultyID;
        this.minLevel = data.minLevel;
        this.levelCap = data.levelCap;
        this.teamSize = data.teamSize;
        this.battleType = data.battleType;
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
        this.badge = ParsedItemStack.of(data.badge.originalString());
        this.badgeName = data.badgeName.copy();
        this.displayIndex = data.displayIndex;
        this.requirements = Lists.newArrayList(data.requirements);
        this.questRequirements = Lists.newArrayList(data.questRequirements);
        this.fee = data.fee;
        this.rebattleFee = data.rebattleFee;
        this.giveFeeToLeader = data.giveFeeToLeader;
        this.challengeCommandsPlayer = Lists.newArrayList();
        for(RewardCommand rc : data.challengeCommandsPlayer) {
            this.challengeCommandsPlayer.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.challengeCommandsNPC) {
            this.challengeCommandsNPC.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.startCommandsPlayer) {
            this.startCommandsPlayer.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.startCommandsNPC) {
            this.startCommandsNPC.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.playerWinCommandsPlayer) {
            this.playerWinCommandsPlayer.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.playerWinCommandsNPC) {
            this.playerWinCommandsNPC.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.playerLoseCommandsPlayer) {
            this.playerLoseCommandsPlayer.add(new RewardCommand(rc));
        }
        for(RewardCommand rc : data.playerLoseCommandsNPC) {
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
        this.texture = data.texture;
        this.textureIndex = data.textureIndex;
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
        String lore = r + "Difficulty: " + ChatFormatting.WHITE + difficulty.getFormattedName();
        return Button.of(this.getVenueName(), lore, this.generateBadge(), index).build();
    }

    public Text getBadgeName() {
        return this.getBadgeNameFormatted();
    }

    public NPCGym getParent() {
        if(this.gym != null) {
            return this.gym;
        }
        if(this.e4 != null) {
            return this.e4;
        }
        if(this.champion != null) {
            return this.champion;
        }

        for (Gym gym : AquaGyms.CONFIG.getAll(Gym.class)) {
            for (GymData gymData : gym.getGymData()) {
                if (this.getUUID().equals(gymData.getUUID())) {
                    this.gym = gym;
                    return this.gym;
                }
            }
        }
        for(EliteFour eliteFour : AquaGyms.CONFIG.getAll(EliteFour.class)) {
            for(GymDataE4 e4Data : eliteFour.getEliteFourData()) {
                if(this.getUUID().equals(e4Data.getData().getUUID())) {
                    this.e4 = e4Data;
                    return this.e4;
                }
            }
            for(GymDataChampion championData : eliteFour.getChampionData()) {
                if(this.getUUID().equals(championData.getData().getUUID())) {
                    this.champion = championData;
                    return this.champion;
                }
            }
        }

        if(this.gym != null || this.e4 != null || this.champion != null) {
            return this.getParent();
        }

        return null;
    }

    public EliteFour getEliteFourIfPresent() {
        NPCGym parent = this.getParent();
        if(parent instanceof GymDataE4) {
            return ((GymDataE4) parent).getEliteFour();
        } else if(parent instanceof GymDataChampion) {
            return ((GymDataChampion) parent).getEliteFour();
        } else {
            return null;
        }
    }

    public LazyLevel getDimension() {
        return this.getParent().getDimension();
    }

    public void addRequirement(GymData data) {
        this.requirements.add(data.getID());
    }

    public void removeRequirement(GymData data) {
        this.requirements.removeIf(id -> id.equals(data.getID()));
    }

    public void addQuestRequirement(Quest quest) {
        this.questRequirements.add(quest.getIdentityName());
    }

    public void removeQuestRequirement(Quest quest) {
        this.questRequirements.removeIf(id -> id.equalsIgnoreCase(quest.getIdentityName()));
    }

    public boolean hasRequirements(Player gp) {
        for(Iterator<String> iterator = this.requirements.iterator(); iterator.hasNext();) {
            String requirement = iterator.next();
            GymData rq = Gyms.getData(requirement);
            if(rq == null) {
                iterator.remove();
                continue;
            }
            if(!gp.hasBadge(rq, true)) {
                return false;
            }
        }
        return true;
    }

    public boolean hasQuestRequirements(Player gp) {
        ServerPlayer player = gp.getPlayerEntity();
        if(player == null) {
            return false;
        }
        PlayerPartyStorage pps = StorageProxy.getParty(player);
        for(Iterator<String> iterator = this.questRequirements.iterator(); iterator.hasNext();) {
            String requirement = iterator.next();
            QuestProgress quest = pps.getQuestData().getProgressForQuest(requirement);
            if(quest == null) {
                iterator.remove();
                continue;
            }
            if(!quest.isComplete()) {
                return false;
            }
        }
        return true;
    }

    public void setOnCooldown(Player player) {
        if(this.cooldown > 0) {
            this.lastFought.add(new LastFought(player));
            this.getParent().save();
        }
    }

    public long isOnCooldown(UUID uuid) {
        for(Iterator<LastFought> iterator = this.lastFought.iterator(); iterator.hasNext();) {
            LastFought lf = iterator.next();
            if(!lf.expired(this)) {
                if(lf.getPlayer().equals(uuid)) {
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
        if(!trim) {
            builder.append(start ? TextHelper.START : TextHelper.NEWLINE);
            builder.append(Config.format("badgeRequirements"));
        } else {
            builder.append(TextHelper.START);
        }
        if(this.requirements.isEmpty()) {
            if(!trim) {
                builder.append(TextHelper.NEWLINE);
                builder.append(TextHelper.NEWLINE);
            }
            builder.append(Config.format("none"));
        } else {
            boolean first = true;
            for(Iterator<String> iterator = this.requirements.iterator(); iterator.hasNext();) {
                String requirement = iterator.next();
                GymData data = Gyms.getData(requirement);
                if (data != null) {
                    if(!trim || !first) {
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

    public String getQuestRequirementsLore(boolean start) {
        return this.getQuestRequirementsLore(start, false);
    }

    public String getQuestRequirementsLore(boolean start, boolean trim) {
        StringBuilder builder = new StringBuilder();
        if(!trim) {
            builder.append(start ? TextHelper.START : TextHelper.NEWLINE);
            builder.append(Config.format("questRequirements"));
        } else {
            builder.append(TextHelper.START);
        }
        if(this.questRequirements.isEmpty()) {
            if(!trim) {
                builder.append(TextHelper.NEWLINE);
            }
            builder.append(Config.format("none"));
        } else {
            if(!trim) {
                builder.append(TextHelper.NEWLINE);
            }
            boolean first = true;
            for(Iterator<String> iterator = this.questRequirements.iterator(); iterator.hasNext();) {
                String requirement = iterator.next();
                Quest quest = QuestRegistry.getInstance().getQuest(requirement);
                if (quest != null) {
                    if(!trim || !first) {
                        builder.append(TextHelper.NEWLINE);
                    }
                    first = false;
                    String key = quest.getUnlocalizedString("name");
                    builder.append(Component.translatable(key).getString());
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
        if(parent instanceof Gym) {
            for (Difficulty difficulty : config.getDifficulties()) {
                if(this.difficultyID == null) {
                    this.difficultyID = config.getDifficulties().get(this.difficulty).getUuid();
                }
                if (difficulty.getUuid().equals(this.difficultyID)) {
                    return difficulty;
                }
            }
        } else {
            for (Difficulty difficulty : config.getE4Difficulties()) {
                if(this.difficultyID == null) {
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
        if(item != null) {
            ItemStack stack = new ItemStack(item);
            ItemUtils.setDisplayName(stack, this.getBadgeNameFormatted());
            ItemUtils.setDisplayLore(stack, this.getItemLore(gym).split("\n"));
            return stack;
        }
        AquaGyms.LOG.error("Invalid badge {}", this.badge);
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

    public void setupNPC(Player challenger, NPCTrainer trainer, boolean async) throws PokemonImportException {
        if(trainer == null) {
            trainer = this.getNPCEntity();
        }
        if(trainer != null) {
            this.npc = trainer.getUUID();
        } else {
            this.npc = this.spawnNPC(async).getUUID();
        }
        this.updateNPC(trainer, challenger, async);
    }

    //  1 = Success
    //  0 = In battle
    // -1 = Already dead
    public int killNPC() {
        NPCTrainer trainer = this.getNPCEntity();
        if(trainer != null) {
            trainer.getPersistentData().putBoolean("Unloaded", true);
            trainer.remove(Entity.RemovalReason.DISCARDED);
            return 1;
        }
        return -1;
    }

    public NPCTrainer spawnNPC(boolean async) {
        ServerLevel world = LevelHelper.getWorldOrOverworld(this.getParent().getDimension());
        world.getBlockState(this.getParent().getLeaderPosition().getBlockPos());
        return this.spawnNPC(world, this.getParent().getLeaderPosition(), this.getNPCName(), async);
    }

    public NPCTrainer spawnNPC(ServerLevel w, Position pos, Text name, boolean async) {
        NPCTrainer trainer = new NPCTrainer(w);
        trainer.init(NPCRegistryTrainers.Steve);
        trainer.greeting = this.greeting.get();
        trainer.winMessage = this.winMessage.get();
        trainer.loseMessage = this.loseMessage.get();
        trainer.winMoney = 0;
        trainer.setAIMode(EnumTrainerAI.StandStill);
        trainer.setPersistenceRequired();
        trainer.initAI();
        trainer.absMoveTo(pos.getX(), pos.getY() + 1, pos.getZ());
        trainer.setName(name.get());
        if(!this.hologram.isEmpty()) {
            trainer.setCustomName(this.getHologram().compile());
            trainer.setCustomNameVisible(true);
        } else {
            trainer.setCustomName(name.compile());
        }
        trainer.setEncounterMode(EnumEncounterMode.Unlimited);
        trainer.getPersistentData().putString(GymData.GYM_ID, this.getID());
        trainer.getPersistentData().putBoolean(GymData.IS_GYM_NPC, true);
        trainer.setBossTier(BossTierRegistry.getBossTierOrNotBoss(this.bossMode));
        trainer.setTextureIndex(this.textureIndex);
        trainer.setCustomSteveTexture(this.texture);
        trainer.setOldGenMode(this.battleGimmick);
        trainer.battleRules = this.getBattleRulesNPC().getPixelmonBattleRulesObject(this);
        if(this.battleGimmick == EnumOldGenMode.Dynamax) {
            trainer.setMegaItem(EnumMegaItemsUnlocked.Dynamax);
        } else if(this.battleGimmick == EnumOldGenMode.Mega) {
            trainer.setMegaItem(EnumMegaItemsUnlocked.Mega);
        } else {
            trainer.setMegaItem(EnumMegaItemsUnlocked.Both);
        }
        Runnable spawn = () -> {
            trainer.absMoveTo(pos.getX(), pos.getY() + 1, pos.getZ());
            w.addFreshEntity(trainer);
            trainer.absMoveTo(pos.getX(), pos.getY() + 1, pos.getZ());
        };
        if(async) {
            Concurrency.mainThread(spawn);
        } else {
            spawn.run();
        }
        this.setNpc(trainer.getUUID());
        this.getParent().save();
        return trainer;
    }

    public void updateNPC(NPCTrainer trainer, Player challenger, boolean async) throws PokemonImportException {
        if(trainer == null) {
            trainer = this.spawnNPC(LevelHelper.getWorldOrOverworld(this.getParent().getDimension()), this.getParent().getLeaderPosition(), this.getNPCName(), async);
            this.npc = trainer.getUUID();
        }
        trainer.setPokemonLevel(this.levelCap);
        trainer.setBattleAIMode(this.ai);
        trainer.battleRules = this.battleRulesNPC.getPixelmonBattleRulesObject(this);
        if(!this.leaders.isEmpty() && this.usePlayerTeams) {
            de.waterdu.aquagyms.gym.structures.data.Player randomLeader = RandomHelper.getRandomElementFromCollection(this.leaders);
            if(randomLeader.getTeam().valid()) {
                randomLeader.getTeam().apply(trainer, this);
            } else {
                this.team.apply(trainer, this);
            }
        } else {
            this.team.apply(trainer, this);
        }
        if(challenger != null) {
            trainer.getPersistentData().putUUID(GymData.GYM_CHALLENGER, challenger.getUUID());
        }
        trainer.getPersistentData().putString(GymData.GYM_ID, this.getID());
        trainer.getPersistentData().putBoolean(GymData.IS_GYM_NPC, true);
        trainer.greeting = this.greeting.get();
        trainer.winMessage = this.winMessage.get();
        trainer.loseMessage = this.loseMessage.get();
        trainer.usingDefaultName = false;
        trainer.usingDefaultGreeting = false;
        trainer.usingDefaultWin = false;
        trainer.usingDefaultLose = false;
        trainer.setEncounterMode(EnumEncounterMode.Unlimited);
        trainer.setBossTier(BossTierRegistry.getBossTierOrNotBoss(this.bossMode));
        trainer.setTextureIndex(this.textureIndex);
        trainer.setCustomSteveTexture(this.texture);
        trainer.setOldGenMode(this.battleGimmick);
        if(this.battleGimmick == EnumOldGenMode.Dynamax) {
            trainer.setMegaItem(EnumMegaItemsUnlocked.Dynamax);
        } else if(this.battleGimmick == EnumOldGenMode.Mega) {
            trainer.setMegaItem(EnumMegaItemsUnlocked.Mega);
        } else {
            trainer.setMegaItem(EnumMegaItemsUnlocked.Both);
        }
        if(!trainer.isAddedToWorld() && trainer.level() != null) {
            trainer.level().addFreshEntity(trainer);
        }
        this.getParent().save();
    }

    public boolean isNPCInBattle() {
        NPCTrainer trainer = this.getNPCEntity();
        if(trainer != null) {
            if(trainer.battleController != null) {
                return true;
            }
        }
        return false;
    }

    public boolean isALeaderOnline(Player ignore) {
        for(de.waterdu.aquagyms.gym.structures.data.Player leader : this.leaders) {
            ServerPlayer player = leader.getPlayer();
            if(player != null) {
                if(ignore == null || !player.getUUID().equals(ignore.getUUID())) {
                    Player gp = AquaGyms.CONFIG.getFor(Player.class, player.getUUID()).getNow(null);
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
        if(this.leaders.contains(player)) {
            return false;
        }
        NPCGym parent = this.getParent();
        if(parent instanceof Gym) {
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.addLeadership(this);
        } else if(parent instanceof GymDataE4) {
            this.leaders.add(new de.waterdu.aquagyms.gym.structures.data.Player(player, this));
            player.addEliteFour(this);
        } else {
            for(de.waterdu.aquagyms.gym.structures.data.Player champion : this.leaders) {
                Player data = AquaGyms.CONFIG.getFor(Player.class, champion.getUuid()).getNow(null);
                if(data != null) {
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
        if(removed) {
            NPCGym parent = this.getParent();
            if(parent instanceof Gym) {
                player.removeLeadership(this);
            } else if(parent instanceof GymDataE4) {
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
        if(index >= 0 && index < this.leaders.size()) {
            return this.leaders.remove(index) != null;
        }
        return false;
    }

    public boolean removeLeader(String name) {
        Player player = PlayerHelper.getPlayer(name).getNow(null);
        if(player != null) {
            return this.removeLeader(player);
        }
        return this.leaders.removeIf(leader -> leader.equals(name));
    }

    public boolean isLeader(Player player) {
        for(de.waterdu.aquagyms.gym.structures.data.Player p : this.leaders) {
            if(p.getUuid().equals(player.getUUID())) {
                return true;
            }
        }
        return false;
    }

    public boolean isLeader(UUID uuid) {
        for(de.waterdu.aquagyms.gym.structures.data.Player p : this.leaders) {
            if(p.getUuid().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(Player player) {
        return this.getLeaderPlayerObject(player.getUUID());
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(UUID uuid) {
        for(de.waterdu.aquagyms.gym.structures.data.Player player : this.leaders) {
            if(player.getUuid().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    public de.waterdu.aquagyms.gym.structures.data.Player getLeaderPlayerObject(String name) {
        for(de.waterdu.aquagyms.gym.structures.data.Player player : this.leaders) {
            if(player.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    }

    public List<String> getStringListOfLeaderNames() {
        List<String> names = Lists.newArrayList();
        for(de.waterdu.aquagyms.gym.structures.data.Player p : this.leaders) {
            names.add(p.getName());
        }
        return names;
    }

    public NPCTrainer getNPCEntity() {
        Entity e = LevelHelper.getWorldOrOverworld(this.getDimension()).getEntity(this.npc);
        return (NPCTrainer) e;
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
