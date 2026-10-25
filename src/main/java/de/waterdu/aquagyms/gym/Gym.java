package de.waterdu.aquagyms.gym;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Element;
import com.pixelmonmod.pixelmon.api.pokemon.export.exception.PokemonImportException;
import com.pixelmonmod.pixelmon.battles.BattleRegistry;
import com.pixelmonmod.pixelmon.battles.controller.BattleController;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.RandomHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.file.auto.AtlantisConfig;
import de.waterdu.atlantis.file.datatypes.Data;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.level.LazyLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AtlantisConfig(modID = AquaGyms.MODID, path = "gyms")
public class Gym implements NPCGym, Data {

    public static final String PERMANENT_NPC_ID = "PermanentNPCGymId";

    public UUID id = UUID.randomUUID();
    public Text name;
    public Text scoreboardName = Text.empty();
    public ChatFormatting colour = ChatFormatting.AQUA;
    public List<Element> types = Lists.newArrayList();
    public int category;
    public UUID categoryID;
    public int weight = 0;
    public Position leaderPosition;
    public Position challengerPosition;
    public LazyLevel dimension;
    public Position warpPosition = null;
    public List<Position> spectatorPositions = Lists.newArrayList();
    public List<Integer> allowedDifficulties = Lists.newArrayList();
    public List<UUID> allowedDifficultyIDs = Lists.newArrayList();
    public boolean permanentNPCs = false;
    public boolean useLeaderNPCs = true;
    public boolean virtualPokemon = true;

    public List<GymData> gymData = Lists.newArrayList();

    public Gym(String name, Element mainType) {
        this();
        this.name = Text.of(name);
        this.types.add(mainType);
        this.categoryID = Config.settings().getFirstCategory().getUuid();
    }

    public Gym(String name, Element mainType, ServerPlayer player) {
        this(name, mainType);
        this.leaderPosition = new Position(player.blockPosition(), player.getYRot(), player.getXRot());
        this.challengerPosition = new Position(player.blockPosition().offset(5, 0, 5), player.getYRot(), player.getXRot());
        this.dimension = LazyLevel.of(player.serverLevel());
        for(Difficulty difficulty : Config.settings().getDifficulties()) {
            this.allowedDifficultyIDs.add(difficulty.getUuid());
            GymData gymData = new GymData(difficulty, this);
            this.gymData.add(gymData);
        }
    }

    public Gym(String name) {
        this.name = Text.of(name);
        this.categoryID = Config.settings().getFirstCategory().getUuid();
        for(Difficulty difficulty : Config.settings().getDifficulties()) {
            this.allowedDifficultyIDs.add(difficulty.getUuid());
            GymData gymData = new GymData(difficulty, this);
            this.gymData.add(gymData);
            break;
        }
    }

    public Gym(Gym gym) {
        this.id = UUID.randomUUID();
        this.name = gym.name.copy().prepend("Copy of ");
        this.scoreboardName = gym.scoreboardName.copy();
        this.colour = gym.colour;
        this.types = Lists.newArrayList(gym.types);
        this.category = gym.category;
        this.categoryID = gym.categoryID;
        this.weight = gym.weight;
        this.leaderPosition = new Position(gym.leaderPosition);
        this.challengerPosition = new Position(gym.challengerPosition);
        this.dimension = LazyLevel.of(gym.dimension.getKey());
        this.warpPosition = gym.warpPosition == null ? null : new Position(gym.warpPosition);
        this.spectatorPositions = Lists.newArrayList();
        for(Position spectatorPosition : gym.spectatorPositions) {
            this.spectatorPositions.add(new Position(spectatorPosition));
        }
        this.allowedDifficulties = Lists.newArrayList(gym.allowedDifficulties);
        this.allowedDifficultyIDs = Lists.newArrayList(gym.allowedDifficultyIDs);
        this.permanentNPCs = gym.permanentNPCs;
        this.useLeaderNPCs = gym.useLeaderNPCs;
        this.virtualPokemon = gym.virtualPokemon;
        this.gymData = Lists.newArrayList();
        for(GymData data : gym.gymData) {
            this.gymData.add(new GymData(data));
        }
    }

    public void cleanGymData() {
        Settings config = Config.settings();
        if(this.allowedDifficultyIDs.isEmpty()) {
            for(Difficulty difficulty : config.getDifficulties()) {
                if(!this.allowedDifficultyIDs.contains(difficulty.getUuid())) {
                    this.allowedDifficultyIDs.add(difficulty.getUuid());
                }
                if(this.getData(difficulty) == null) {
                    GymData gymData = new GymData(difficulty, this);
                    this.gymData.add(gymData);
                }
            }
        }
        this.gymData.removeIf(data -> !this.allowedDifficultyIDs.contains(data.difficultyID));
    }

    public Button getButton(int index) {
        Category category = this.getCategoryObject();
        String yes = Config.format("yes").get();
        String no = Config.format("no").get();
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        String lore = r + Config.format("typesWord") + ": " + this.getTypeString() + "\n" +
                r + Config.format("categoryWord") + ": " +
                        (category == null ? Config.format("none").prepend(ChatFormatting.DARK_RED) : category.getName()) + "\n" +
                r + Config.format("weightWord") + ": " + ChatFormatting.WHITE + this.weight + "\n" +
                r + Config.format("dimensionWord") + ": " + ChatFormatting.WHITE + this.dimension + "\n" +
                r + Config.format("permanentNPCs") + ": " + ChatFormatting.WHITE + (this.permanentNPCs ? yes : no) + "\n" +
                r + Config.format("npcLeaders") + ": " + ChatFormatting.WHITE + (this.useLeaderNPCs ? yes : no) + "\n" +
                r + Config.format("virtualTeams") + ": " + ChatFormatting.WHITE + (this.virtualPokemon ? yes : no);
        return Button.of(
                this.getQualifiedName(),
                lore,
                this.getFirstData().generateBadge(),
                index
        ).build();
    }

    public boolean isOpen() {
        for(GymData data : this.gymData) {
            if(data.isALeaderOnline(null)) {
                return true;
            }
        }
        return this.hasNPCLeaders();
    }

    @Override
    public boolean hasVirtualPokemon() {
        return this.virtualPokemon;
    }

    @Override
    public boolean hasNPCLeaders() {
        return this.useLeaderNPCs || this.permanentNPCs;
    }

    @Override
    public boolean hasPermanentNPCs() {
        return this.permanentNPCs && this.allowedDifficultyIDs.size() == 1;
    }

    public void setLeaderPosition(Position position) throws PokemonImportException {
        this.leaderPosition = position;
        if(this.hasPermanentNPCs()) {
            Iterator<UUID> iterator = this.allowedDifficultyIDs.iterator();
            GymData data = this.getData(iterator.next());
            if(!data.isNPCInBattle()) {
                data.killNPC();
                NPCTrainer npc = data.spawnNPC(false);
                data.setNpc(npc.getUUID());
                data.setupNPC(null, npc, false);
                npc.getPersistentData().putUUID(Gym.PERMANENT_NPC_ID, this.getUUID());
            }
            this.getGymData().clear();
            this.getGymData().add(data);
        }
    }

    @Override
    public boolean isInUse() {
        for(GymData data : this.gymData) {
            NPCTrainer npc = data.getNPCEntity();
            if(npc != null && npc.getBattleController() != null && !npc.getBattleController().battleEnded) {
                return true;
            } else if(!this.hasPermanentNPCs()) {
                for(de.waterdu.aquagyms.gym.structures.data.Player leader : data.getLeaders()) {
                    ServerPlayer leaderPlayer = leader.getPlayer();
                    BattleController bc = BattleRegistry.getBattle(leaderPlayer);
                    if(leaderPlayer != null && bc != null && !bc.battleEnded &&
                            leaderPlayer.getPersistentData().getString(GymData.GYM_ID).equalsIgnoreCase(data.getID())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public Text getFacilityName() {
        return Config.format("gym");
    }

    @Override
    public Text getQualifiedName() {
        return Config.format("facility", this.getName().replace("_", " "), this.getFacilityName()).prepend(this.getColour());
    }

    @Override
    public ServerPlayer teleportToLeaderPos(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.getLevel(), this.leaderPosition);
        return player;
    }

    @Override
    public ServerPlayer teleportToChallengerPos(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.getLevel(), this.challengerPosition);
        return player;
    }

    @Override
    public ServerPlayer teleportToSpectatorPos(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        Position position = RandomHelper.getRandomElementFromCollection(this.spectatorPositions);
        PlayerHelper.teleport(player, this.dimension.getLevel(), position);
        return player;
    }

    public Category getCategoryObject() {
        Settings config = Config.settings();
        if(this.categoryID == null) {
            this.categoryID = config.getCategories().get(this.category).getUuid();
        }
        return Config.settings().getCategory(this.categoryID);
    }

    public String getTypeString() {
        StringBuilder builder = new StringBuilder();
        if(this.types.isEmpty()) {
            builder.append(ChatFormatting.WHITE);
            builder.append(Config.format("any"));
        } else {
            for (Element type : this.types) {
                if (!builder.toString().isEmpty()) {
                    builder.append(ChatFormatting.GRAY);
                    builder.append(" + ");
                }
                builder.append(TypeHelper.getElementForType(type).getName());
            }
        }
        return builder.toString();
    }

    public String getDifficultyString() {
        StringBuilder builder = new StringBuilder();
        if(this.allowedDifficultyIDs.isEmpty()) {
            builder.append(ChatFormatting.GRAY).append(Config.format("any"));
        } else {
            Settings config = Config.settings();
            for (Iterator<UUID> iterator = this.allowedDifficultyIDs.iterator(); iterator.hasNext();) {
                UUID uuid = iterator.next();
                Difficulty difficulty = config.getGymDifficulty(uuid);
                if(difficulty != null) {
                    if (!builder.toString().isEmpty()) {
                        builder.append(ChatFormatting.GRAY);
                        builder.append(", ");
                    }
                    builder.append(difficulty.getFormattedName());
                } else {
                    iterator.remove();
                }
            }
        }
        return builder.toString();
    }

    public GymData getData(UUID difficulty) {
        for(GymData data : this.getGymData()) {
            if(data.getDifficulty() == null) {
                Settings config = Config.settings();
                data.setDifficultyID(config.difficulties.get(0).getUuid());
            }
            if(data.getDifficulty().getUuid().equals(difficulty)) {
                return data;
            }
        }
        return null;
    }

    public GymData getData(Difficulty difficulty) {
        return this.getData(difficulty.getUuid());
    }

    public GymData getFirstData() {
        if(this.gymData.isEmpty()) {
            Settings config = Config.settings();
            this.gymData.add(new GymData(config.difficulties.get(0), this));
        }
        return this.gymData.get(0);
    }

    @Override
    public String getID() {
        return this.id.toString();
    }

    public Text getScoreboardName() {
        return this.scoreboardName.isEmpty() ? this.name : this.scoreboardName;
    }

    public boolean teleportToWarp(ServerPlayer player) {
        if(this.hasWarp()) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
            MessageUtils.send(Config.neutral("onWarp", this.getQualifiedName()), player);
            PlayerHelper.teleport(player, this.dimension.getLevel(), this.warpPosition);
            player.level().playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
            return true;
        }
        return false;
    }

    public boolean hasWarp() {
        return this.warpPosition != null;
    }

    public void setWarp(ServerPlayer player) {
        this.warpPosition = new Position(player.blockPosition(), player.getYRot(), player.getXRot());
    }

    @Override
    public UUID getUUID() {
        return this.id;
    }

    @Override
    public void setUUID(UUID uuid) {
        this.id = uuid;
    }

    @Override
    public String getUniqueName() {
        return this.getUUID().toString();
    }

    @Override
    public void save() {
        AquaGyms.CONFIG.save(this);
    }

    @Override
    public int hashCode() {
        return this.defaultHashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return this.defaultEquals(obj);
    }

    @Override
    public String toString() {
        return this.defaultToString();
    }
}
