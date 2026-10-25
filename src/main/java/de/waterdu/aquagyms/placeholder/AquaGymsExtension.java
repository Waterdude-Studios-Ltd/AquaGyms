package de.waterdu.aquagyms.placeholder;

import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.util.placeholder.AtlantisPlaceholderExtension;
import net.minecraft.server.level.ServerPlayer;

public abstract class AquaGymsExtension implements AtlantisPlaceholderExtension<ServerPlayer> {

    @Override
    public String parse(ServerPlayer player, String placeholder) {
        return this.parse(player, placeholder, Config.player(player).getNow(null));
    }

    public abstract String parse(ServerPlayer player, String placeholder, Player p);
}
