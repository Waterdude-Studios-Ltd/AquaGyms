package de.waterdu.aquagyms.editor.generic;

import com.google.common.collect.ImmutableList;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.java.ReflectionUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.lang.reflect.Field;
import java.util.List;

public final class ItemFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;

    public ItemFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
    }

    public ItemFieldUI(String name, Page parent, Object instance, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(4)
                .title("Item Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);

        var item = (ConfigurableItemStack) ReflectionUtils.read(this.field, o);
        var selected = item.stack().getItem();
        
        buttons.collect(Button.builder()
                .name("<aqua>" + this.name)
                .lore("<gray>" + item.originalString())
                .item(selected)
                .index(30)
                .build()
        );
        buttons.collect(Buttons.saveAndGoBack(32).sync().onClick(click -> this.save(player)));

        buttons.collect(Buttons.editorNextPage(35).nextPage());
        buttons.collect(Buttons.editorPreviousPage(27).prevPage());

        List<Item> allItems = ImmutableList.copyOf(BuiltInRegistries.ITEM);
        var size = 9 * (this.options(player).rows() - 1);
        Buttons.paged(buttons, allItems.subList(1, allItems.size()), size, (choice, slot) -> Button.builder()
                .item(choice)
                .stackOverride(true)
                .index(slot)
                .sync()
                .onClick(click -> this.selectItem(player, choice))
        );
    }

    private void save(PlayerReference player) {
        AtlantisUI.open(player, this.parent);
        if (this.clazz != null) {
            AquaGyms.CONFIG.save(this.clazz);
        }
    }

    private void selectItem(PlayerReference player, Item item) {
        var o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
        ReflectionUtils.write(this.field, o, ConfigurableItemStack.of(item));
        AtlantisUI.update(player, this);
    }
}
