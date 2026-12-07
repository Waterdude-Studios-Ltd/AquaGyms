package de.waterdu.aquagyms.editor.config;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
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
        return PageOptions.builder()
                .rows(4)
                .title("Category Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Settings config = Config.settings();

        if (this.selection == null) {
            int i = 0;
            for (Category category : config.getCategories()) {
                int slot = i;
                buttons.collect(Button.builder()
                        .name(category.getName())
                        .loreLines(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Display Index: " + ChatFormatting.GRAY + category.getDisplayIndex())
                        .loreLines(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Gyms: " + ChatFormatting.GRAY + (category.isGym() ? "Yes" : "No"))
                        .loreLines(ChatFormatting.RESET + "" + ChatFormatting.WHITE + "Elite Fours: " + ChatFormatting.GRAY + (category.isE4() ? "Yes" : "No"))
                        .item(new ItemStack(category.getItemField(0)))
                        .index(i++)
                        .sync()
                        .onClick(click -> this.openCategory(player, slot))
                        .build()
                );
            }
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Category")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(30)
                    .sync()
                    .onClick(click -> this.createCategory(player))
                    .build()
            );
            buttons.collect(Buttons.saveAndGoBack(32).sync().onClick(click -> AtlantisUI.open(player, new ConfigUI(this.page))));
        } else {
            buttons.collect(Button.builder()
                    .name(this.selection.getName())
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to rename")
                    .item(new ItemStack(this.selection.getItemField(0)))
                    .index(10)
                    .sync()
                    .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.selection, ReflectionHelper.field(this.selection.getClass(), "name"), this))
                    .build()
            );
            buttons.collect(Buttons.colourCycle(this.selection.getColor(), 11).sync().onClick(click -> this.cycleColour(player)));
            buttons.collect(Buttons.item("Display Item", this.selection.getDisplayItem(), 12).sync().onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Display Item", this, this.selection, ReflectionHelper.field(this.selection.getClass(), "displayItem")))));
            buttons.collect(Button.builder()
                    .name(ChatFormatting.YELLOW + "Display Index: " + ChatFormatting.GRAY + this.selection.getDisplayIndex())
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1")
                    .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -1")
                    .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                    .index(19)
                    .sync()
                    .onClick(click -> this.changeDisplayIndex(player, click))
                    .build()
            );
            buttons.collect(Buttons.toggle("Gym Category", this.selection.isGym(), 20).sync().onClick(click -> this.toggleGym(player)));
            buttons.collect(Buttons.toggle("Elite Four Category", this.selection.isE4(), 21).sync().onClick(click -> this.toggleE4(player)));

            if (config.categories.size() > 1) {
                buttons.collect(Buttons.deleteAndGoBack(16).sync().onClick(click -> this.delete(player, click)));
            } else {
                buttons.collect(Button.builder()
                        .name(ChatFormatting.DARK_GRAY + "Can't delete a lone category!")
                        .item(new ItemStack(Blocks.BARRIER))
                        .index(16)
                        .sync()
                        .onClick(click -> this.delete(player, click))
                        .build()
                );
            }
            buttons.collect(Buttons.saveAndGoBack(25).sync().onClick(click -> this.saveAndGoBack(player)));
        }
    }

    private void openCategory(PlayerReference player, int index) {
        List<Category> categories = Config.settings().getCategories();
        if (index >= 0 && index < categories.size()) {
            AtlantisUI.open(player, new CategoryUI(this.page, categories.get(index)));
        }
    }

    private void createCategory(PlayerReference player) {
        Config.settings().getCategories().add(new Category("New Category", ChatFormatting.WHITE, -1));
        AquaGyms.CONFIG.save(Settings.class);
        AtlantisUI.open(player, new CategoryUI(this));
    }

    private void cycleColour(PlayerReference player) {
        this.selection.setColor(this.selection.getColor().getNext());
        AtlantisUI.open(player, new CategoryUI(this));
    }

    private void changeDisplayIndex(PlayerReference player, Click click) {
        if (click.style().isNormal()) {
            this.selection.setDisplayIndex(this.selection.getDisplayIndex() + 1);
        } else if (click.style().isShift()) {
            this.selection.setDisplayIndex(this.selection.getDisplayIndex() - 1);
        }

        AtlantisUI.open(player, new CategoryUI(this));
    }

    private void toggleGym(PlayerReference player) {
        this.selection.setGym(!this.selection.isGym());
        AtlantisUI.open(player, new CategoryUI(this));
    }

    private void toggleE4(PlayerReference player) {
        this.selection.setE4(!this.selection.isE4());
        AtlantisUI.open(player, new CategoryUI(this));
    }

    private void delete(PlayerReference player, Click click) {
        Settings config = Config.settings();
        if (config.categories.size() > 1 && click.style().isShift()) {
            config.getCategories().remove(this.selection);
            AquaGyms.CONFIG.save(Settings.class);
            AtlantisUI.open(player, new CategoryUI(this.page, null));
        }
    }

    private void saveAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.save(Settings.class);
        AtlantisUI.open(player, new CategoryUI(this.page, null));
    }
}
