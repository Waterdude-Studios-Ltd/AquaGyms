package de.waterdu.aquagyms.command;

import com.mojang.brigadier.context.CommandContext;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.command.AtlantisCommand;
import de.waterdu.atlantis.util.entity.PermissionUtils;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.commands.CommandRuntimeException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class FeedTextCommand extends AtlantisCommand {

    @Override
    public String getName() {
        return "feedtext";
    }

    @Override
    public String getUsage(CommandSourceStack sender) {
        return "/feedtext <text>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, CommandSourceStack sender) {
        return true;
    }

    @Override
    public void execute(CommandContext<CommandSourceStack> context, String... args) throws CommandRuntimeException {
        CommandSourceStack sender = context.getSource();

        boolean isAdmin = PermissionUtils.canUse(sender, "aquagyms.admin");
        if(isAdmin) {
            if(sender.getEntity() instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) sender.getEntity();
                StringBuilder builder = new StringBuilder();
                for (String arg : args) {
                    if (builder.length() > 0) {
                        builder.append(" ");
                    }
                    builder.append(arg);
                }
                if(!AquaGyms.TEXT_LISTENER.feedText(PlayerReference.get(player), builder.toString())) {
                    this.send(sender, Config.negative("notEditing"));
                }
            } else {
                this.send(sender, Config.negative("notAPlayer"));
            }
        } else {
            this.send(sender, Config.negative("noPermission"));
        }
    }
}
