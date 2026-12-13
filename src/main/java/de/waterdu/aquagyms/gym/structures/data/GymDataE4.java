package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.gym.EliteFour;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * One of the four members of an Elite Four.
 */
public final class GymDataE4 extends EliteFourStage {

    private int ordinal;

    public GymDataE4() {}

    public GymDataE4(EliteFour eliteFour, Difficulty difficulty, int ordinal, ServerPlayer player) {
        super(eliteFour, difficulty, player);
        this.ordinal = ordinal;
    }

    @Override
    public int ordinal() {
        return this.ordinal;
    }

    @Override
    protected List<GymDataE4> siblings(EliteFour eliteFour) {
        return eliteFour.eliteFourData();
    }

    @Override
    protected String idSuffix() {
        return "#E4(" + this.ordinal + ")";
    }
}
