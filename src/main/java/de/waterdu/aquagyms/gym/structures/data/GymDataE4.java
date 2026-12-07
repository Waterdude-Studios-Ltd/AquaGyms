package de.waterdu.aquagyms.gym.structures.data;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.RandomHelper;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.Text;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GymDataE4 implements NPCGym {

    public GymData data;
    public int ordinal;
    public Position leaderPosition;
    public Position challengerPosition;
    public ConfigurableLevel dimension;
    public List<Position> spectatorPositions = Lists.newArrayList();

    public transient EliteFour eliteFour = null;

    public GymDataE4(EliteFour eliteFour, Difficulty difficulty, int ordinal, ServerPlayer player) {
        this.eliteFour = eliteFour;
        this.data = new GymData(difficulty, this);
        this.ordinal = ordinal;
        this.leaderPosition = player == null ? new Position() : new Position(player.blockPosition(), player.getYRot(), player.getXRot());
        this.challengerPosition = player == null ? new Position() : new Position(player.blockPosition().offset(5, 0, 5), player.getYRot(), player.getXRot());
        this.dimension = player == null ? ConfigurableLevel.of(Level.OVERWORLD) : ConfigurableLevel.of(player.serverLevel());
    }

    public GymDataE4(Difficulty difficulty, int ordinal) {
        this.data = new GymData(difficulty, this);
        this.ordinal = ordinal;
        this.leaderPosition = new Position(0, 0, 0, 0, 0);
        this.challengerPosition = new Position(0, 0, 0, 0, 0);
        this.dimension = ConfigurableLevel.of(Level.OVERWORLD);
    }

    @Override
    public boolean hasVirtualPokemon() {
        return this.getParent().hasVirtualPokemon();
    }

    @Override
    public boolean hasNPCLeaders() {
        return this.getParent().hasNPCLeaders() || this.hasPermanentNPCs();
    }

    @Override
    public boolean hasPermanentNPCs() {
        return this.getParent().hasPermanentNPCs();
    }

    @Override
    public boolean isInUse() {
        return this.getParent().isInUse(this.ordinal);
    }

    public EliteFour getParent() {
        if (this.eliteFour == null) {
            for (EliteFour eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
                for (GymDataE4 e4Data : eliteFour.getEliteFourData()) {
                    if (this.equals(e4Data)) {
                        this.eliteFour = eliteFour;
                        return this.eliteFour;
                    }
                }
            }
        }
        return this.eliteFour;
    }

    @Override
    public String getID() {
        return this.getParent().getId().toString() + "-" + this.data.getDifficulty().getOrdinal(true) + "#E4(" + this.ordinal + ")";
    }

    @Override
    public Text getName() {
        return this.getParent().getName();
    }

    @Override
    public Text getFacilityName() {
        return Config.format("eliteFour");
    }

    @Override
    public Text getQualifiedName() {
        return Config.format("facility", this.getName().replace("_", " "), this.getFacilityName()).prepend(this.getParent().getColour());
    }

    @Override
    public ServerPlayer teleportToLeaderPos(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.get(), this.leaderPosition);
        return player;
    }

    @Override
    public ServerPlayer teleportToChallengerPos(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.get(), this.challengerPosition);
        return player;
    }

    @Override
    public ServerPlayer teleportToSpectatorPos(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        Position position = RandomHelper.getRandomElementFromCollection(this.spectatorPositions);
        PlayerHelper.teleport(player, this.dimension.get(), position);
        return player;
    }

    public boolean teleportToWarp(ServerPlayer player) {
        return this.getParent().teleportToWarp(player);
    }

    public boolean hasWarp() {
        return this.getParent().hasWarp();
    }

    @Override
    public Category getCategoryObject() {
        return this.getParent().getCategoryObject();
    }

    @Override
    public void save() {
        AquaGyms.CONFIG.save(this.getParent());
    }
}
