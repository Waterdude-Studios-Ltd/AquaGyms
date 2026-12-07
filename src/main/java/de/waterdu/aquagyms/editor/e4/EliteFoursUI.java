package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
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

public class EliteFoursUI implements Page {

    private final List<EliteFour> e4s;
    protected int page;

    public EliteFoursUI() {
        this.e4s = new ArrayList<>(AquaGyms.CONFIG.all(EliteFour.class));
        this.e4s.sort(Comparator.comparing(EliteFour::getWeight));
        this.page = 0;
    }

    public EliteFoursUI(int page) {
        this.e4s = new ArrayList<>(AquaGyms.CONFIG.all(EliteFour.class));
        this.e4s.sort(Comparator.comparing(EliteFour::getWeight));
        this.page = page;
    }

    public EliteFoursUI(EliteFoursUI copy, int page) {
        this.e4s = copy.e4s;
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(6).title("Elite Fours Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = this.e4s.size();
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
            EliteFour e4 = this.e4s.get(index);
            buttons.collect(e4.getButton(i));
            index++;
        }

        if (!PermGates.hasPermission(player, this, 48)) {
            buttons.collect(Button.builder().index(48).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build());
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Elite Four")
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
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 50) {
            AquaGyms.CONFIG.save(EliteFour.class);
            AtlantisUI.open(player, new StartUI());
        } else if (index == 48) {
            if (!PermGates.hasPermission(player, this, 48)) {
                return;
            }
            AquaGyms.CONFIG.put(EliteFour.class, new EliteFour("New Elite Four", player.entityDirect()));
            AtlantisUI.open(player, new EliteFoursUI(this.page));
        } else if (index == 45) {
            AtlantisUI.open(player, new EliteFoursUI(this, this.page - 1));
        } else if (index == 53) {
            AtlantisUI.open(player, new EliteFoursUI(this, this.page + 1));
        } else {
            int rows = this.options(player).rows();
            int size = 9 * (rows - 1);
            int i = (this.page * size) + index;
            if (i >= 0 && i < this.e4s.size()) {
                AtlantisUI.open(player, new EliteFourUI(this, this.e4s.get(i)));
            }
        }
    }
}
