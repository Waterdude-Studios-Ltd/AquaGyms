package de.waterdu.aquagyms.file.interfaces;

import net.minecraft.world.item.Item;

public interface ItemFields {
    
    int itemFieldCount();
    Item itemField(int ordinal);
    void setItemField(int ordinal, Item item);
}
