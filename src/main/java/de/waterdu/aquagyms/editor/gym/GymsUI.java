package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.TypeHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class GymsUI implements GatedPage {

    private final List<Gym> gyms;
    private int page;

    public GymsUI() {
        this(0);
    }

    public GymsUI(int page) {
        this.gyms = new ArrayList<>(AquaGyms.CONFIG.all(Gym.class));
        this.gyms.sort(Comparator.comparing(Gym::weight));
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Gyms Editor")
                .startPage(this.page)
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var size = 9 * (this.options(player).rows() - 1);
        var pages = Buttons.paged(buttons, this.gyms, size, (gym, slot) -> gym.button(slot).sync().onClick(click -> this.openGym(player, gym, click)));
        Buttons.pageButtons(buttons, pages, () -> Buttons.editorPreviousPage(45), () -> Buttons.editorNextPage(53));

        if (!PermGates.hasPermission(player, this, 48)) {
            buttons.collect(Buttons.noPermission(48));
        } else {
            buttons.collect(Button.builder()
                    .name("<green>Create New Gym")
                    .item(Blocks.LIME_STAINED_GLASS_PANE)
                    .index(48)
                    .sync()
                    .onClick(click -> this.createGym(player))
                    .build()
            );
        }
        buttons.collect(Buttons.saveAndGoBack(50).sync().onClick(click -> this.save(player)));
    }

    private void save(PlayerReference player) {
        AquaGyms.CONFIG.save(Gym.class);
        AtlantisUI.open(player, new StartUI());
    }

    private void createGym(PlayerReference player) {
        AquaGyms.CONFIG.put(Gym.class, new Gym("New Gym", TypeHelper.Normal, player.entityDirect()));
        AtlantisUI.update(player, new GymsUI());
    }

    private void openGym(PlayerReference player, Gym gym, Click click) {
        this.page = click.page();
        AtlantisUI.open(player, new GymUI(this, gym));
    }

    public int page() {
        return this.page;
    }
}
