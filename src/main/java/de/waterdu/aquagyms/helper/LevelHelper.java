package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.level.LevelUtils;
import net.minecraft.server.level.ServerLevel;

public class LevelHelper {

    private LevelHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static ServerLevel getWorldOrOverworld(ConfigurableLevel dimension) {
        ServerLevel world = dimension.get();
        if (world == null) {
            return LevelUtils.overworld();
        } else {
            return world;
        }
    }
}
