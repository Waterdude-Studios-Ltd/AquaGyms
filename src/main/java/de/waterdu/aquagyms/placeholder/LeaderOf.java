package de.waterdu.aquagyms.placeholder;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class LeaderOf extends AquaGymsExtension {

    @Override
    public boolean matches(ServerPlayer player, String placeholder) {
        return this.name().equalsIgnoreCase(placeholder);
    }

    @Override
    public String parse(ServerPlayer player, String placeholder, Player p) {
        List<GymData> leaderOf = p.getLeaderOf();
        if (leaderOf.isEmpty()) {
            return "-";
        } else {
            StringBuilder builder = new StringBuilder();
            for (GymData data : leaderOf) {
                if (builder.length() > 0) {
                    builder.append(", ");
                }
                builder.append(data.getVenueName().get());
            }
            return builder.toString();
        }
    }

    @Override
    public String name() {
        return "leaderof";
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public List<String> description() {
        return Lists.newArrayList("Gets gyms the player is a leader of");
    }

    @Override
    public List<String> examples() {
        return Lists.newArrayList("%aquagyms_leaderof%");
    }
}
