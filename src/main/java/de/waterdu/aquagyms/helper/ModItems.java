package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Picks config defaults that exist in whichever Pokémon mod is installed.
 */
public final class ModItems {

    public static final String PIXELMON = "pixelmon";
    public static final String COBBLEMON = "cobblemon";

    private ModItems() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    public static boolean isPixelmon() {
        return Mods.isPresent(ModItems.PIXELMON);
    }

    public static boolean isCobblemon() {
        return !ModItems.isPixelmon() && Mods.isPresent(ModItems.COBBLEMON);
    }

    /**
     * The installed Pokémon mod's namespace, or {@code minecraft} if there is none.
     */
    public static String namespace() {
        return ModItems.isPixelmon() ? ModItems.PIXELMON : ModItems.isCobblemon() ? ModItems.COBBLEMON : "minecraft";
    }

    /**
     * Picks the item id for the installed mod. A null id means the mod has no equivalent, so the vanilla item is used.
     */
    public static String id(@Nullable String pixelmon, @Nullable String cobblemon, String vanilla) {
        if (pixelmon != null && ModItems.isPixelmon()) {
            return pixelmon;
        }
        if (cobblemon != null && ModItems.isCobblemon()) {
            return cobblemon;
        }
        return vanilla;
    }

    public static ConfigurableItemStack pick(@Nullable String pixelmon, @Nullable String cobblemon, String vanilla) {
        return ConfigurableItemStack.of(ModItems.id(pixelmon, cobblemon, vanilla));
    }

    /**
     * Picks an item both mods have under the same name, such as {@code rare_candy}.
     */
    public static ConfigurableItemStack shared(String path, String vanilla) {
        return ModItems.pick(ModItems.PIXELMON + ":" + path, ModItems.COBBLEMON + ":" + path, vanilla);
    }
}
