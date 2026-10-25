package de.waterdu.aquagyms.file.interfaces;

import net.minecraft.world.item.Item;

public interface ItemFields {
    
    int getItemFieldCount();
    Item getItemField(int ordinal);
    void setItemField(int ordinal, Item item);
}
