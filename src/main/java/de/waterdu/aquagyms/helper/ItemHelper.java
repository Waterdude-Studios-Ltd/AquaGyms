package de.waterdu.aquagyms.helper;

import de.waterdu.atlantis.util.item.ParsedItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemHelper {

    private ItemHelper() {
        throw new IllegalStateException("Cannot instantiate this class");
    }

    @Deprecated
    public static ItemStack getStackFromString(ParsedItemStack item, Block unused) {
        return item.newStack();
    }

    @Deprecated
    public static ItemStack getStackFromString(ParsedItemStack item, Item unused) {
        return item.newStack();
    }
}
