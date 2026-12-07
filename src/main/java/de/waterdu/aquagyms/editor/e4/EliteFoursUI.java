package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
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
        return PageOptions.builder()
                .rows(6)
                .title("Elite Fours Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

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
            buttons.collect(Buttons.editorPreviousPage(45).sync().onClick(click -> AtlantisUI.open(player, new EliteFoursUI(this, this.page - 1))));
        }
        if (this.page != maxPage) {
            buttons.collect(Buttons.editorNextPage(53).sync().onClick(click -> AtlantisUI.open(player, new EliteFoursUI(this, this.page + 1))));
        }

        int index = this.page * size;
        for (int i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            EliteFour e4 = this.e4s.get(index);
            int slot = i;
            buttons.collect(e4.getButton(slot).sync().onClick(click -> this.openEliteFour(player, slot)));
            index++;
        }

        if (!PermGates.hasPermission(player, this, 48)) {
            buttons.collect(Buttons.noPermission(48));
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Elite Four")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(48)
                    .sync()
                    .onClick(click -> this.createEliteFour(player))
                    .build()
            );
        }
        buttons.collect(Buttons.saveAndGoBack(50).sync().onClick(click -> this.save(player)));
    }

    private void save(PlayerReference player) {
        AquaGyms.CONFIG.save(EliteFour.class);
        AtlantisUI.open(player, new StartUI());
    }

    private void createEliteFour(PlayerReference player) {
        if (!PermGates.hasPermission(player, this, 48)) {
            return;
        }

        AquaGyms.CONFIG.put(EliteFour.class, new EliteFour("New Elite Four", player.entityDirect()));
        AtlantisUI.open(player, new EliteFoursUI(this.page));
    }

    private void openEliteFour(PlayerReference player, int slot) {
        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int i = (this.page * size) + slot;
        if (i >= 0 && i < this.e4s.size()) {
            AtlantisUI.open(player, new EliteFourUI(this, this.e4s.get(i)));
        }
    }
}
