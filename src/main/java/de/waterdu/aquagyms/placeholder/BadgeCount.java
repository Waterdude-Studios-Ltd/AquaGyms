package de.waterdu.aquagyms.placeholder;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.file.Player;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class BadgeCount extends AquaGymsExtension {

    @Override
    public boolean matches(ServerPlayer player, String placeholder) {
        return this.name().equalsIgnoreCase(placeholder);
    }

    @Override
    public String parse(ServerPlayer player, String placeholder, Player p) {
        return String.valueOf(p.getBadges().size());
    }

    @Override
    public String name() {
        return "badgecount";
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public List<String> description() {
        return Lists.newArrayList("Gets the number of badges obtained");
    }

    @Override
    public List<String> examples() {
        return Lists.newArrayList("%aquagyms_badgecount%");
    }
}
