package de.waterdu.aquagyms.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.datatypes.Data;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.java.RandomUtils;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@FileBackedObject(mod = AquaGyms.ID, path = "gyms")
public class Gym implements NPCGym, Data {

    public static final String PERMANENT_NPC_ID = "PermanentNPCGymId";

    public UUID id = UUID.randomUUID();
    public Text name;
    public Text scoreboardName = Text.empty();
    public String colour = "<aqua>";
    public List<TypeHelper> types = new ArrayList<>();
    public int category;
    public UUID categoryID;
    public int weight = 0;
    public LocalPosition leaderPosition;
    public LocalPosition challengerPosition;
    public ConfigurableLevel dimension;
    public LocalPosition warpPosition = null;
    public List<LocalPosition> spectatorPositions = new ArrayList<>();
    public List<Integer> allowedDifficulties = new ArrayList<>();
    public List<UUID> allowedDifficultyIDs = new ArrayList<>();
    public boolean permanentNPCs = false;
    public boolean useLeaderNPCs = true;
    public boolean virtualPokemon = true;

    public List<GymData> gymData = new ArrayList<>();

    public Gym() {}

    public Gym(String name, TypeHelper mainType) {
        this();
        this.name = Text.of(name);
        this.types.add(mainType);
        this.categoryID = Config.settings().getFirstCategory().uuid();
    }

    public Gym(String name, TypeHelper mainType, ServerPlayer player) {
        this(name, mainType);
        this.leaderPosition = new LocalPosition(player.blockPosition(), player.getXRot(), player.getYRot());
        this.challengerPosition = new LocalPosition(player.blockPosition().offset(5, 0, 5), player.getXRot(), player.getYRot());
        this.dimension = ConfigurableLevel.of(player.serverLevel());
        for (var difficulty : Config.settings().difficulties()) {
            this.allowedDifficultyIDs.add(difficulty.getUuid());
            var gymData = new GymData(difficulty, this);
            this.gymData.add(gymData);
        }
    }

    public Gym(String name) {
        this.name = Text.of(name);
        this.categoryID = Config.settings().getFirstCategory().uuid();
        for (var difficulty : Config.settings().difficulties()) {
            this.allowedDifficultyIDs.add(difficulty.getUuid());
            var gymData = new GymData(difficulty, this);
            this.gymData.add(gymData);
            break;
        }
    }

    public Gym(Gym gym) {
        this.id = UUID.randomUUID();
        this.name = gym.name.copy().prepend("Copy of ");
        this.scoreboardName = gym.scoreboardName.copy();
        this.colour = gym.colour;
        this.types = new ArrayList<>(gym.types);
        this.category = gym.category;
        this.categoryID = gym.categoryID;
        this.weight = gym.weight;
        this.leaderPosition = gym.leaderPosition;
        this.challengerPosition = gym.challengerPosition;
        this.dimension = ConfigurableLevel.of(gym.dimension.key());
        this.warpPosition = gym.warpPosition;
        this.spectatorPositions = new ArrayList<>(gym.spectatorPositions);
        this.allowedDifficulties = new ArrayList<>(gym.allowedDifficulties);
        this.allowedDifficultyIDs = new ArrayList<>(gym.allowedDifficultyIDs);
        this.permanentNPCs = gym.permanentNPCs;
        this.useLeaderNPCs = gym.useLeaderNPCs;
        this.virtualPokemon = gym.virtualPokemon;
        this.gymData = new ArrayList<>();
        for (var data : gym.gymData) {
            this.gymData.add(new GymData(data));
        }
    }

    public void cleanGymData() {
        var config = Config.settings();
        if (this.allowedDifficultyIDs.isEmpty()) {
            for (var difficulty : config.difficulties()) {
                if (!this.allowedDifficultyIDs.contains(difficulty.getUuid())) {
                    this.allowedDifficultyIDs.add(difficulty.getUuid());
                }
                if (this.getData(difficulty) == null) {
                    var gymData = new GymData(difficulty, this);
                    this.gymData.add(gymData);
                }
            }
        }
        this.gymData.removeIf(data -> !this.allowedDifficultyIDs.contains(data.difficultyID));
    }

    public Button.Builder getButton(int index) {
        var category = this.getCategoryObject();
        var yes = Config.format("yes").get();
        var no = Config.format("no").get();
        var r = "<reset><gray>";
        return Button.builder()
                .name(this.getQualifiedName())
                .loreLines(r + Config.format("typesWord") + ": " + this.getTypeString())
                .loreLines(r + Config.format("categoryWord") + ": " + (category == null ? Config.format("none").prepend("<dark_red>") : category.getName()))
                .loreLines(r + Config.format("weightWord") + ": <white>" + this.weight)
                .loreLines(r + Config.format("dimensionWord") + ": <white>" + this.dimension)
                .loreLines(r + Config.format("permanentNPCs") + ": <white>" + (this.permanentNPCs ? yes : no))
                .loreLines(r + Config.format("npcLeaders") + ": <white>" + (this.useLeaderNPCs ? yes : no))
                .loreLines(r + Config.format("virtualTeams") + ": <white>" + (this.virtualPokemon ? yes : no))
                .item(this.getFirstData().generateBadge())
                .index(index);
    }

    public boolean isOpen() {
        for (var data : this.gymData) {
            if (data.isALeaderOnline(null)) {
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

    public void setLeaderPosition(LocalPosition position) throws PokemonImportException {
        this.leaderPosition = position;
        if (this.hasPermanentNPCs()) {
            var iterator = this.allowedDifficultyIDs.iterator();
            var data = this.getData(iterator.next());
            if (!data.isNPCInBattle()) {
                data.killNPC();
                var npc = data.spawnNPC();
                data.setupNPC(null, npc, false);
                EntityUtils.persistentData(npc.entity()).putUUID(Gym.PERMANENT_NPC_ID, this.getUUID());
            }
            this.gymData().clear();
            this.gymData().add(data);
        }
    }

    @Override
    public boolean isInUse() {
        for (var data : this.gymData) {
            if (data.isNPCInBattle()) {
                return true;
            } else if (!this.hasPermanentNPCs()) {
                for (var leader : data.leaders()) {
                    var context = GymBattles.of(leader.uuid());
                    if (context.isPresent() && context.get().data().getID().equalsIgnoreCase(data.getID())) {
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
        return Config.format("facility", this.name().replace("_", " "), this.getFacilityName()).prepend(this.colour());
    }

    @Override
    public ServerPlayer teleportToLeaderPos(ServerPlayer player) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.get(), this.leaderPosition);
        return player;
    }

    @Override
    public ServerPlayer teleportToChallengerPos(ServerPlayer player) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.get(), this.challengerPosition);
        return player;
    }

    @Override
    public ServerPlayer teleportToSpectatorPos(ServerPlayer player) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        var position = RandomUtils.element(this.spectatorPositions);
        PlayerHelper.teleport(player, this.dimension.get(), position);
        return player;
    }

    public Category getCategoryObject() {
        var config = Config.settings();
        if (this.categoryID == null) {
            this.categoryID = config.categories().get(this.category).uuid();
        }
        return Config.settings().getCategory(this.categoryID);
    }

    public String getTypeString() {
        var builder = new StringBuilder();
        if (this.types.isEmpty()) {
            builder.append("<white>");
            builder.append(Config.format("any"));
        } else {
            for (var type : this.types) {
                if (!builder.toString().isEmpty()) {
                    builder.append("<gray>");
                    builder.append(" + ");
                }
                builder.append(type.getName());
            }
        }
        return builder.toString();
    }

    public String getDifficultyString() {
        var builder = new StringBuilder();
        if (this.allowedDifficultyIDs.isEmpty()) {
            builder.append("<gray>").append(Config.format("any"));
        } else {
            var config = Config.settings();
            for (var iterator = this.allowedDifficultyIDs.iterator(); iterator.hasNext();) {
                var uuid = iterator.next();
                var difficulty = config.getGymDifficulty(uuid);
                if (difficulty != null) {
                    if (!builder.toString().isEmpty()) {
                        builder.append("<gray>");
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
        for (var data : this.gymData()) {
            if (data.getDifficulty() == null) {
                var config = Config.settings();
                data.setDifficultyID(config.difficulties.get(0).getUuid());
            }
            if (data.getDifficulty().getUuid().equals(difficulty)) {
                return data;
            }
        }
        return null;
    }

    public GymData getData(Difficulty difficulty) {
        return this.getData(difficulty.getUuid());
    }

    public GymData getFirstData() {
        if (this.gymData.isEmpty()) {
            var config = Config.settings();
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
        if (this.hasWarp()) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
            MessageUtils.send(Config.neutral("onWarp", this.getQualifiedName()), player);
            PlayerHelper.teleport(player, this.dimension.get(), this.warpPosition);
            player.level().playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
            return true;
        }
        return false;
    }

    public boolean hasWarp() {
        return this.warpPosition != null;
    }

    public void setWarp(ServerPlayer player) {
        this.warpPosition = new LocalPosition(player.blockPosition(), player.getXRot(), player.getYRot());
    }

    @Override
    public UUID uuid() {
        return this.getUUID();
    }

    public UUID getUUID() {
        return this.id;
    }

    @Override
    public void setUUID(UUID uuid) {
        this.id = uuid;
    }

    @Override
    public String identifier() {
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

    @Override
    public Text name() {
        return this.name;
    }

    public String colour() {
        return this.colour;
    }

    public List<TypeHelper> types() {
        return this.types;
    }

    public void setCategoryID(UUID categoryID) {
        this.categoryID = categoryID;
    }

    public int weight() {
        return this.weight;
    }

    @Override
    public LocalPosition leaderPosition() {
        return this.leaderPosition;
    }

    @Override
    public LocalPosition challengerPosition() {
        return this.challengerPosition;
    }

    @Override
    public ConfigurableLevel dimension() {
        return this.dimension;
    }

    public LocalPosition warpPosition() {
        return this.warpPosition;
    }

    @Override
    public List<LocalPosition> spectatorPositions() {
        return this.spectatorPositions;
    }

    public List<Integer> allowedDifficulties() {
        return this.allowedDifficulties;
    }

    public void setAllowedDifficulties(List<Integer> allowedDifficulties) {
        this.allowedDifficulties = allowedDifficulties;
    }

    public List<UUID> allowedDifficultyIDs() {
        return this.allowedDifficultyIDs;
    }

    public boolean isPermanentNPCs() {
        return this.permanentNPCs;
    }

    public void setPermanentNPCs(boolean permanentNPCs) {
        this.permanentNPCs = permanentNPCs;
    }

    public boolean isUseLeaderNPCs() {
        return this.useLeaderNPCs;
    }

    public void setUseLeaderNPCs(boolean useLeaderNPCs) {
        this.useLeaderNPCs = useLeaderNPCs;
    }

    public boolean isVirtualPokemon() {
        return this.virtualPokemon;
    }

    public void setVirtualPokemon(boolean virtualPokemon) {
        this.virtualPokemon = virtualPokemon;
    }

    public List<GymData> gymData() {
        return this.gymData;
    }
}
