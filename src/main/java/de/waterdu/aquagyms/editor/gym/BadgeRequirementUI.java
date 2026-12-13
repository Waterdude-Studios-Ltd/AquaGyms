package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import de.waterdu.atlantis.util.item.PokemonItems;
import java.util.List;

public final class BadgeRequirementUI implements Page {

    private final String name;
    private final Page parent;
    private final GymData data;
    private final List<GymData> allGyms;

    public BadgeRequirementUI(String name, Page parent, GymData data) {
        this.name = name;
        this.parent = parent;
        this.data = data;
        this.allGyms = Gyms.everything();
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
                .name("<aqua>" + this.name)
                .lore(this.data.requirementsLore(true, true))
                .item(PokemonItems.pick("pixelmon:rainbow_badge", null, "minecraft:gold_nugget").newStack())
                .index(30)
                .build()
        );
        buttons.collect(Buttons.goBack(32).sync().onClick(click -> AtlantisUI.open(player, this.parent)));

        buttons.collect(Buttons.editorNextPage(35).nextPage());
        buttons.collect(Buttons.editorPreviousPage(27).prevPage());

        var size = 9 * (this.options(player).rows() - 1);
        Buttons.paged(buttons, this.allGyms, size, (data, slot) -> Button.builder()
                .name(data.badgeName())
                .lore(data.itemLore())
                .item(data.generateBadge())
                .index(slot)
                .effect(this.data.requirements().contains(data.id()))
                .sync()
                .onClick(click -> this.toggleRequirement(player, data))
        );
    }

    private void toggleRequirement(PlayerReference player, GymData data) {
        if (this.data.requirements().contains(data.id())) {
            this.data.removeRequirement(data);
        } else {
            this.data.addRequirement(data);
        }

        AtlantisUI.update(player, this);
    }
}
