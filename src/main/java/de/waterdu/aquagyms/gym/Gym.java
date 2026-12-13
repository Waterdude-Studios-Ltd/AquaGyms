package de.waterdu.aquagyms.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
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
import java.util.List;
import java.util.UUID;

@FileBackedObject(mod = AquaGyms.ID, path = "gyms")
public final class Gym implements NPCGym, Data {

    public static final String PERMANENT_NPC_ID = "PermanentNPCGymId";

    private UUID id = UUID.randomUUID();
    private Text name;
    private Text scoreboardName = Text.empty();
    private String colour = "<aqua>";
    private List<TypeHelper> types = new ArrayList<>();
    private UUID categoryId;
    private int weight = 0;
    private LocalPosition leaderPosition;
    private LocalPosition challengerPosition;
    private ConfigurableLevel dimension;
    private LocalPosition warpPosition = null;
    private List<LocalPosition> spectatorPositions = new ArrayList<>();
    private List<UUID> allowedDifficultyIds = new ArrayList<>();
    private boolean permanentNpcs = false;
    private boolean useLeaderNpcs = true;
    private boolean virtualPokemon = true;

    private List<GymData> gymData = new ArrayList<>();

    public Gym() {}

    public Gym(String name, TypeHelper mainType) {
        this();
        this.name = Text.of(name);
        this.types.add(mainType);
        this.categoryId = Config.settings().firstCategory().uuid();
    }

    public Gym(String name, TypeHelper mainType, ServerPlayer player) {
        this(name, mainType);
        this.leaderPosition = new LocalPosition(player.blockPosition(), player.getXRot(), player.getYRot());
        this.challengerPosition = new LocalPosition(player.blockPosition().offset(5, 0, 5), player.getXRot(), player.getYRot());
        this.dimension = ConfigurableLevel.of(player.serverLevel());
        for (var difficulty : Config.settings().difficulties()) {
            this.allowedDifficultyIds.add(difficulty.uuid());
            var gymData = new GymData(difficulty, this);
            this.gymData.add(gymData);
        }
    }

    public Gym(String name) {
        this.name = Text.of(name);
        this.categoryId = Config.settings().firstCategory().uuid();
        for (var difficulty : Config.settings().difficulties()) {
            this.allowedDifficultyIds.add(difficulty.uuid());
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
        this.categoryId = gym.categoryId;
        this.weight = gym.weight;
        this.leaderPosition = gym.leaderPosition;
        this.challengerPosition = gym.challengerPosition;
        this.dimension = ConfigurableLevel.of(gym.dimension.key());
        this.warpPosition = gym.warpPosition;
        this.spectatorPositions = new ArrayList<>(gym.spectatorPositions);
        this.allowedDifficultyIds = new ArrayList<>(gym.allowedDifficultyIds);
        this.permanentNpcs = gym.permanentNpcs;
        this.useLeaderNpcs = gym.useLeaderNpcs;
        this.virtualPokemon = gym.virtualPokemon;
        this.gymData = new ArrayList<>();
        for (var data : gym.gymData) {
            this.gymData.add(new GymData(data));
        }
    }

    public void cleanGymData() {
        var config = Config.settings();
        if (this.allowedDifficultyIds.isEmpty()) {
            for (var difficulty : config.difficulties()) {
                if (!this.allowedDifficultyIds.contains(difficulty.uuid())) {
                    this.allowedDifficultyIds.add(difficulty.uuid());
                }
                if (this.data(difficulty) == null) {
                    var gymData = new GymData(difficulty, this);
                    this.gymData.add(gymData);
                }
            }
        }
        this.gymData.removeIf(data -> !this.allowedDifficultyIds.contains(data.difficultyId()));
    }

    public Button.Builder button(int index) {
        var category = this.categoryObject();
        var yes = Config.format("yes").get();
        var no = Config.format("no").get();
        var r = "<reset><gray>";
        return Button.builder()
                .name(this.qualifiedName())
                .loreLines(r + Config.format("typesWord") + ": " + this.typeString())
                .loreLines(r + Config.format("categoryWord") + ": " + (category == null ? Config.format("none").prepend("<dark_red>") : category.name()))
                .loreLines(r + Config.format("weightWord") + ": <white>" + this.weight)
                .loreLines(r + Config.format("dimensionWord") + ": <white>" + this.dimension)
                .loreLines(r + Config.format("permanentNpcs") + ": <white>" + (this.permanentNpcs ? yes : no))
                .loreLines(r + Config.format("npcLeaders") + ": <white>" + (this.useLeaderNpcs ? yes : no))
                .loreLines(r + Config.format("virtualTeams") + ": <white>" + (this.virtualPokemon ? yes : no))
                .item(this.firstData().generateBadge())
                .index(index);
    }

    public boolean isOpen() {
        for (var data : this.gymData) {
            if (data.isALeaderOnline(null)) {
                return true;
            }
        }
        return this.hasNpcLeaders();
    }

    @Override
    public boolean hasVirtualPokemon() {
        return this.virtualPokemon;
    }

    @Override
    public boolean hasNpcLeaders() {
        return this.useLeaderNpcs || this.permanentNpcs;
    }

    @Override
    public boolean hasPermanentNpcs() {
        return this.permanentNpcs && this.allowedDifficultyIds.size() == 1;
    }

    public void setLeaderPosition(LocalPosition position) throws PokemonImportException {
        this.leaderPosition = position;
        if (this.hasPermanentNpcs()) {
            var iterator = this.allowedDifficultyIds.iterator();
            var data = this.data(iterator.next());
            if (!data.isNpcInBattle()) {
                data.killNpc();
                var npc = data.spawnNpc();
                data.setupNpc(null, npc, false);
                EntityUtils.persistentData(npc.entity()).putUUID(Gym.PERMANENT_NPC_ID, this.uuid());
            }
            this.gymData().clear();
            this.gymData().add(data);
        }
    }

    @Override
    public boolean isInUse() {
        for (var data : this.gymData) {
            if (data.isNpcInBattle()) {
                return true;
            } else if (!this.hasPermanentNpcs()) {
                for (var leader : data.leaders()) {
                    var context = GymBattles.of(leader.uuid());
                    if (context.isPresent() && context.get().data().id().equalsIgnoreCase(data.id())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public Text facilityName() {
        return Config.format("gym");
    }

    @Override
    public Text qualifiedName() {
        return Config.format("facility", this.name().replace("_", " "), this.facilityName()).prepend(this.colour());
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

    public Category categoryObject() {
        return Config.settings().category(this.categoryId);
    }

    public String typeString() {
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
                builder.append(type.displayName());
            }
        }
        return builder.toString();
    }

    public String difficultyString() {
        var builder = new StringBuilder();
        if (this.allowedDifficultyIds.isEmpty()) {
            builder.append("<gray>").append(Config.format("any"));
        } else {
            var config = Config.settings();
            for (var iterator = this.allowedDifficultyIds.iterator(); iterator.hasNext();) {
                var uuid = iterator.next();
                var difficulty = config.gymDifficulty(uuid);
                if (difficulty != null) {
                    if (!builder.toString().isEmpty()) {
                        builder.append("<gray>");
                        builder.append(", ");
                    }
                    builder.append(difficulty.formattedName());
                } else {
                    iterator.remove();
                }
            }
        }
        return builder.toString();
    }

    public GymData data(UUID difficulty) {
        for (var data : this.gymData()) {
            if (data.difficulty() == null) {
                var config = Config.settings();
                data.setDifficultyId(config.difficulties().get(0).uuid());
            }
            if (data.difficulty().uuid().equals(difficulty)) {
                return data;
            }
        }
        return null;
    }

    public GymData data(Difficulty difficulty) {
        return this.data(difficulty.uuid());
    }

    public GymData firstData() {
        if (this.gymData.isEmpty()) {
            var config = Config.settings();
            this.gymData.add(new GymData(config.difficulties().get(0), this));
        }
        return this.gymData.get(0);
    }

    @Override
    public String id() {
        return this.id.toString();
    }

    public Text scoreboardName() {
        return this.scoreboardName.isEmpty() ? this.name : this.scoreboardName;
    }

    public boolean teleportToWarp(ServerPlayer player) {
        if (this.hasWarp()) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
            MessageUtils.send(Config.neutral("onWarp", this.qualifiedName()), player);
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
        return this.id;
    }

    @Override
    public void setUUID(UUID uuid) {
        this.id = uuid;
    }

    @Override
    public String identifier() {
        return this.uuid().toString();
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

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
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

    public List<UUID> allowedDifficultyIds() {
        return this.allowedDifficultyIds;
    }

    public boolean isPermanentNpcs() {
        return this.permanentNpcs;
    }

    public void setPermanentNpcs(boolean permanentNpcs) {
        this.permanentNpcs = permanentNpcs;
    }

    public boolean isUseLeaderNpcs() {
        return this.useLeaderNpcs;
    }

    public void setUseLeaderNpcs(boolean useLeaderNpcs) {
        this.useLeaderNpcs = useLeaderNpcs;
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
