package de.waterdu.aquagyms.command;

import com.mojang.brigadier.context.CommandContext;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.permission.PermissionDefault;
import de.waterdu.atlantis.permission.Permissions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.server.ArgumentCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public final class FeedTextCommand extends ArgumentCommand {

    @Override
    public String name() {
        return "feedtext";
    }

    @Override
    public void execute(CommandContext<CommandSourceStack> context, String... args) {
        var sender = context.getSource();

        var isAdmin = Permissions.check(sender, "aquagyms.admin", PermissionDefault.GAMEMASTER);
        if (isAdmin) {
            if (sender.getEntity() instanceof ServerPlayer) {
                var player = (ServerPlayer) sender.getEntity();
                var builder = new StringBuilder();
                for (var arg : args) {
                    if (builder.length() > 0) {
                        builder.append(" ");
                    }
                    builder.append(arg);
                }
                if (!AquaGyms.TEXT_LISTENER.feedText(PlayerReference.get(player), builder.toString())) {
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
