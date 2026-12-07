package de.waterdu.aquagyms.placeholder;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;


public class LeaderOf extends AquaGymsExtension {

    @Override
    public boolean matches(ServerPlayer player, String placeholder) {
        return this.name().equalsIgnoreCase(placeholder);
    }

    @Override
    public String parse(ServerPlayer player, String placeholder, Player p) {
        var leaderOf = p.getLeaderOf();
        if (leaderOf.isEmpty()) {
            return "-";
        } else {
            var builder = new StringBuilder();
            for (var data : leaderOf) {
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
        return new ArrayList<>(List.of("Gets gyms the player is a leader of"));
    }

    @Override
    public List<String> examples() {
        return new ArrayList<>(List.of("%aquagyms_leaderof%"));
    }
}
