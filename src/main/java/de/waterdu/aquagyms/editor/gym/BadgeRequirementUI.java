package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.ModItems;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.List;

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
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(4)
                .title("Requirements Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        buttons.collect(Button.builder()
                .name(ChatFormatting.AQUA + this.name)
                .loreLines(this.data.getRequirementsLore(true, true))
                .item(ModItems.pick("pixelmon:rainbow_badge", null, "minecraft:gold_nugget").newStack())
                .index(30)
                .build()
        );
        buttons.collect(Buttons.goBack(32).sync().onClick(click -> AtlantisUI.open(player, this.parent)));

        buttons.collect(Buttons.editorNextPage(35).sync().onClick(click -> AtlantisUI.open(player, new BadgeRequirementUI(this, this.page + 1))));
        buttons.collect(Buttons.editorPreviousPage(27).sync().onClick(click -> AtlantisUI.open(player, new BadgeRequirementUI(this, this.page - 1))));

        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = this.allGyms.size();
        int maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for (int i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            GymData data = this.allGyms.get(index);
            int slot = i;
            buttons.collect(Button.builder()
                    .name(data.getBadgeName())
                    .loreLines(data.getItemLore())
                    .item(data.generateBadge())
                    .index(i)
                    .effect(this.data.getRequirements().contains(data.getID()))
                    .sync()
                    .onClick(click -> this.toggleRequirement(player, size, slot))
                    .build()
            );
            index++;
        }
    }

    private void toggleRequirement(PlayerReference player, int size, int index) {
        int i = (this.page * size) + index;
        if (i < 0 || i >= this.allGyms.size()) {
            return;
        }

        GymData data = this.allGyms.get(i);
        if (this.data.getRequirements().contains(data.getID())) {
            this.data.removeRequirement(data);
        } else {
            this.data.addRequirement(data);
        }

        AtlantisUI.open(player, new BadgeRequirementUI(this, this.page));
    }
}
