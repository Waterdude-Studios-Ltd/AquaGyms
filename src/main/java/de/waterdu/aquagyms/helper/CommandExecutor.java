package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.server.level.ServerPlayer;

public final class CommandExecutor {

    private CommandExecutor() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static void run(RewardCommand rc, boolean repeat, Player player, GymData data, ServerPlayer leader) {
        var server = ServerUtils.server();
        if (rc != null && (!repeat || rc.repeat())) {
            if (rc.command() != null && !rc.command().isEmpty()) {
                var command = rc.command().replace("@p", player.name());
                if (data != null) {
                    command = command.replace("@g", data.parent().name());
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
