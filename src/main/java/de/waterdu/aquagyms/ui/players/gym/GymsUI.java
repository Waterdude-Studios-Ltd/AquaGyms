package de.waterdu.aquagyms.ui.players.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.gym.Gym;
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

public final class GymsUI implements Page {
    
    private final List<Gym> gyms;
    private final Category category;
    private int page;

    public GymsUI(Category category, PlayerReference player) {
        this.category = category;
        this.gyms = Gyms.gymsForCategory(category);
        this.gyms.sort(Comparator.comparing(Gym::weight));
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .pageTitle(page -> Config.format("gymsUi", this.category.nameNoFormatting(), page + 1))
                .startPage(this.page)
                .inventoryHidden(true)
                .rows(Config.settings().gymScreenRows())
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var settings = Config.settings();
        Buttons.paged(buttons, this.gyms, settings.gymSlots(), (gym, slot) -> Button.builder()
                .name(gym.qualifiedName())
                .loreLines(TextHelper.START + Config.format("typing") + gym.typeString())
                .blankLoreLine()
                .loreLines(TextHelper.START + (gym.isOpen() ? Config.format("open").prepend("<green>").get() : Config.format("closed").prepend("<red>").get()))
                .item(gym.firstData().generateBadge())
                .index(slot)
                .sync()
                .onClick(click -> this.openGym(player, gym, click))
        );

        buttons.collect(Buttons.previousPage(settings.prevPageGymsIndex()).prevPage());
        buttons.collect(Buttons.nextPage(settings.nextPageGymsIndex()).nextPage());
        if (Config.settings().onlyCategory(false) == null) {
            buttons.collect(Buttons.categories(settings.categoriesGymsIndex()).sync().onClick(click -> this.openCategories(player)));
        }

        AquaGyms.CONFIG.get(Decorations.class).addTo(buttons, Decorations.Menu.GYMS);
    }

    private void openCategories(PlayerReference player) {
        if (Config.settings().onlyCategory(false) == null) {
            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.GYM));
        }
    }

    private void openGym(PlayerReference player, Gym gym, Click click) {
        this.page = click.page();
        AtlantisUI.open(player, new LeadersUI(this, gym));
    }
}
