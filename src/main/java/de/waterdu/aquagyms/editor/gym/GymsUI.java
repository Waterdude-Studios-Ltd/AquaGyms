package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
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
            buttons.collect(Buttons.editorPreviousPage(45));
        }
        if (this.page != maxPage) {
            buttons.collect(Buttons.editorNextPage(53));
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
            buttons.collect(Buttons.noPermission(48));
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GREEN + "Create New Gym")
                    .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                    .index(48)
                    .build()
            );
        }
        buttons.collect(Buttons.saveAndGoBack(50));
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
