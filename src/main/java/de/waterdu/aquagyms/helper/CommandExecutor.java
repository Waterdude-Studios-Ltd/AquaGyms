package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class CommandExecutor {

    private CommandExecutor() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static void run(RewardCommand rc, boolean repeat, Player player, GymData data, ServerPlayer leader) {
        var server = ServerUtils.server();
        if (rc != null && (!repeat || rc.getRepeat())) {
            if (rc.command() != null && !rc.command().isEmpty()) {
                var command = rc.command().replace("@p", player.getName());
                if (data != null) {
                    command = command.replace("@g", data.getParent().name());
                }
                if (leader != null) {
                    command = command.replace("@l", leader.getName().getString());
                }
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
            }
            if (rc.message() != null && !rc.message().isEmpty()) {
                player.send(Config.format("prefixNeutral").append(rc.message()));
            }
        }
    }
}
