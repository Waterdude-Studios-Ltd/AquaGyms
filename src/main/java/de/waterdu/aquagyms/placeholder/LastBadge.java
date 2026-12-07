package de.waterdu.aquagyms.placeholder;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.rewards.Badge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;


public class LastBadge extends AquaGymsExtension {

    @Override
    public boolean matches(ServerPlayer player, String placeholder) {
        return this.name().equalsIgnoreCase(placeholder);
    }

    @Override
    public String parse(ServerPlayer player, String placeholder, Player p) {
        var badges = p.getBadges();
        if (badges.isEmpty()) {
            return "-";
        }
        var badge = badges.get(badges.size() - 1);
        return badge.gymData().getBadgeNameFormatted().get();
    }

    @Override
    public String name() {
        return "lastbadge";
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public List<String> description() {
        return new ArrayList<>(List.of("Gets the most recent badge obtained"));
    }

    @Override
    public List<String> examples() {
        return new ArrayList<>(List.of("%aquagyms_lastbadge%"));
    }
}
