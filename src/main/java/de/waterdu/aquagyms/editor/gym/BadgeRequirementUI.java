package de.waterdu.aquagyms.editor.gym;

import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;

public class BadgeRequirementUI implements Page {

    private final String name;
    private final Page parent;
    private final GymData data;
    private final List<GymData> allGyms;
    private int page;

    public BadgeRequirementUI(String name, Page parent, GymData data) {
        this.name = name;
        this.parent = parent;
        this.data = data;
        this.allGyms = Gyms.getEverything();
        this.page = 0;
    }

    public BadgeRequirementUI(BadgeRequirementUI copy, int page) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.data = copy.data;
        this.allGyms = copy.allGyms;
        this.page = page;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(4).setTitle("Requirements Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        buttons.add(Button.of(ChatFormatting.AQUA + this.name,
                this.data.getRequirementsLore(true, true), new ItemStack(PixelmonItems.rainbow_badge), 30).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 32).build());

        buttons.add(Button.of(ChatFormatting.BLUE + "Next Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 35).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Prev Page", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 27).build());

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        int count = this.allGyms.size();
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = 0;
        }
        if(this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            GymData data = this.allGyms.get(index);
            buttons.add(Button.of(data.getBadgeName(), data.getItemLore(), data.generateBadge(), i).setEffect(this.data.getRequirements().contains(data.getID())).build());
            index++;
        }
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        if(index == 32) {
            AtlantisUI.open(player, this.parent);
        } else if(index == 27) {
            AtlantisUI.open(player, new BadgeRequirementUI(this, this.page - 1));
        } else if(index == 35) {
            AtlantisUI.open(player, new BadgeRequirementUI(this, this.page + 1));
        } else if(index <= size - 1) {
            int i = (this.page * size) + index;
            if(i >= 0 && i < this.allGyms.size()) {
                GymData data = this.allGyms.get(i);
                if(this.data.getRequirements().contains(data.getID())) {
                    this.data.removeRequirement(data);
                } else {
                    this.data.addRequirement(data);
                }
                AtlantisUI.open(player, new BadgeRequirementUI(this, this.page));
            }
        }
    }
}
