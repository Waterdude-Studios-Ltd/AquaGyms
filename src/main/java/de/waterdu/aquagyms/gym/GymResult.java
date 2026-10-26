package de.waterdu.aquagyms.gym;

import de.waterdu.atlantis.mod.wrapper.pokemon.battle.UBattleResult;
import org.jspecify.annotations.Nullable;

/**
 * A gym battle's result from one side's point of view.
 */
public enum GymResult {

    VICTORY,
    DEFEAT,
    DRAW,
    FLEE,
    ;

    public static GymResult of(@Nullable UBattleResult<?> result) {
        if (result == null || result.isDraw()) {
            return GymResult.DRAW;
        }
        if (result.isVictory()) {
            return GymResult.VICTORY;
        }
        return result.isFlee() ? GymResult.FLEE : GymResult.DEFEAT;
    }
}
