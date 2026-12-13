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

public final class Category implements ItemFields {

    private UUID uuid;
    private Text name;
    private String color;
    private ConfigurableItemStack displayItem = ConfigurableItemStack.of("pixelmon:poke_ball");
    private int displayIndex = 0;
    private boolean gym;
    private boolean e4;

    public Category() {}

    public Category(String name, String color, int displayIndex) {
        this.uuid = UUID.randomUUID();
        this.name = Immutable.of(name);
        this.color = color;
        this.displayIndex = displayIndex;
        this.gym = true;
        this.e4 = true;
    }

    public Text name() {
        return this.name.immutable().prepend(this.color);
    }

    public Text nameNoFormatting() {
        return this.name.immutable();
    }

    public ItemStack generateDisplayItem() {
        var item = this.itemField(0);
        if (item != null) {
            var stack = new ItemStack(item);
            ItemUtils.setDisplayName(stack, this.name());
            return stack;
        }
        TridentLogger.error("Invalid category item {}", this.displayItem);
        return ItemStack.EMPTY;
    }

    @Override
    public int itemFieldCount() {
        return 1;
    }

    @Override
    public Item itemField(int ordinal) {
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
