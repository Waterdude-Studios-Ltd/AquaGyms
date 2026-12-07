package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TypeHelper;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GymsUI implements Page {

    private final List<Gym> gyms;
    protected int page;

    public GymsUI() {
        this.gyms = new ArrayList<>(AquaGyms.CONFIG.all(Gym.class));
        this.gyms.sort(Comparator.comparing(Gym::getWeight));
        this.page = 0;
    }

    public GymsUI(int page) {
        this.gyms = new ArrayList<>(AquaGyms.CONFIG.all(Gym.class));
        this.gyms.sort(Comparator.comparing(Gym::getWeight));
        this.page = page;
    }

    public GymsUI(GymsUI copy, int page) {
        this.gyms = copy.gyms;
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(6).title("Gyms Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = this.gyms.size();
        int maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = maxPage;
        }
        if (this.page < 0) {
            this.page = 0;
        }
        if (this.page != 0) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Prev Page")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(45)
                    .build()
            );
        }
        if (this.page != maxPage) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.BLUE + "Next Page")
                    .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                    .index(53)
                    .build()
            );
        }

        int index = this.page * size;
        for (int i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            Gym gym = this.gyms.get(index);
            buttons.collect(gym.getButton(i));
            index++;
        }

        if (!PermGates.hasPermission(player, this, 48)) {
            buttons.collect(Button.builder().index(48).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build());
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Gym")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(48)
                    .build()
            );
        }
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(50)
                .build()
        );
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
        if (!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 50) {
            AquaGyms.CONFIG.save(Gym.class);
            AtlantisUI.open(player, new StartUI());
        } else if (index == 48) {
            AquaGyms.CONFIG.put(Gym.class, new Gym("New Gym", TypeHelper.Normal, player.entityDirect()));
            AtlantisUI.open(player, new GymsUI(this.page));
        } else if (index == 45) {
            AtlantisUI.open(player, new GymsUI(this, this.page - 1));
        } else if (index == 53) {
            AtlantisUI.open(player, new GymsUI(this, this.page + 1));
        } else {
            int rows = this.options(player).rows();
            int size = 9 * (rows - 1);
            int i = (this.page * size) + index;
            if (i >= 0 && i < this.gyms.size()) {
                AtlantisUI.open(player, new GymUI(this, this.gyms.get(i)));
            }
        }
    }
}
