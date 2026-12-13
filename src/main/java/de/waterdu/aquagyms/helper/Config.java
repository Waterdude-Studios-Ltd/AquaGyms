package de.waterdu.aquagyms.helper;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Messages;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class Config {

    private Config() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static Settings settings() {
        return AquaGyms.CONFIG.get(Settings.class);
    }
    
    public static Text format(String key, Object... args) {
        return AquaGyms.CONFIG.format(Messages.class, key, args);
    }
    
    public static Text negative(String key, Object... args) {
        return Config.format("prefixNegative").append(Config.format(key, args));
    }

    public static Text neutral(String key, Object... args) {
        return Config.format("prefixNeutral").append(Config.format(key, args));
    }

    public static Text positive(String key, Object... args) {
        return Config.format("prefixPositive").append(Config.format(key, args));
    }
    
    public static CompletableFuture<Player> player(UUID uuid) {
        return AquaGyms.CONFIG.get(Player.class, uuid);
    }
    
    public static CompletableFuture<Player> player(String name) {
        return AquaGyms.CONFIG.get(Player.class, name);
    }
    
    public static CompletableFuture<Player> player(ServerPlayer player) {
        return AquaGyms.CONFIG.get(Player.class, player);
    }
    
    public static void player(Player player) {
        AquaGyms.CONFIG.put(Player.class, player);
    }
}
