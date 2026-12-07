package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;

public class NumericalFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;
    private final int[] modifiers;

    public NumericalFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field, int... modifiers) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
        this.modifiers = modifiers;
    }

    public NumericalFieldUI(String name, Page parent, Object instance, Field field, int... modifiers) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
        this.modifiers = modifiers;
    }

    public NumericalFieldUI(NumericalFieldUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.clazz = copy.clazz;
        this.instance = copy.instance;
        this.field = copy.field;
        this.modifiers = copy.modifiers;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(4)
                .title("Numerical Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        
        buttons.collect(Button.builder()
                .name(ChatFormatting.YELLOW + this.name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.field.get(o))
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(13)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "-" + this.modifiers[0])
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(12)
                .sync()
                .onClick(click -> this.modify(player, 12))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "-" + this.modifiers[1])
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(11)
                .sync()
                .onClick(click -> this.modify(player, 11))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "-" + this.modifiers[2])
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(10)
                .sync()
                .onClick(click -> this.modify(player, 10))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "+" + this.modifiers[0])
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(14)
                .sync()
                .onClick(click -> this.modify(player, 14))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "+" + this.modifiers[1])
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(15)
                .sync()
                .onClick(click -> this.modify(player, 15))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "+" + this.modifiers[2])
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(16)
                .sync()
                .onClick(click -> this.modify(player, 16))
                .build()
        );
        buttons.collect(Buttons.saveAndGoBack(22).sync().onClick(click -> this.save(player)));
    }

    private void save(PlayerReference player) {
        AtlantisUI.open(player, this.parent);
        if (this.clazz != null) {
            AquaGyms.CONFIG.save(this.clazz);
        }
    }

    @SneakyThrows
    private void modify(PlayerReference player, int slot) {
        int sign = slot > 12 ? 1 : -1;
        int modifier;
        if (slot == 10 || slot == 16) {
            modifier = this.modifiers[2];
        } else if (slot == 11 || slot == 15) {
            modifier = this.modifiers[1];
        } else {
            modifier = this.modifiers[0];
        }

        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        int v = 0;
        if (this.field.getType().getSimpleName().equalsIgnoreCase("integer") || this.field.getType().getSimpleName().equalsIgnoreCase("int")) {
            v = (int)this.field.get(o) + (modifier * sign);
            this.field.set(o, v);
        } else if (this.field.getType().getSimpleName().equalsIgnoreCase("short")) {
            v = (short)this.field.get(o) + (modifier * sign);
            this.field.set(o, (short)v);
        } else if (this.field.getType().getSimpleName().equalsIgnoreCase("long")) {
            v = (int)this.field.get(o) + (modifier * sign);
            this.field.set(o, (long)v);
        }

        AtlantisUI.open(player, new NumericalFieldUI(this));
    }
}
