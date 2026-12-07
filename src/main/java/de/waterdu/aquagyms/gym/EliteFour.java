package de.waterdu.aquagyms.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.file.auto.FileBackedObject;
import de.waterdu.atlantis.file.datatypes.Data;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.PokemonItems;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@FileBackedObject(mod = AquaGyms.ID, path = "e4s")
public class EliteFour implements Data {

    public static final String PERMANENT_NPC_ID = "PermanentNPCE4Id";
    public static final String PERMANENT_NPC_ID_ORDINAL = "PermanentNPCOrdinal";

    public UUID id = UUID.randomUUID();
    public Text name;
    public List<List<TypeHelper>> types = new ArrayList<>();
    public int category;
    public UUID categoryID;
    public int weight = 0;
    public ConfigurableItemStack displayItem = PokemonItems.shared("thunder_stone", "minecraft:lightning_rod");
    public String colour = "<aqua>";
    public Set<Integer> checkpoints = new HashSet<>();
    public List<Integer> allowedDifficulties = new ArrayList<>();
    public List<UUID> allowedDifficultyIDs = new ArrayList<>();
    public boolean permanentNPCs = false;
    public boolean useLeaderNPCs = true;
    public boolean virtualPokemon = true;
    public ConfigurableLevel dimension;
    public LocalPosition warpPosition = null;

    public List<GymDataE4> eliteFourData = new ArrayList<>();
    public List<GymDataChampion> championData = new ArrayList<>();

    public EliteFour() {}

    public EliteFour(String name, ServerPlayer player) {
        this();
        this.name = Text.of(name);
        this.categoryID = Config.settings().getFirstCategory().uuid();
        this.checkpoints.add(1);
        for (var difficulty : Config.settings().e4Difficulties()) {
            this.allowedDifficultyIDs.add(difficulty.getUuid());
            for (var i = 0; i < 4; i++) {
                var gymData = new GymDataE4(this, difficulty, i, player);
                this.eliteFourData.add(gymData);
            }
            var gymData2 = new GymDataChampion(this, difficulty, player);
            this.championData.add(gymData2);
        }
        this.dimension = player == null ? ConfigurableLevel.of(Level.OVERWORLD) : ConfigurableLevel.of(player.serverLevel());
        this.types.add(new ArrayList<>());
        this.types.get(0).add(TypeHelper.Fire);
        this.types.add(new ArrayList<>());
        this.types.get(1).add(TypeHelper.Water);
        this.types.add(new ArrayList<>());
        this.types.get(2).add(TypeHelper.Grass);
        this.types.add(new ArrayList<>());
        this.types.get(3).add(TypeHelper.Electric);
    }

    public boolean canFight(int ordinal, Player pd) {
        if (!pd.hasActiveE4Challenge()) {
            pd.setActiveE4Position(0);
        }
        if (pd.hasActiveE4Challenge() && pd.getActiveE4Challenge() != this) {
            pd.send(Config.negative("inE4Challenge"));
            return false;
        }
        if (pd.activeE4Position() > ordinal) {
            pd.send(Config.negative("wrongE4MemberPast"));
            return false;
        }
        if (pd.activeE4Position() < ordinal || (!pd.hasActiveE4Challenge() && ordinal > 0)) {
            pd.send(Config.negative("wrongE4MemberFuture"));
            return false;
        }
        return true;
    }

    public boolean hasVirtualPokemon() {
        return this.virtualPokemon;
    }

    public boolean hasNPCLeaders() {
        return this.useLeaderNPCs || this.permanentNPCs;
    }

    public boolean hasPermanentNPCs() {
        return this.permanentNPCs && this.allowedDifficultyIDs.size() == 1;
    }

    public boolean isInUse(int ordinal) {
        if (ordinal < 4) {
            for (var data : this.eliteFourData) {
                if (data.ordinal() == ordinal) {
                    if (data.data().isNPCInBattle()) {
                        return true;
                    } else if (!this.hasPermanentNPCs()) {
                        for (var leader : data.data().leaders()) {
                            var leaderPlayer = leader.getPlayer();
                            if (leaderPlayer != null && Mods.pokemon().isInBattle(leaderPlayer)) {
                                return true;
                            }
                        }
                    }
                }
            }
        } else {
            for (var data : this.championData) {
                if (data.data().isNPCInBattle()) {
                    return true;
                } else if (!this.hasPermanentNPCs()) {
                    for (var leader : data.data().leaders()) {
                        var leaderPlayer = leader.getPlayer();
                        if (leaderPlayer != null && Mods.pokemon().isInBattle(leaderPlayer)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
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
        for (var typeList : this.types) {
            if (!builder.toString().isEmpty()) {
                builder.append("<gray>");
                builder.append(", ");
            }
            var first = true;
            if (typeList.isEmpty()) {
                builder.append("<white>");
                builder.append(Config.format("any"));
            } else {
                for (var type : typeList) {
                    if (!first) {
                        builder.append("<gray>");
                        builder.append(" + ");
                    }
                    builder.append(type.getName());
                    first = false;
                }
            }
        }
        return builder.toString();
    }

    public Button.Builder getButton(int index) {
        var category = this.getCategoryObject();
        var r = "<reset><gray>";
        return Button.builder()
                .name(this.getQualifiedName())
                .loreLines(r + Config.format("typesWord") + ": " + this.getTypeString())
                .loreLines(r + Config.format("categoryWord") + ": " + (category == null ? Config.format("none").prepend("<dark_red>") : category.getName()))
                .loreLines(r + Config.format("weightWord") + ": <white>" + this.weight)
                .loreLines(r + Config.format("dimensionWord") + ": <white>" + this.dimension)
                .item(this.getDisplay())
                .index(index);
    }

    public String getLeaderTitle(int ordinal) {
        if (ordinal == 4) {
            return Config.format("champion").prepend("<gold>").get();
        }
        return TextHelper.getCounter(ordinal + 1) + " " + Config.format("eliteFour");
    }

    public String getTypeStringForOrdinal(int ordinal) {
        if (ordinal == 4) {
            return Config.format("any").prepend("<white>").get();
        }
        var builder = new StringBuilder();
        var typeList = this.types.get(ordinal);
        if (typeList.isEmpty()) {
            builder.append("<white>");
            builder.append(Config.format("any"));
        } else {
            for (var type : typeList) {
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
                var difficulty = config.getE4Difficulty(uuid);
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

    public Text getQualifiedName() {
        return Config.format("eliteFour").prepend(" ").prepend(this.name).prepend(this.colour);
    }

    public String getQualifiedNameNoColour() {
        return this.name + " " + Config.format("eliteFour");
    }

    public GymDataE4 getDataEliteFour(UUID difficulty, int ordinal) {
        for (var data : this.eliteFourData()) {
            if (data.data().getDifficulty().getUuid().equals(difficulty) && data.ordinal() == ordinal) {
                return data;
            }
        }
        return null;
    }

    public GymDataE4 getDataEliteFour(Difficulty difficulty, int ordinal) {
        return this.getDataEliteFour(difficulty.getUuid(), ordinal);
    }

    public NPCGym getData(UUID difficulty, int ordinal) {
        if (ordinal == 4) {
            return this.getDataChampion(difficulty);
        }
        return this.getDataEliteFour(difficulty, ordinal);
    }

    public NPCGym getData(Difficulty difficulty, int ordinal) {
        return this.getData(difficulty.getUuid(), ordinal);
    }

    public GymData getInternalData(UUID difficulty, int ordinal) {
        if (ordinal == 4) {
            return this.getDataChampion(difficulty).data();
        }
        return this.getDataEliteFour(difficulty, ordinal).data();
    }

    public GymData getInternalData(Difficulty difficulty, int ordinal) {
        return this.getInternalData(difficulty.getUuid(), ordinal);
    }

    public GymDataChampion getDataChampion(UUID difficulty) {
        for (var data : this.championData()) {
            if (data.data().getDifficulty().getUuid().equals(difficulty)) {
                return data;
            }
        }
        return null;
    }

    public GymDataChampion getDataChampion(Difficulty difficulty) {
        return this.getDataChampion(difficulty.getUuid());
    }

    public void updateLeaderPos(LocalPosition position, int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for (var gymDataE4 : this.eliteFourData) {
                    if (gymDataE4.ordinal() == ordinal) {
                        gymDataE4.setLeaderPosition(position);
                    }
                }
                break;
            case 4:
                for (var gymDataChampion : this.championData) {
                    gymDataChampion.setLeaderPosition(position);
                }
                break;
        }
    }

    public void updateChallengerPos(LocalPosition position, int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for (var gymDataE4 : this.eliteFourData) {
                    if (gymDataE4.ordinal() == ordinal) {
                        gymDataE4.setChallengerPosition(position);
                    }
                }
                break;
            case 4:
                for (var gymDataChampion : this.championData) {
                    gymDataChampion.setChallengerPosition(position);
                }
                break;
        }
    }

    public void addSpectatorPos(LocalPosition position, int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for (var gymDataE4 : this.eliteFourData) {
                    if (gymDataE4.ordinal() == ordinal) {
                        gymDataE4.spectatorPositions().add(position);
                    }
                }
                break;
            case 4:
                for (var gymDataChampion : this.championData) {
                    gymDataChampion.spectatorPositions().add(position);
                }
                break;
        }
    }

    public void clearSpectatorPos(int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for (var gymDataE4 : this.eliteFourData) {
                    if (gymDataE4.ordinal() == ordinal) {
                        gymDataE4.spectatorPositions().clear();
                    }
                }
                break;
            case 4:
                for (var gymDataChampion : this.championData) {
                    gymDataChampion.spectatorPositions().clear();
                }
                break;
        }
    }

    public ItemStack getDisplay() {
        return this.displayItem.newStack();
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

    public UUID id() {
        return this.id;
    }

    public Text name() {
        return this.name;
    }

    public List<List<TypeHelper>> types() {
        return this.types;
    }

    public void setCategoryID(UUID categoryID) {
        this.categoryID = categoryID;
    }

    public int weight() {
        return this.weight;
    }

    public ConfigurableItemStack displayItem() {
        return this.displayItem;
    }

    public String colour() {
        return this.colour;
    }

    public Set<Integer> checkpoints() {
        return this.checkpoints;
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

    public ConfigurableLevel dimension() {
        return this.dimension;
    }

    public List<GymDataE4> eliteFourData() {
        return this.eliteFourData;
    }

    public List<GymDataChampion> championData() {
        return this.championData;
    }
}
