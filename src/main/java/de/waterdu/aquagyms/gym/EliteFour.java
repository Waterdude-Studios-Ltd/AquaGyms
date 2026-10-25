package de.waterdu.aquagyms.gym;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Element;
import com.pixelmonmod.pixelmon.battles.BattleRegistry;
import com.pixelmonmod.pixelmon.entities.npcs.NPCTrainer;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.file.auto.AtlantisConfig;
import de.waterdu.atlantis.file.datatypes.Data;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import de.waterdu.atlantis.util.level.LazyLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
@AtlantisConfig(modID = AquaGyms.MODID, path = "e4s")
public class EliteFour implements Data {

    public static final String PERMANENT_NPC_ID = "PermanentNPCE4Id";
    public static final String PERMANENT_NPC_ID_ORDINAL = "PermanentNPCOrdinal";

    public UUID id = UUID.randomUUID();
    public Text name;
    public List<List<Element>> types = Lists.newArrayList();
    public int category;
    public UUID categoryID;
    public int weight = 0;
    public ParsedItemStack displayItem = ParsedItemStack.of("pixelmon:thunder_stone");
    public ChatFormatting colour = ChatFormatting.AQUA;
    public Set<Integer> checkpoints = new HashSet<>();
    public List<Integer> allowedDifficulties = Lists.newArrayList();
    public List<UUID> allowedDifficultyIDs = Lists.newArrayList();
    public boolean permanentNPCs = false;
    public boolean useLeaderNPCs = true;
    public boolean virtualPokemon = true;
    public LazyLevel dimension;
    public Position warpPosition = null;

    public List<GymDataE4> eliteFourData = Lists.newArrayList();
    public List<GymDataChampion> championData = Lists.newArrayList();

    public EliteFour(String name, ServerPlayer player) {
        this();
        this.name = Text.of(name);
        this.categoryID = Config.settings().getFirstCategory().getUuid();
        this.checkpoints.add(1);
        for(Difficulty difficulty : Config.settings().getE4Difficulties()) {
            this.allowedDifficultyIDs.add(difficulty.getUuid());
            for(int i = 0; i < 4; i++) {
                GymDataE4 gymData = new GymDataE4(this, difficulty, i, player);
                this.eliteFourData.add(gymData);
            }
            GymDataChampion gymData2 = new GymDataChampion(this, difficulty, player);
            this.championData.add(gymData2);
        }
        this.dimension = player == null ? LazyLevel.of(Level.OVERWORLD) : LazyLevel.of(player.serverLevel());
        this.types.add(Lists.newArrayList());
        this.types.get(0).add(Element.FIRE);
        this.types.add(Lists.newArrayList());
        this.types.get(1).add(Element.WATER);
        this.types.add(Lists.newArrayList());
        this.types.get(2).add(Element.GRASS);
        this.types.add(Lists.newArrayList());
        this.types.get(3).add(Element.ELECTRIC);
    }

    public boolean canFight(int ordinal, Player pd) {
        if(!pd.hasActiveE4Challenge()) {
            pd.setActiveE4Position(0);
        }
        if(pd.hasActiveE4Challenge() && pd.getActiveE4Challenge() != this) {
            pd.send(Config.negative("inE4Challenge"));
            return false;
        }
        if(pd.getActiveE4Position() > ordinal) {
            pd.send(Config.negative("wrongE4MemberPast"));
            return false;
        }
        if(pd.getActiveE4Position() < ordinal || (!pd.hasActiveE4Challenge() && ordinal > 0)) {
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
        if(ordinal < 4) {
            for (GymDataE4 data : this.eliteFourData) {
                if (data.getOrdinal() == ordinal) {
                    NPCTrainer npc = data.getData().getNPCEntity();
                    if (npc != null && npc.getBattleController() != null) {
                        return true;
                    } else if (!this.hasPermanentNPCs()) {
                        for (de.waterdu.aquagyms.gym.structures.data.Player leader : data.getData().getLeaders()) {
                            ServerPlayer leaderPlayer = leader.getPlayer();
                            if (leaderPlayer != null && BattleRegistry.getBattle(leaderPlayer) != null) {
                                return true;
                            }
                        }
                    }
                }
            }
        } else {
            for (GymDataChampion data : this.championData) {
                NPCTrainer npc = data.getData().getNPCEntity();
                if (npc != null && npc.getBattleController() != null) {
                    return true;
                } else if (!this.hasPermanentNPCs()) {
                    for (de.waterdu.aquagyms.gym.structures.data.Player leader : data.getData().getLeaders()) {
                        ServerPlayer leaderPlayer = leader.getPlayer();
                        if (leaderPlayer != null && BattleRegistry.getBattle(leaderPlayer) != null) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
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
        for(List<Element> typeList : this.types) {
            if(!builder.toString().isEmpty()) {
                builder.append(ChatFormatting.GRAY);
                builder.append(", ");
            }
            boolean first = true;
            if(typeList.isEmpty()) {
                builder.append(ChatFormatting.WHITE);
                builder.append(Config.format("any"));
            } else {
                for (Element type : typeList) {
                    if (!first) {
                        builder.append(ChatFormatting.GRAY);
                        builder.append(" + ");
                    }
                    builder.append(TypeHelper.getElementForType(type).getName());
                    first = false;
                }
            }
        }
        return builder.toString();
    }

    public Button getButton(int index) {
        Category category = this.getCategoryObject();
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        String lore = r + Config.format("typesWord") + ": " + this.getTypeString() + "\n" +
                r + Config.format("categoryWord") + ": " +
                        (category == null ? Config.format("none").prepend(ChatFormatting.DARK_RED) : category.getName()) + "\n" +
                r + Config.format("weightWord") + ": " + ChatFormatting.WHITE + this.weight + "\n" +
                r + Config.format("dimensionWord") + ": " + ChatFormatting.WHITE + this.dimension;
        return Button.of(this.getQualifiedName(), lore, this.getDisplay(), index).build();
    }

    public String getLeaderTitle(int ordinal) {
        if(ordinal == 4) {
            return Config.format("champion").prepend(ChatFormatting.GOLD).get();
        }
        return TextHelper.getCounter(ordinal + 1) + " " + Config.format("eliteFour");
    }

    public String getTypeStringForOrdinal(int ordinal) {
        if(ordinal == 4) {
            return Config.format("any").prepend(ChatFormatting.WHITE).get();
        }
        StringBuilder builder = new StringBuilder();
        List<Element> typeList = this.types.get(ordinal);
        if(typeList.isEmpty()) {
            builder.append(ChatFormatting.WHITE);
            builder.append(Config.format("any"));
        } else {
            for (Element type : typeList) {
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
                Difficulty difficulty = config.getE4Difficulty(uuid);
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

    public Text getQualifiedName() {
        return Config.format("eliteFour").prepend(" ").prepend(this.name).prepend(this.colour);
    }

    public String getQualifiedNameNoColour() {
        return this.name + " " + Config.format("eliteFour");
    }

    public GymDataE4 getDataEliteFour(UUID difficulty, int ordinal) {
        for(GymDataE4 data : this.getEliteFourData()) {
            if(data.getData().getDifficulty().getUuid().equals(difficulty) && data.getOrdinal() == ordinal) {
                return data;
            }
        }
        return null;
    }

    public GymDataE4 getDataEliteFour(Difficulty difficulty, int ordinal) {
        return this.getDataEliteFour(difficulty.getUuid(), ordinal);
    }

    public NPCGym getData(UUID difficulty, int ordinal) {
        if(ordinal == 4) {
            return this.getDataChampion(difficulty);
        }
        return this.getDataEliteFour(difficulty, ordinal);
    }

    public NPCGym getData(Difficulty difficulty, int ordinal) {
        return this.getData(difficulty.getUuid(), ordinal);
    }

    public GymData getInternalData(UUID difficulty, int ordinal) {
        if(ordinal == 4) {
            return this.getDataChampion(difficulty).getData();
        }
        return this.getDataEliteFour(difficulty, ordinal).getData();
    }

    public GymData getInternalData(Difficulty difficulty, int ordinal) {
        return this.getInternalData(difficulty.getUuid(), ordinal);
    }

    public GymDataChampion getDataChampion(UUID difficulty) {
        for(GymDataChampion data : this.getChampionData()) {
            if(data.getData().getDifficulty().getUuid().equals(difficulty)) {
                return data;
            }
        }
        return null;
    }

    public GymDataChampion getDataChampion(Difficulty difficulty) {
        return this.getDataChampion(difficulty.getUuid());
    }

    public void updateLeaderPos(Position position, int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for(GymDataE4 gymDataE4 : this.eliteFourData) {
                    if(gymDataE4.getOrdinal() == ordinal) {
                        gymDataE4.setLeaderPosition(position);
                    }
                }
                break;
            case 4:
                for(GymDataChampion gymDataChampion : this.championData) {
                    gymDataChampion.setLeaderPosition(position);
                }
                break;
        }
    }

    public void updateChallengerPos(Position position, int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for(GymDataE4 gymDataE4 : this.eliteFourData) {
                    if(gymDataE4.getOrdinal() == ordinal) {
                        gymDataE4.setChallengerPosition(position);
                    }
                }
                break;
            case 4:
                for(GymDataChampion gymDataChampion : this.championData) {
                    gymDataChampion.setChallengerPosition(position);
                }
                break;
        }
    }

    public void addSpectatorPos(Position position, int ordinal) {
        switch (ordinal) {
            case 0:
            case 1:
            case 2:
            case 3:
                for(GymDataE4 gymDataE4 : this.eliteFourData) {
                    if(gymDataE4.getOrdinal() == ordinal) {
                        gymDataE4.getSpectatorPositions().add(position);
                    }
                }
                break;
            case 4:
                for(GymDataChampion gymDataChampion : this.championData) {
                    gymDataChampion.getSpectatorPositions().add(position);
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
                for(GymDataE4 gymDataE4 : this.eliteFourData) {
                    if(gymDataE4.getOrdinal() == ordinal) {
                        gymDataE4.getSpectatorPositions().clear();
                    }
                }
                break;
            case 4:
                for(GymDataChampion gymDataChampion : this.championData) {
                    gymDataChampion.getSpectatorPositions().clear();
                }
                break;
        }
    }

    public ItemStack getDisplay() {
        return this.displayItem.newStack();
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
