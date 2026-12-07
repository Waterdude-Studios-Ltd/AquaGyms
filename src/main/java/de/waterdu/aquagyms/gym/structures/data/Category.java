package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.file.interfaces.ItemFields;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.ItemUtils;
import de.waterdu.atlantis.util.text.Text.Immutable;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public class Category implements ItemFields {

    public UUID uuid;
    public Text name;
    public String color;
    public ConfigurableItemStack displayItem = ConfigurableItemStack.of("pixelmon:poke_ball");
    public int displayIndex = 0;
    public boolean gym;
    public boolean e4;

    public Category() {}

    public Category(String name, String color, int displayIndex) {
        this.uuid = UUID.randomUUID();
        this.name = Immutable.of(name);
        this.color = color;
        this.displayIndex = displayIndex;
        this.gym = true;
        this.e4 = true;
    }

    public Text getName() {
        return this.name.immutable().prepend(this.color);
    }

    public Text getNameNoFormatting() {
        return this.name.immutable();
    }

    public ItemStack generateDisplayItem() {
        var item = this.getItemField(0);
        if (item != null) {
            var stack = new ItemStack(item);
            ItemUtils.setDisplayName(stack, this.getName());
            return stack;
        }
        TridentLogger.error("Invalid categoryID item {}", this.displayItem);
        return ItemStack.EMPTY;
    }

    @Override
    public int getItemFieldCount() {
        return 1;
    }

    @Override
    public Item getItemField(int ordinal) {
        return this.displayItem.stack().getItem();
    }

    @Override
    public void setItemField(int ordinal, Item item) {
        this.displayItem = ConfigurableItemStack.of(item);
    }

    public UUID uuid() {
        return this.uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String color() {
        return this.color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public ConfigurableItemStack displayItem() {
        return this.displayItem;
    }

    public int displayIndex() {
        return this.displayIndex;
    }

    public void setDisplayIndex(int displayIndex) {
        this.displayIndex = displayIndex;
    }

    public boolean isGym() {
        return this.gym;
    }

    public void setGym(boolean gym) {
        this.gym = gym;
    }

    public boolean isE4() {
        return this.e4;
    }

    public void setE4(boolean e4) {
        this.e4 = e4;
    }
}
