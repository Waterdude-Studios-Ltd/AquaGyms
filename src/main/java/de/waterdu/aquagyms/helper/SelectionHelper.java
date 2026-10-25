package de.waterdu.aquagyms.helper;

import com.pixelmonmod.pixelmon.battles.api.rules.BattleRules;
import com.pixelmonmod.pixelmon.battles.api.rules.teamselection.TeamSelection;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.api.GymBattleProperty;

import java.lang.reflect.Field;

public class SelectionHelper {

    private static Field RULES_FIELD = null;
    private static Field CLOSEABLE_FIELD = null;
    static {
        try {
            SelectionHelper.RULES_FIELD = TeamSelection.class.getDeclaredField("rules");
            SelectionHelper.CLOSEABLE_FIELD = TeamSelection.class.getDeclaredField("closeable");
            SelectionHelper.RULES_FIELD.setAccessible(true);
            SelectionHelper.CLOSEABLE_FIELD.setAccessible(true);
        } catch (Exception e) {
            AquaGyms.LOG.error("Failed to setup SelectionHelper!");
            e.printStackTrace();
        }
    }

    private SelectionHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static void bootstrap() {
        // noop
    }

    public static void preventCloseIfGymBattle(TeamSelection selection) {
        if(SelectionHelper.RULES_FIELD != null && SelectionHelper.CLOSEABLE_FIELD != null) {
            try {
                BattleRules rules = (BattleRules) SelectionHelper.RULES_FIELD.get(selection);
                if(rules.get(GymBattleProperty.PROPERTY).orElse(false)) {
                    SelectionHelper.CLOSEABLE_FIELD.set(selection, false);
                }
            } catch (IllegalArgumentException | IllegalAccessException ignored) {
                // unreachable
            }
        }
    }
}
