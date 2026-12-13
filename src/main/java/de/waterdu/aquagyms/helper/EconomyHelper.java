package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.proxy.delegate.EconomyDelegate;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.java.ExceptionUtils;
import net.minecraft.server.level.ServerPlayer;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fees through whichever economy is installed. Without one, fees are free.
 */
public final class EconomyHelper {

    private static final Map<UUID, BigDecimal> BALANCES = new ConcurrentHashMap<>();

    private EconomyHelper() {
        ExceptionUtils.throwCannotInstantiateClassException();
    }

    public static boolean isAvailable() {
        return Mods.isDelegatePresent(EconomyDelegate.class);
    }

    /**
     * Takes the amount from the player. The future completes with whether it was paid, on any thread.
     */
    public static CompletableFuture<Boolean> withdraw(ServerPlayer player, int amount) {
        if (amount <= 0 || !EconomyHelper.isAvailable()) {
            return CompletableFuture.completedFuture(true);
        }

        return Mods.economy().withdraw(PlayerReference.get(player), BigDecimal.valueOf(amount)).thenApply(result -> {
            BALANCES.remove(player.getUUID());
            return result.successful();
        });
    }

    public static CompletableFuture<Boolean> deposit(ServerPlayer player, int amount) {
        if (amount <= 0 || !EconomyHelper.isAvailable()) {
            return CompletableFuture.completedFuture(true);
        }

        return Mods.economy().deposit(PlayerReference.get(player), BigDecimal.valueOf(amount)).thenApply(result -> {
            BALANCES.remove(player.getUUID());
            return result.successful();
        });
    }

    /**
     * Whether the player could afford the amount when their balance was last checked, for showing in menus. The
     * balance is refreshed in the background, and an unknown balance counts as affordable; {@link #withdraw} makes
     * the real check.
     */
    public static boolean canProbablyAfford(ServerPlayer player, int amount) {
        if (amount <= 0 || !EconomyHelper.isAvailable()) {
            return true;
        }

        Mods.economy().balance(PlayerReference.get(player)).thenAccept(balance -> BALANCES.put(player.getUUID(), balance));
        var balance = BALANCES.get(player.getUUID());
        return balance == null || balance.compareTo(BigDecimal.valueOf(amount)) >= 0;
    }
}
