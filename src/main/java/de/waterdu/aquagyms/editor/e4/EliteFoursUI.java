package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class EliteFoursUI implements Page {

    private final List<EliteFour> e4s;
    private int page;

    public EliteFoursUI() {
        this(0);
    }

    public EliteFoursUI(int page) {
        this.e4s = new ArrayList<>(AquaGyms.CONFIG.all(EliteFour.class));
        this.e4s.sort(Comparator.comparing(EliteFour::weight));
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Elite Fours Editor")
                .startPage(this.page)
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var size = 9 * (this.options(player).rows() - 1);
        var pages = Buttons.paged(buttons, this.e4s, size, (e4, slot) -> e4.button(slot).sync().onClick(click -> this.openEliteFour(player, e4, click)));
        Buttons.pageButtons(buttons, pages, () -> Buttons.editorPreviousPage(45), () -> Buttons.editorNextPage(53));

        if (!PermGates.hasPermission(player, this, 48)) {
            buttons.collect(Buttons.noPermission(48));
        } else {
            buttons.collect(Button.builder()
                    .name("<green>Create New Elite Four")
                    .item(Blocks.LIME_STAINED_GLASS_PANE)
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
        AtlantisUI.update(player, new EliteFoursUI());
    }

    private void openEliteFour(PlayerReference player, EliteFour e4, Click click) {
        this.page = click.page();
        AtlantisUI.open(player, new EliteFourUI(this, e4));
    }

    public int page() {
        return this.page;
    }
}
