package de.waterdu.aquagyms.placeholder;

import de.waterdu.aquagyms.file.Player;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

public final class BadgeCount extends AquaGymsExtension {

    @Override
    public boolean matches(ServerPlayer player, String placeholder) {
        return this.name().equalsIgnoreCase(placeholder);
    }

    @Override
    public String parse(ServerPlayer player, String placeholder, Player p) {
        return String.valueOf(p.badges().size());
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
        return new ArrayList<>(List.of("Gets the number of badges obtained"));
    }

    @Override
    public List<String> examples() {
        return new ArrayList<>(List.of("%aquagyms_badgecount%"));
    }
}
