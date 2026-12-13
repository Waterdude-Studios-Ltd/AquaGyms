package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.java.ReflectionUtils;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;

public final class SlotFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;

    public SlotFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
    }

    public SlotFieldUI(String name, Page parent, Object instance, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
    }

    public SlotFieldUI(SlotFieldUI copy) {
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
                .title("Slot Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        var slot = (int) ReflectionUtils.read(this.field, o);

        for (var i = 0; i < 54; i++) {
            var index = i;
            var selected = i == slot;
            buttons.collect(new Button.Builder()
                    .name((selected ? "<green>" : "<red>") + "Slot " + i)
                    .index(i)
                    .loreLine(selected ? "Yes" : "No")
                    .loreLine("")
                    .loreLine("<dark_gray>Middle click to go back")
                    .item(selected ? Blocks.RED_STAINED_GLASS_PANE : Blocks.LIME_STAINED_GLASS_PANE)
                    .sync()
                    .onClick(click -> this.selectSlot(player, click, index))
                    .build()
            );
        }
    }

    private void selectSlot(PlayerReference player, Click click, int index) {
        if (click.button().isMiddle()) {
            AtlantisUI.open(player, this.parent);
            if (this.clazz != null) {
                AquaGyms.CONFIG.save(this.clazz);
            }
            return;
        }

        var o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        ReflectionUtils.write(this.field, o, index);
        AtlantisUI.open(player, new SlotFieldUI(this));
    }
}
