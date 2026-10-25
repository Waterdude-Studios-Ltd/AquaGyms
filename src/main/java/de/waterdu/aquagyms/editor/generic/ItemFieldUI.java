package de.waterdu.aquagyms.editor.generic;

import com.google.common.collect.ImmutableList;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.file.datatypes.Configuration;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

public class ItemFieldUI implements Page {

    private final String name;
    private final Page parent;
    private final Class<? extends Configuration> clazz;
    private final Object instance;
    private final Field field;
    private int page;

    public ItemFieldUI(String name, Page parent, Class<? extends Configuration> clazz, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = clazz;
        this.instance = null;
        this.field = field;
        this.page = 0;
    }

    public ItemFieldUI(String name, Page parent, Object instance, Field field) {
        this.name = name;
        this.parent = parent;
        this.clazz = null;
        this.instance = instance;
        this.field = field;
        this.page = 0;
    }

    public ItemFieldUI(ItemFieldUI copy, int page) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.clazz = copy.clazz;
        this.instance = copy.instance;
        this.field = copy.field;
        this.page = page;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(4).setTitle("Item Field").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);

        ParsedItemStack item = (ParsedItemStack)this.field.get(o);
        Item selected = item.stack().getItem();
        
        buttons.add(Button.of(ChatFormatting.AQUA + this.name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + item.originalString(), new ItemStack(selected), 30).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 32).build());

        buttons.add(Button.of(ChatFormatting.BLUE + "Next Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 35).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Prev Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 27).build());

        List<Item> allItems = ImmutableList.copyOf(ForgeRegistries.ITEMS);

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        int count = allItems.size() - 1;
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = 0;
        }
        if(this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            buttons.add(Button.builder().setItem(allItems.get(index + 1)).setStackOverride(true).setIndex(i).build());
            index++;
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        if(index == 32) {
            AtlantisUI.open(player, this.parent);
            if(this.clazz != null) {
                AquaGyms.CONFIG.save(this.clazz);
            }
        } else if(index == 27) {
            AtlantisUI.open(player, new ItemFieldUI(this, this.page - 1));
        } else if(index == 35) {
            AtlantisUI.open(player, new ItemFieldUI(this, this.page + 1));
        } else if(index <= size - 1) {
            List<Item> allItems = ImmutableList.copyOf(ForgeRegistries.ITEMS);
            int i = (this.page * size) + index;
            if(i >= 0 && i < allItems.size() - 1) {
                Item item = allItems.get(i + 1);
                Object o = this.instance != null ? this.instance : AquaGyms.CONFIG.get(this.clazz);
                this.field.set(o, ParsedItemStack.of(item));
                AtlantisUI.open(player, new ItemFieldUI(this, this.page));
            }
        }
    }
}
