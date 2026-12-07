package de.waterdu.aquagyms.placeholder;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.rewards.Badge;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class LastBadge extends AquaGymsExtension {

    @Override
    public boolean matches(ServerPlayer player, String placeholder) {
        return this.name().equalsIgnoreCase(placeholder);
    }

    @Override
    public String parse(ServerPlayer player, String placeholder, Player p) {
        List<Badge> badges = p.getBadges();
        if (badges.isEmpty()) {
            return "-";
        }
        Badge badge = badges.get(badges.size() - 1);
        return badge.getGymData().getBadgeNameFormatted().get();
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
        return Lists.newArrayList("Gets the most recent badge obtained");
    }

    @Override
    public List<String> examples() {
        return Lists.newArrayList("%aquagyms_lastbadge%");
    }
}
