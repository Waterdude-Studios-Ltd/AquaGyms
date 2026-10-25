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
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(4).setTitle("Category Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        Settings config = Config.settings();

        if(this.selection == null) {
            int i = 0;
            for(Category category : config.getCategories()) {
                buttons.add(Button.of(category.getName(),
                        ChatFormatting.RESET + "" + ChatFormatting.WHITE +
                                "Display Index: " + ChatFormatting.GRAY + category.getDisplayIndex() + "\n" +
                                ChatFormatting.RESET + "" + ChatFormatting.WHITE +
                                "Gyms: " + ChatFormatting.GRAY + (category.isGym() ? "Yes" : "No") + "\n" +
                                ChatFormatting.RESET + "" + ChatFormatting.WHITE +
                                "Elite Fours: " + ChatFormatting.GRAY + (category.isE4() ? "Yes" : "No")
                        , new ItemStack(category.getItemField(0)), i++).build());
            }
            buttons.add(Button.of(ChatFormatting.GREEN + "Create New Category", null, new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 30).build());
            buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 32).build());
        } else {
            buttons.add(Button.of(this.selection.getName(), ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to rename",
                    new ItemStack(this.selection.getItemField(0)), 10).build());
            buttons.add(Button.of(this.selection.getColor() + this.selection.getColor().getFriendlyName(),
                    ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle",
                    new ItemStack(GuiHelper.getWoolForMetadata(this.selection.getColor().getMetadata())), 11).build());
            buttons.add(this.getItemButton("Display Item", this.selection.getDisplayItem(), 12));
            buttons.add(Button.of(ChatFormatting.YELLOW + "Display Index: " + ChatFormatting.GRAY + this.selection.getDisplayIndex(),
                    ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1\n" +
                            ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -1",
                    new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE), 19).build());
            buttons.add(this.getBooleanButton("Gym Category", this.selection.isGym(), 20));
            buttons.add(this.getBooleanButton("Elite Four Category", this.selection.isE4(), 21));

            if(config.categories.size() > 1) {
                buttons.add(Button.of(ChatFormatting.RED + "Delete and Go Back",
                        "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click",
                        new ItemStack(Blocks.BARRIER), 16).build());
            } else {
                buttons.add(Button.of(ChatFormatting.DARK_GRAY + "Can't delete a lone category!",
                        null,
                        new ItemStack(Blocks.BARRIER), 16).build());
            }
            buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 25).build());
        }
    }

    private Button getItemButton(String name, ParsedItemStack value, int index) {
        Item selected = value.stack().getItem();
        if(selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }
        return Button.of(
                ChatFormatting.AQUA + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString(),
                new ItemStack(selected), index).build();
    }

    private Button getBooleanButton(String name, boolean value, int index) {
        return Button.of(
                ChatFormatting.GOLD + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"),
                new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE), index).build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        Settings config = Config.settings();
        if(this.selection == null) {
            if(index == 32) {
                AtlantisUI.open(player, new ConfigUI(this.page));
            } else if(index == 30) {
                config.getCategories().add(new Category("New Category", ChatFormatting.WHITE, -1));
                AquaGyms.CONFIG.save(Settings.class);
                AtlantisUI.open(player, new CategoryUI(this));
            }
            else {
                List<Category> categories = config.getCategories();
                if(index >= 0 && index < categories.size()) {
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
                    if(clickState.getStyle() == ClickState.ClickStyle.NORMAL) {
                        this.selection.setDisplayIndex(this.selection.getDisplayIndex() + 1);
                    } else if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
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
                    if(config.categories.size() > 1 && clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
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
