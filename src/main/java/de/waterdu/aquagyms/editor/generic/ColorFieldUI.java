package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;

public class ColorFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;

    public ColorFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
    }

    public ColorFieldUI(String name, Page parent, Object instance, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
    }

    public ColorFieldUI(ColorFieldUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.clazz = copy.clazz;
        this.instance = copy.instance;
        this.field = copy.field;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(4)
                .title("Color Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);

        ChatFormatting tf = (ChatFormatting)this.field.get(o);

        buttons.collect(Button.builder()
                .name(tf + this.name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + tf.getFriendlyName())
                .item(new ItemStack(GuiHelper.getWoolForMetadata(tf.getMetadata())))
                .index(30)
                .build()
        );

        ChatFormatting[] values = ChatFormatting.values();
        for (int i = 0; i < 16; i++) {
            int index = i + (i > 8 ? 1 : 0);
            ChatFormatting color = values[i];
            buttons.collect(Button.builder()
                    .name(color + color.getFriendlyName())
                    .item(new ItemStack(GuiHelper.getWoolForMetadata(color.getMetadata())))
                    .index(index)
                    .sync()
                    .onClick(click -> this.selectColour(player, color))
                    .build()
            );
        }

        buttons.collect(Buttons.saveAndGoBack(32).sync().onClick(click -> this.saveAndGoBack(player)));
    }

    private void saveAndGoBack(PlayerReference player) {
        AtlantisUI.open(player, this.parent);
        if (this.clazz != null) {
            AquaGyms.CONFIG.save(this.clazz);
        }
    }

    @SneakyThrows
    private void selectColour(PlayerReference player, ChatFormatting colour) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        this.field.set(o, colour);
        AtlantisUI.open(player, new ColorFieldUI(this));
    }
}
