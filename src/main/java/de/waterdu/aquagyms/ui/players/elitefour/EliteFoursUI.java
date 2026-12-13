package de.waterdu.aquagyms.ui.players.elitefour;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.ui.players.CategoriesUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.Comparator;
import java.util.List;

public final class EliteFoursUI implements Page {

    private final List<EliteFour> eliteFours;
    private final Category category;
    private int page;

    public EliteFoursUI(Category category, PlayerReference player) {
        this.category = category;
        this.eliteFours = Gyms.eliteFoursForCategory(category);
        this.eliteFours.sort(Comparator.comparing(EliteFour::weight));
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().e4ScreenRows())
                .pageTitle(page -> Config.format("e4sUi", this.category.nameNoFormatting(), page + 1))
                .startPage(this.page)
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var settings = Config.settings();
        Buttons.paged(buttons, this.eliteFours, settings.e4Slots(), (e4, slot) -> Button.builder()
                .name(e4.qualifiedName())
                .lore(TextHelper.START + Config.format("typing") + e4.typeString())
                .item(e4.display())
                .index(slot)
                .sync()
                .onClick(click -> this.openEliteFour(player, e4, click))
        );

        buttons.collect(Buttons.previousPage(settings.prevPageE4Index()).prevPage());
        buttons.collect(Buttons.nextPage(settings.nextPageE4Index()).nextPage());
        if (Config.settings().onlyCategory(true) == null) {
            buttons.collect(Buttons.categories(settings.categoriesE4Index()).sync().onClick(click -> this.openCategories(player)));
        }

        AquaGyms.CONFIG.get(Decorations.class).addTo(buttons, Decorations.Menu.ELITE_FOURS);
    }

    private void openCategories(PlayerReference player) {
        if (Config.settings().onlyCategory(true) == null) {
            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.E4));
        }
    }

    private void openEliteFour(PlayerReference player, EliteFour e4, Click click) {
        this.page = click.page();
        AtlantisUI.open(player, new EliteFourPreviewUI(this, e4));
    }
}
