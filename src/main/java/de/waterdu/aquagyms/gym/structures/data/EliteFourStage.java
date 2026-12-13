package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.atlantis.util.java.RandomUtils;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * A stage of an Elite Four challenge for one difficulty: one of the four members, or the champion.
 */
public abstract class EliteFourStage implements NPCGym {

    private GymData data;
    private LocalPosition leaderPosition;
    private LocalPosition challengerPosition;
    private ConfigurableLevel dimension;
    private List<LocalPosition> spectatorPositions = new ArrayList<>();

    private transient EliteFour eliteFour = null;

    protected EliteFourStage() {}

    protected EliteFourStage(EliteFour eliteFour, Difficulty difficulty, ServerPlayer player) {
        this.eliteFour = eliteFour;
        this.data = new GymData(difficulty, this);
        this.leaderPosition = player == null ? LocalPosition.ZERO : new LocalPosition(player.blockPosition(), player.getXRot(), player.getYRot());
        this.challengerPosition = player == null ? LocalPosition.ZERO : new LocalPosition(player.blockPosition().offset(5, 0, 5), player.getXRot(), player.getYRot());
        this.dimension = player == null ? ConfigurableLevel.of(Level.OVERWORLD) : ConfigurableLevel.of(player.serverLevel());
    }

    /**
     * @return the position of the stage in the challenge, from 0 to 3 for the members and 4 for the champion
     */
    public abstract int ordinal();

    /**
     * @param eliteFour the Elite Four to search
     * @return the stages of the Elite Four that have the same type as this stage
     */
    protected abstract List<? extends EliteFourStage> siblings(EliteFour eliteFour);

    /**
     * @return the text that ends the ID of the stage
     */
    protected abstract String idSuffix();

    @Override
    public boolean hasVirtualPokemon() {
        return this.parent().hasVirtualPokemon();
    }

    @Override
    public boolean hasNpcLeaders() {
        return this.parent().hasNpcLeaders() || this.hasPermanentNpcs();
    }

    @Override
    public boolean hasPermanentNpcs() {
        return this.parent().hasPermanentNpcs();
    }

    @Override
    public boolean isInUse() {
        return this.parent().isInUse(this.ordinal());
    }

    public EliteFour parent() {
        if (this.eliteFour != null) {
            return this.eliteFour;
        }

        for (var eliteFour : AquaGyms.CONFIG.all(EliteFour.class)) {
            if (this.siblings(eliteFour).contains(this)) {
                this.eliteFour = eliteFour;
                break;
            }
        }
        return this.eliteFour;
    }

    @Override
    public String id() {
        return this.parent().id() + "-" + this.data.difficulty().ordinal(true) + this.idSuffix();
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
        return this.teleport(player, this.leaderPosition);
    }

    @Override
    public ServerPlayer teleportToChallengerPos(ServerPlayer player) {
        return this.teleport(player, this.challengerPosition);
    }

    @Override
    public ServerPlayer teleportToSpectatorPos(ServerPlayer player) {
        return this.teleport(player, RandomUtils.element(this.spectatorPositions));
    }

    private ServerPlayer teleport(ServerPlayer player, LocalPosition position) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        gp.setLastLocation();
        PlayerHelper.teleport(player, this.dimension.get(), position);
        return player;
    }

    @Override
    public boolean teleportToWarp(ServerPlayer player) {
        return this.parent().teleportToWarp(player);
    }

    @Override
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

    @Override
    public LocalPosition leaderPosition() {
        return this.leaderPosition;
    }

    public void setLeaderPosition(LocalPosition leaderPosition) {
        this.leaderPosition = leaderPosition;
    }

    @Override
    public LocalPosition challengerPosition() {
        return this.challengerPosition;
    }

    public void setChallengerPosition(LocalPosition challengerPosition) {
        this.challengerPosition = challengerPosition;
    }

    @Override
    public ConfigurableLevel dimension() {
        return this.dimension;
    }

    @Override
    public List<LocalPosition> spectatorPositions() {
        return this.spectatorPositions;
    }
}
