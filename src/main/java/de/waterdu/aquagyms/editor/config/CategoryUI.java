package de.waterdu.aquagyms.editor.config;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class CategoryUI implements Page {

    private final int page;
    private final Category selection;

    public CategoryUI(int page, Category selection) {
        this.page = page;
        this.selection = selection;
    }

    public CategoryUI(CategoryUI copy) {
        this.page = copy.page;
        this.selection = copy.selection;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(4).title("Category Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Settings config = Config.settings();

        if (this.selection == null) {
            int i = 0;
            for (Category category : config.getCategories()) {
                buttons.collect(Button.builder()
                        .name(category.getName())
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Display Index: " + ChatFormatting.GRAY + category.getDisplayIndex())
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Gyms: " + ChatFormatting.GRAY + (category.isGym() ? "Yes" : "No"))
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Elite Fours: " + ChatFormatting.GRAY + (category.isE4() ? "Yes" : "No"))
                        .item(new ItemStack(category.getItemField(0)))
                        .index(i++)
                        .build()
                );
            }
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Category")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(30)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Save and Go Back")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(32)
                    .build()
            );
        } else {
            buttons.collect(Button.builder()
                    .name(this.selection.getName())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to rename")
                    .item(new ItemStack(this.selection.getItemField(0)))
                    .index(10)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(this.selection.getColor() + this.selection.getColor().getFriendlyName())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle")
                    .item(new ItemStack(GuiHelper.getWoolForMetadata(this.selection.getColor().getMetadata())))
                    .index(11)
                    .build()
            );
            buttons.collect(this.getItemButton("Display Item", this.selection.getDisplayItem(), 12));
            buttons.collect(Button.builder()
                    .name(ChatFormatting.YELLOW + "Display Index: " + ChatFormatting.GRAY + this.selection.getDisplayIndex())
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1")
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -1")
                    .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                    .index(19)
                    .build()
            );
            buttons.collect(this.getBooleanButton("Gym Category", this.selection.isGym(), 20));
            buttons.collect(this.getBooleanButton("Elite Four Category", this.selection.isE4(), 21));

            if (config.categories.size() > 1) {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.RED + "Delete and Go Back")
                        .blankLoreLine()
                        .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click")
                        .item(new ItemStack(Blocks.BARRIER))
                        .index(16)
                        .build()
                );
            } else {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.DARK_GRAY + "Can't delete a lone category!")
                        .item(new ItemStack(Blocks.BARRIER))
                        .index(16)
                        .build()
                );
            }
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Save and Go Back")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(25)
                    .build()
            );
        }
    }

    private Button getItemButton(String name, ConfigurableItemStack value, int index) {
        Item selected = value.stack().getItem();
        if (selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }
        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString())
                .item(new ItemStack(selected))
                .index(index)
                .build();
    }

    private Button getBooleanButton(String name, boolean value, int index) {
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"))
                .item(new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE))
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
        Settings config = Config.settings();
        if (this.selection == null) {
            if (index == 32) {
                AtlantisUI.open(player, new ConfigUI(this.page));
            } else if (index == 30) {
                config.getCategories().add(new Category("New Category", ChatFormatting.WHITE, -1));
                AquaGyms.CONFIG.save(Settings.class);
                AtlantisUI.open(player, new CategoryUI(this));
            }
            else {
                List<Category> categories = config.getCategories();
                if (index >= 0 && index < categories.size()) {
                    AtlantisUI.open(player, new CategoryUI(this.page, categories.get(index)));
                }
            }
        } else {
            switch (index) {
                case 10:
                    AquaGyms.TEXT_LISTENER.put(player, this.selection, this.selection.getClass().getDeclaredField("name"), this);
                    break;
                case 11:
                    this.selection.setColor(this.selection.getColor().getNext());
                    AtlantisUI.open(player, new CategoryUI(this));
                    break;
                case 12:
                    AtlantisUI.open(player, new ItemFieldUI("Display Item", this, this.selection, this.selection.getClass().getDeclaredField("displayItem")));
                    break;
                case 19:
                    if (click.style().isNormal()) {
                        this.selection.setDisplayIndex(this.selection.getDisplayIndex() + 1);
                    } else if (click.style().isShift()) {
                        this.selection.setDisplayIndex(this.selection.getDisplayIndex() - 1);
                    }
                    AtlantisUI.open(player, new CategoryUI(this));
                    break;
                case 20:
                    this.selection.setGym(!this.selection.isGym());
                    AtlantisUI.open(player, new CategoryUI(this));
                    break;
                case 21:
                    this.selection.setE4(!this.selection.isE4());
                    AtlantisUI.open(player, new CategoryUI(this));
                    break;
                case 16:
                    if (config.categories.size() > 1 && click.style().isShift()) {
                        config.getCategories().remove(this.selection);
                        AquaGyms.CONFIG.save(Settings.class);
                        AtlantisUI.open(player, new CategoryUI(this.page, null));
                    }
                    break;
                case 25:
                    AquaGyms.CONFIG.save(Settings.class);
                    AtlantisUI.open(player, new CategoryUI(this.page, null));
                    break;
            }
        }
    }
}
