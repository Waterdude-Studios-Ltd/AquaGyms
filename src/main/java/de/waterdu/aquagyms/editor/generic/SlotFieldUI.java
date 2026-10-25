package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;
import java.util.Set;

public class SlotFieldUI implements Page {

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(6).setTitle("Slot Field").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        int slot = (int)this.field.get(o);

        for(int i = 0; i < 54; i++) {
            boolean selected = i == slot;
            buttons.add(new Button.Builder()
                    .setName((selected ? ChatFormatting.GREEN : ChatFormatting.RED) + "Slot " + i)
                    .setIndex(i)
                    .addLoreLine(selected ? "Yes" : "No")
                    .addLoreLine("")
                    .addLoreLine(ChatFormatting.DARK_GRAY + "Middle click to go back")
                    .setItem(selected ? Blocks.RED_STAINED_GLASS_PANE : Blocks.LIME_STAINED_GLASS_PANE)
                    .build());
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }

        if(clickState.getButton() == ClickState.MouseButton.MIDDLE) {
            AtlantisUI.open(player, this.parent);
            if(this.clazz != null) {
                AquaGyms.CONFIG.save(this.clazz);
            }
            return;
        }
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        this.field.set(o, index);
        AtlantisUI.open(player, new SlotFieldUI(this));
    }
}
