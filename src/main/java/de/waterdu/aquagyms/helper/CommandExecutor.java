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
        MinecraftServer server = ServerUtils.server();
        if (rc != null && (!repeat || rc.getRepeat())) {
            if (rc.getCommand() != null && !rc.getCommand().isEmpty()) {
                String command = rc.getCommand().replace("@p", player.getName());
                if (data != null) {
                    command = command.replace("@g", data.getParent().getName());
                }
                if (leader != null) {
                    command = command.replace("@l", leader.getName().getString());
                }
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
            }
            if (rc.getMessage() != null && !rc.getMessage().isEmpty()) {
                player.send(Config.format("prefixNeutral").append(rc.getMessage()));
            }
        }
    }
}
