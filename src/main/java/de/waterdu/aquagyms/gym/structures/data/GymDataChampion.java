package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.gym.EliteFour;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * The champion of an Elite Four.
 */
public final class GymDataChampion extends EliteFourStage {

    public static final int ORDINAL = 4;

    public GymDataChampion() {}

    public GymDataChampion(EliteFour eliteFour, Difficulty difficulty, ServerPlayer player) {
        super(eliteFour, difficulty, player);
    }

    @Override
    public int ordinal() {
        return GymDataChampion.ORDINAL;
    }

    @Override
    public boolean hasPermanentNpcs() {
        return false;
    }

    @Override
    protected List<GymDataChampion> siblings(EliteFour eliteFour) {
        return eliteFour.championData();
    }

    @Override
    protected String idSuffix() {
        return "#C";
    }
}
