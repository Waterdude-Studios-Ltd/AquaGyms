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
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;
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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setTitle("Elite Four Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {

        buttons.add(this.getStringButton(player, "Elite Four Name", this.e4.getName(), 0));
        buttons.add(this.getColourButton(player, "Elite Four Colour", this.e4.getColour(), 1));
        buttons.add(this.getCategoryButton(player, "Elite Four Category", this.e4.getCategoryObject(), 2));
        buttons.add(this.getNumberButton(player, "Elite Four Weight", this.e4.getWeight(), 3));
        buttons.add(this.getSpecialButton(player, "Dimension", this.e4.getDimension().getKey().location().toString(), 4));
        buttons.add(this.getItemButton(player, "Display Item", this.e4.getDisplayItem(), 5));
        buttons.add(this.getSpecialButton(player, "Checkpoints", 6));
        buttons.add(this.getSpecialButton(player, "Allowed Difficulties", this.getAllowedDifficulties(), 7));
        buttons.add(this.getBooleanButton(player, "Permanent NPCs", this.e4.isPermanentNPCs(), 8));
        buttons.add(this.getBooleanButton(player, "Leader NPCs", this.e4.isUseLeaderNPCs(), 9));
        buttons.add(this.getBooleanButton(player, "Virtual Pokémon", this.e4.isVirtualPokemon(), 10));
        buttons.add(this.getVerySpecialButton(player, "Elite Four Data", 11));

        buttons.add(Button.of(ChatFormatting.RED + "Delete and Go Back",
                "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click",
                new ItemStack(Blocks.BARRIER), 21).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 23).build());
    }

    private String getAllowedDifficulties() {
        if(this.e4.getAllowedDifficultyIDs().isEmpty()) {
            return "All";
        }
        Settings config = Config.settings();
        StringBuilder builder = new StringBuilder();
        for(UUID uuid : this.e4.getAllowedDifficultyIDs()) {
            Difficulty difficulty = config.getE4Difficulty(uuid);
            if(builder.length() != 0) {
                builder.append(ChatFormatting.GRAY).append(", ");
            }
            builder.append(difficulty.getFormattedName());
        }
        return builder.toString();
    }

    private Button getNumberButton(PlayerReference player, String name, int value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.YELLOW + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value,
                new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE), index).build();
    }

    private Button getVerySpecialButton(PlayerReference player, String name, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.GOLD + name, null,
                new ItemStack(Items.NETHER_STAR), index).build();
    }

    private Button getSpecialButton(PlayerReference player, String name, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, null,
                new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE), index).build();
    }

    private Button getSpecialButton(PlayerReference player, String name, String value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value,
                new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE), index).build();
    }

    private Button getCategoryButton(PlayerReference player, String name, Category value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        if(value != null) {
            return Button.of(
                    ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getName(),
                    value.generateDisplayItem(), index).build();
        } else {
            return Button.of(
                    ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.DARK_RED + "No Category",
                    new ItemStack(Blocks.BARRIER), index).build();
        }
    }

    private Button getStringButton(PlayerReference player, String name, Object value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.DARK_PURPLE + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value,
                new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE), index).build();
    }

    private Button getColourButton(PlayerReference player, String name, ChatFormatting color, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                color + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + color.getFriendlyName(),
                new ItemStack(GuiHelper.getWoolForMetadata(color.getMetadata())), index).build();
    }

    private Button getLocationButton(PlayerReference player, String name, Position value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.DARK_AQUA + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()),
                new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE), index).build();
    }

    private Button getItemButton(PlayerReference player, String name, ParsedItemStack value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        Item selected = value.stack().getItem();
        if(selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }
        return Button.of(
                ChatFormatting.AQUA + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString(),
                new ItemStack(selected), index).build();
    }

    private Button getBooleanButton(PlayerReference player, String name, boolean value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.GOLD + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"),
                new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE), index).build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if(index == -999) {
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
                if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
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
