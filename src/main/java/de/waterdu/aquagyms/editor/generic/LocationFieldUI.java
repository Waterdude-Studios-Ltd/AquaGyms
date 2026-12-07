package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Position;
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

public class LocationFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;

    public LocationFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
    }

    public LocationFieldUI(String name, Page parent, Object instance, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
    }

    public LocationFieldUI(LocationFieldUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.clazz = copy.clazz;
        this.instance = copy.instance;
        this.field = copy.field;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().title("Location Field").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        

        Position pos = (Position)this.field.get(o);

        buttons.collect(this.getLocationButton(this.name, pos, 14));

        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Set")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to snap to grid")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(10)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(12)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(16)
                .build()
        );
    }

    private Button getLocationButton(String name, Position value, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()))
                .item(new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE))
                .index(index)
                .build();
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
            case 16:
                AtlantisUI.open(player, this.parent);
                if (this.clazz != null) {
                    AquaGyms.CONFIG.save(this.clazz);
                }
                break;
            case 10:
                this.field.set(o, new Position(player.entityDirect(), click.style().isShift()));
                AtlantisUI.open(player, new LocationFieldUI(this));
                break;
            case 12:
                this.field.set(o, null);
                AtlantisUI.open(player, new LocationFieldUI(this));
                break;
        }
    }
}
