package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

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
        return PageOptions.builder().rows(4).title("Color Field").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);

        ChatFormatting tf = (ChatFormatting)this.field.get(o);

        buttons.collect(Button.builder()
                .name(tf + this.name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + tf.getFriendlyName())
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
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(32)
                .build()
        );
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        switch (index) {
            case 32:
                AtlantisUI.open(player, this.parent);
                if (this.clazz != null) {
                    AquaGyms.CONFIG.save(this.clazz);
                }
                break;
            case 0:
                this.field.set(o, ChatFormatting.BLACK);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 1:
                this.field.set(o, ChatFormatting.DARK_BLUE);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 2:
                this.field.set(o, ChatFormatting.DARK_GREEN);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 3:
                this.field.set(o, ChatFormatting.DARK_AQUA);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 4:
                this.field.set(o, ChatFormatting.DARK_RED);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 5:
                this.field.set(o, ChatFormatting.DARK_PURPLE);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 6:
                this.field.set(o, ChatFormatting.GOLD);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 7:
                this.field.set(o, ChatFormatting.GRAY);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 8:
                this.field.set(o, ChatFormatting.DARK_GRAY);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 10:
                this.field.set(o, ChatFormatting.BLUE);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 11:
                this.field.set(o, ChatFormatting.GREEN);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 12:
                this.field.set(o, ChatFormatting.AQUA);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 13:
                this.field.set(o, ChatFormatting.RED);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 14:
                this.field.set(o, ChatFormatting.LIGHT_PURPLE);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 15:
                this.field.set(o, ChatFormatting.YELLOW);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
            case 16:
                this.field.set(o, ChatFormatting.WHITE);
                AtlantisUI.open(player, new ColorFieldUI(this));
                break;
        }
    }
}
