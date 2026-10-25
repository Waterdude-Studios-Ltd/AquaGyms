package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.level.LazyLevel;
import de.waterdu.atlantis.util.level.LevelUtils;
import net.minecraft.server.level.ServerLevel;

public class LevelHelper {

    private LevelHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static ServerLevel getWorldOrOverworld(LazyLevel dimension) {
        ServerLevel world = dimension.getLevel();
        if(world == null) {
            return LevelUtils.overworld();
        } else {
            return world;
        }
    }
}
