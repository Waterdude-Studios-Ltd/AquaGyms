package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;

public class SlotListFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;

    public SlotListFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
    }

    public SlotListFieldUI(String name, Page parent, Object instance, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
    }

    public SlotListFieldUI(SlotListFieldUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.clazz = copy.clazz;
        this.instance = copy.instance;
        this.field = copy.field;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Slot List Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        ArrayList<Integer> al = (ArrayList<Integer>)this.field.get(o);

        for (int i = 0; i < 54; i++) {
            boolean selected = al.contains(i);
            int slot = i;
            buttons.collect(new Button.Builder()
                    .name((selected ? ChatFormatting.GREEN : ChatFormatting.RED) + "Slot " + i)
                    .index(i)
                    .loreLine(selected ? "Yes" : "No")
                    .loreLine("")
                    .loreLine(ChatFormatting.DARK_GRAY + "Middle click to go back")
                    .item(selected ? Blocks.LIME_STAINED_GLASS_PANE : Blocks.RED_STAINED_GLASS_PANE)
                    .sync()
                    .onClick(click -> this.clickSlot(player, click, slot))
                    .build()
            );
        }
    }

    @SneakyThrows
    private void clickSlot(PlayerReference player, Click click, int index) {
        if (click.button().isMiddle()) {
            this.goBack(player);
            return;
        }

        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        ArrayList<Integer> al = (ArrayList<Integer>)this.field.get(o);
        if (al.contains(index)) {
            al.removeIf(i -> i == index);
        } else {
            al.removeIf(i -> i == index);
            al.add(index);
        }

        al.sort(Comparator.comparingInt(Integer::intValue));
        AtlantisUI.open(player, new SlotListFieldUI(this));
    }

    private void goBack(PlayerReference player) {
        AtlantisUI.open(player, this.parent);
        if (this.clazz != null) {
            AquaGyms.CONFIG.save(this.clazz);
        }
    }
}
