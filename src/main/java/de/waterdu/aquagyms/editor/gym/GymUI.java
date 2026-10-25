package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.ColorFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.LocationFieldUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.gymdata.GymDatasUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.Gym;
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

public class GymUI implements Page {
    
    private final GymsUI parent;
    private final Gym gym;

    public GymUI(GymsUI parent, Gym gym) {
        this.parent = parent;
        this.gym = gym;
    }

    public GymUI(GymUI copy) {
        this.parent = copy.parent;
        this.gym = copy.gym;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setTitle("Gym Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        buttons.add(this.getStringButton(player, "Gym Name", this.gym.getName(), 0));
        buttons.add(this.getStringButton(player, "Scoreboard Name", this.gym.getScoreboardName(), 1));
        buttons.add(this.getColourButton(player, "Gym Colour", this.gym.getColour(), 2));
        buttons.add(this.getSpecialButton(player, "Gym Typings", this.gym.getTypeString(), 3));
        buttons.add(this.getCategoryButton(player, "Gym Category", this.gym.getCategoryObject(), 4));
        buttons.add(this.getNumberButton(player, "Gym Weight", this.gym.getWeight(), 5));
        buttons.add(this.getLocationButton(player, "Leader Position", this.gym.getLeaderPosition(), 6));
        buttons.add(this.getLocationButton(player, "Challenger Position", this.gym.getChallengerPosition(), 7));
        buttons.add(this.getSpecialButton(player, "Dimension", this.gym.getDimension().getKey().location().toString(), 8));
        buttons.add(this.getLocationButton(player, "Warp Position", this.gym.getWarpPosition(), 9));
        buttons.add(this.getSpecialButton(player, "Spectator Positions", "Count: " + this.gym.getSpectatorPositions().size(), 10));
        buttons.add(this.getSpecialButton(player, "Allowed Difficulties", this.getAllowedDifficulties(), 11));
        buttons.add(this.getBooleanButton(player, "Permanent NPCs", this.gym.isPermanentNPCs(), 12));
        buttons.add(this.getBooleanButton(player, "Leader NPCs", this.gym.isUseLeaderNPCs(), 13));
        buttons.add(this.getBooleanButton(player, "Virtual Pokémon", this.gym.isVirtualPokemon(), 14));
        buttons.add(this.getVerySpecialButton(player, "Gym Data", 15));

        buttons.add(Button.of(ChatFormatting.RED + "Delete and Go Back",
                "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Requires a shift click",
                new ItemStack(Blocks.BARRIER), 20).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 22).build());
        buttons.add(Button.of(ChatFormatting.YELLOW + "Clone and Go Back", null, new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE), 24).build());
    }

    private String getAllowedDifficulties() {
        if(this.gym.getAllowedDifficultyIDs().isEmpty()) {
            return "All";
        }
        boolean broken = false;
        Settings config = Config.settings();
        StringBuilder builder = new StringBuilder();
        for(UUID uuid : this.gym.getAllowedDifficultyIDs()) {
            Difficulty difficulty = config.getGymDifficulty(uuid);
            if(difficulty == null) {
                broken = true;
                break;
            }
            if(builder.length() != 0) {
                builder.append(ChatFormatting.GRAY).append(", ");
            }
            builder.append(difficulty.getFormattedName());
        }
        if(broken) {
            this.gym.getAllowedDifficultyIDs().clear();
            return "All";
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
        Class<?> clazz = this.gym.getClass();
        switch (index) {
            case 0:
                AquaGyms.TEXT_LISTENER.put(player, this.gym, clazz.getDeclaredField("name"), this);
                break;
            case 1:
                AquaGyms.TEXT_LISTENER.put(player, this.gym, clazz.getDeclaredField("scoreboardName"), this);
                break;
            case 2:
                AtlantisUI.open(player, new ColorFieldUI("Gym Colour", this, this.gym, clazz.getDeclaredField("colour")));
                break;
            case 3:
                AtlantisUI.open(player, new TypingsUI("Gym Typings", this, this.gym));
                break;
            case 4:
                Settings config = Config.settings();
                List<Category> categories = config.categories;
                int currentIndex = categories.indexOf(this.gym.getCategoryObject());
                int nextIndex = currentIndex == -1 || currentIndex == categories.size() - 1 ? 0 : currentIndex + 1;
                this.gym.setCategoryID(categories.get(nextIndex).getUuid());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 5:
                AtlantisUI.open(player, new NumericalFieldUI("Gym Weight", this, this.gym, clazz.getDeclaredField("weight"), 1, 2, 3));
                break;
            case 6:
                AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.gym, clazz.getDeclaredField("leaderPosition")));
                break;
            case 7:
                AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.gym, clazz.getDeclaredField("challengerPosition")));
                break;
            case 8:
                AquaGyms.TEXT_LISTENER.put(player, this.gym, clazz.getDeclaredField("dimension"), this);
                break;
            case 9:
                AtlantisUI.open(player, new LocationFieldUI("Warp Position", this, this.gym, clazz.getDeclaredField("warpPosition")));
                break;
            case 10:
                AtlantisUI.open(player, new SpectatorsUI("Spectator Positions", this, this.gym, clazz.getDeclaredField("spectatorPositions")));
                break;
            case 11:
                AtlantisUI.open(player, new DifficultiesUI("Allowed Difficulties", this, this.gym));
                break;
            case 12:
                this.gym.setPermanentNPCs(!this.gym.isPermanentNPCs());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 13:
                this.gym.setUseLeaderNPCs(!this.gym.isUseLeaderNPCs());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 14:
                this.gym.setVirtualPokemon(!this.gym.isVirtualPokemon());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 15:
                AtlantisUI.open(player, new GymDatasUI(this.gym, this));
                break;
            case 20:
                if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                    AquaGyms.CONFIG.remove(Gym.class, this.gym.getUUID());
                    AquaGyms.CONFIG.save(Gym.class);
                    AtlantisUI.open(player, new GymsUI(this.parent.page));
                }
                break;
            case 22:
                AquaGyms.CONFIG.save(this.gym);
                AtlantisUI.open(player, this.parent);
                break;
            case 24:
                AquaGyms.CONFIG.put(Gym.class, new Gym(this.gym));
                AquaGyms.CONFIG.save(this.gym);
                AtlantisUI.open(player, new GymsUI());
                break;
        }
    }
}
