package de.waterdu.aquagyms.editor.gym;

import com.pixelmonmod.pixelmon.api.pokemon.Element;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class GymsUI implements Page {

    private final List<Gym> gyms;
    protected int page;

    public GymsUI() {
        this.gyms = new ArrayList<>(AquaGyms.CONFIG.getAll(Gym.class));
        this.gyms.sort(Comparator.comparing(Gym::getWeight));
        this.page = 0;
    }

    public GymsUI(int page) {
        this.gyms = new ArrayList<>(AquaGyms.CONFIG.getAll(Gym.class));
        this.gyms.sort(Comparator.comparing(Gym::getWeight));
        this.page = page;
    }

    public GymsUI(GymsUI copy, int page) {
        this.gyms = copy.gyms;
        this.page = page;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(6).setTitle("Gyms Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        int count = this.gyms.size();
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = maxPage;
        }
        if(this.page < 0) {
            this.page = 0;
        }
        if(this.page != 0) {
            buttons.add(Button.of(ChatFormatting.BLUE + "Prev Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 45).build());
        }
        if(this.page != maxPage) {
            buttons.add(Button.of(ChatFormatting.BLUE + "Next Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 53).build());
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            Gym gym = this.gyms.get(index);
            buttons.add(gym.getButton(i));
            index++;
        }

        if(!PermGates.hasPermission(player, this, 48)) {
            buttons.add(Button.builder().setIndex(48).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build());
        } else {
            buttons.add(Button.of(ChatFormatting.GREEN + "Create New Gym", null, new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 48).build());
        }
        buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 50).build());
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
        if(!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if(index == 50) {
            AquaGyms.CONFIG.save(Gym.class);
            AtlantisUI.open(player, new StartUI());
        } else if(index == 48) {
            AquaGyms.CONFIG.put(Gym.class, new Gym("New Gym", Element.NORMAL, player.entityDirect()));
            AtlantisUI.open(player, new GymsUI(this.page));
        } else if(index == 45) {
            AtlantisUI.open(player, new GymsUI(this, this.page - 1));
        } else if(index == 53) {
            AtlantisUI.open(player, new GymsUI(this, this.page + 1));
        } else {
            int rows = this.getPageOptions(player).getRows();
            int size = 9 * (rows - 1);
            int i = (this.page * size) + index;
            if(i >= 0 && i < this.gyms.size()) {
                AtlantisUI.open(player, new GymUI(this, this.gyms.get(i)));
            }
        }
    }
}
