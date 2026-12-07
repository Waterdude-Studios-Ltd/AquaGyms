package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.ColorFieldUI;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.gym.DifficultiesUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.aquagyms.helper.Position;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.UUID;

public class EliteFourUI implements Page {

    private final EliteFoursUI parent;
    private final EliteFour e4;

    public EliteFourUI(EliteFoursUI parent, EliteFour e4) {
        this.parent = parent;
        this.e4 = e4;
    }

    public EliteFourUI(EliteFourUI copy) {
        this.parent = copy.parent;
        this.e4 = copy.e4;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().title("Elite Four Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {

        buttons.collect(this.getStringButton(player, "Elite Four Name", this.e4.getName(), 0));
        buttons.collect(this.getColourButton(player, "Elite Four Colour", this.e4.getColour(), 1));
        buttons.collect(this.getCategoryButton(player, "Elite Four Category", this.e4.getCategoryObject(), 2));
        buttons.collect(this.getNumberButton(player, "Elite Four Weight", this.e4.getWeight(), 3));
        buttons.collect(this.getSpecialButton(player, "Dimension", this.e4.getDimension().key().location().toString(), 4));
        buttons.collect(this.getItemButton(player, "Display Item", this.e4.getDisplayItem(), 5));
        buttons.collect(this.getSpecialButton(player, "Checkpoints", 6));
        buttons.collect(this.getSpecialButton(player, "Allowed Difficulties", this.getAllowedDifficulties(), 7));
        buttons.collect(this.getBooleanButton(player, "Permanent NPCs", this.e4.isPermanentNPCs(), 8));
        buttons.collect(this.getBooleanButton(player, "Leader NPCs", this.e4.isUseLeaderNPCs(), 9));
        buttons.collect(this.getBooleanButton(player, "Virtual Pokémon", this.e4.isVirtualPokemon(), 10));
        buttons.collect(this.getVerySpecialButton(player, "Elite Four Data", 11));

        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Delete and Go Back")
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click")
                .item(new ItemStack(Blocks.BARRIER))
                .index(21)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(23)
                .build()
        );
    }

    private String getAllowedDifficulties() {
        if (this.e4.getAllowedDifficultyIDs().isEmpty()) {
            return "All";
        }
        Settings config = Config.settings();
        StringBuilder builder = new StringBuilder();
        for (UUID uuid : this.e4.getAllowedDifficultyIDs()) {
            Difficulty difficulty = config.getE4Difficulty(uuid);
            if (builder.length() != 0) {
                builder.append(ChatFormatting.GRAY).append(", ");
            }
            builder.append(difficulty.getFormattedName());
        }
        return builder.toString();
    }

    private Button getNumberButton(PlayerReference player, String name, int value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.YELLOW + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getVerySpecialButton(PlayerReference player, String name, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .item(new ItemStack(Items.NETHER_STAR))
                .index(index)
                .build();
    }

    private Button getSpecialButton(PlayerReference player, String name, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getSpecialButton(PlayerReference player, String name, String value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getCategoryButton(PlayerReference player, String name, Category value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        if (value != null) {
            return Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getName())
                    .item(value.generateDisplayItem())
                    .index(index)
                    .build();
        } else {
            return Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_RED + "No Category")
                    .item(new ItemStack(Blocks.BARRIER))
                    .index(index)
                    .build();
        }
    }

    private Button getStringButton(PlayerReference player, String name, Object value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.DARK_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getColourButton(PlayerReference player, String name, ChatFormatting color, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(color + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + color.getFriendlyName())
                .item(new ItemStack(GuiHelper.getWoolForMetadata(color.getMetadata())))
                .index(index)
                .build();
    }

    private Button getLocationButton(PlayerReference player, String name, Position value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.DARK_AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()))
                .item(new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getItemButton(PlayerReference player, String name, ConfigurableItemStack value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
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

    private Button getBooleanButton(PlayerReference player, String name, boolean value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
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
        if (!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        Class<?> clazz = this.e4.getClass();
        switch (index) {
            case 0:
                AquaGyms.TEXT_LISTENER.put(player, this.e4, clazz.getDeclaredField("name"), this);
                break;
            case 1:
                AtlantisUI.open(player, new ColorFieldUI("Elite Four Colour", this, this.e4, clazz.getDeclaredField("colour")));
                break;
            case 2:
                Settings config = Config.settings();
                List<Category> categories = config.categories;
                int currentIndex = categories.indexOf(this.e4.getCategoryObject());
                int nextIndex = currentIndex == -1 || currentIndex == categories.size() - 1 ? 0 : currentIndex + 1;
                this.e4.setCategoryID(categories.get(nextIndex).getUuid());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 3:
                AtlantisUI.open(player, new NumericalFieldUI("Elite Four Weight", this, this.e4, clazz.getDeclaredField("weight"), 1, 2, 3));
                break;
            case 4:
                AquaGyms.TEXT_LISTENER.put(player, this.e4, clazz.getDeclaredField("dimension"), this);
                break;
            case 5:
                AtlantisUI.open(player, new ItemFieldUI("Display Item", this, this.e4, clazz.getDeclaredField("displayItem")));
                break;
            case 6:
                AtlantisUI.open(player, new CheckpointsUI(this, this.e4));
                break;
            case 7:
                AtlantisUI.open(player, new DifficultiesUI("Allowed Difficulties", this, this.e4));
                break;
            case 8:
                this.e4.setPermanentNPCs(!this.e4.isPermanentNPCs());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 9:
                this.e4.setUseLeaderNPCs(!this.e4.isUseLeaderNPCs());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 10:
                this.e4.setVirtualPokemon(!this.e4.isVirtualPokemon());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 11:
                AtlantisUI.open(player, new E4DatasUI(this.e4, this));
                break;
            case 21:
                if (click.style().isShift()) {
                    AquaGyms.CONFIG.remove(EliteFour.class, this.e4.getUUID());
                    AquaGyms.CONFIG.save(EliteFour.class);
                    AtlantisUI.open(player, new EliteFoursUI(this.parent.page));
                }
                break;
            case 23:
                AquaGyms.CONFIG.save(this.e4);
                AtlantisUI.open(player, this.parent);
                break;
        }
    }
}
