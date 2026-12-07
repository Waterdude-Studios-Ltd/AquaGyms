package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.atlantis.util.java.RandomUtils;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;


public class GymDataE4 implements NPCGym {

    public GymData data;
    public int ordinal;
    public LocalPosition leaderPosition;
    public LocalPosition challengerPosition;
    public ConfigurableLevel dimension;
    public List<LocalPosition> spectatorPositions = new ArrayList<>();

    public transient EliteFour eliteFour = null;

    public GymDataE4() {}

    public GymDataE4(EliteFour eliteFour, Difficulty difficulty, int ordinal, ServerPlayer player) {
        this.eliteFour = eliteFour;
        this.data = new GymData(difficulty, this);
        this.ordinal = ordinal;
        this.leaderPosition = player == null ? LocalPosition.ZERO : new LocalPosition(player.blockPosition(), player.getXRot(), player.getYRot());
        this.challengerPosition = player == null ? LocalPosition.ZERO : new LocalPosition(player.blockPosition().offset(5, 0, 5), player.getXRot(), player.getYRot());
        this.dimension = player == null ? ConfigurableLevel.of(Level.OVERWORLD) : ConfigurableLevel.of(player.serverLevel());
    }

    public GymDataE4(Difficulty difficulty, int ordinal) {
        this.data = new GymData(difficulty, this);
        this.ordinal = ordinal;
        this.leaderPosition = LocalPosition.ZERO;
        this.challengerPosition = LocalPosition.ZERO;
        this.dimension = ConfigurableLevel.of(Level.OVERWORLD);
    }

    @Override
    public boolean hasVirtualPokemon() {
        return this.parent().hasVirtualPokemon();
    }

    @Override
    public boolean hasNPCLeaders() {
        return this.parent().hasNPCLeaders() || this.hasPermanentNPCs();
    }

    @Override
    public boolean hasPermanentNPCs() {
        return this.parent().hasPermanentNPCs();
    }

    @Override
    public boolean isInUse() {
        return this.parent().isInUse(this.ordinal);
    }

    public EliteFour parent() {
        if (this.eliteFour == null) {
            for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
                for (var e4Data : eliteFour.eliteFourData()) {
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
    public String id() {
        return this.parent().id().toString() + "-" + this.data.difficulty().ordinal(true) + "#E4(" + this.ordinal + ")";
    }

    @Override
    public Text name() {
        return this.parent().name();
    }

    @Override
    public Text facilityName() {
        return Config.format("eliteFour");
    }

    @Override
    public Text qualifiedName() {
        return Config.format("facility", this.name().replace("_", " "), this.facilityName()).prepend(this.parent().colour());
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

    public boolean teleportToWarp(ServerPlayer player) {
        return this.parent().teleportToWarp(player);
    }

    public boolean hasWarp() {
        return this.parent().hasWarp();
    }

    @Override
    public Category categoryObject() {
        return this.parent().categoryObject();
    }

    @Override
    public void save() {
        AquaGyms.CONFIG.save(this.parent());
    }

    public GymData data() {
        return this.data;
    }

    public int ordinal() {
        return this.ordinal;
    }

    public void setLeaderPosition(LocalPosition leaderPosition) {
        this.leaderPosition = leaderPosition;
    }

    public void setChallengerPosition(LocalPosition challengerPosition) {
        this.challengerPosition = challengerPosition;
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

    @Override
    public List<LocalPosition> spectatorPositions() {
        return this.spectatorPositions;
    }

    public EliteFour eliteFour() {
        return this.eliteFour;
    }
}
