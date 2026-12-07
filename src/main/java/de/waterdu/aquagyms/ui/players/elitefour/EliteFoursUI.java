package de.waterdu.aquagyms.ui.players.elitefour;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Category;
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

public class EliteFoursUI implements Page {

    private final List<EliteFour> eliteFours;
    private final Category category;
    private int page;

    public EliteFoursUI(Category category, PlayerReference player) {
        this(category, 0, player);
    }

    public EliteFoursUI(Category category, int page, PlayerReference player) {
        this(category, Gyms.getEliteFoursForCategory(category), page, player);
    }

    public EliteFoursUI(Category category, List<EliteFour> eliteFours, int page, PlayerReference player) {
        this.category = category;
        this.eliteFours = eliteFours;
        this.page = page;
        this.eliteFours.sort(Comparator.comparing(EliteFour::getWeight));
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().getE4ScreenRows())
                .title(Config.format("e4sUI", this.category.getNameNoFormatting(), this.page + 1))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 8);

        Settings settings = Config.settings();

        List<Integer> slots = settings.e4Slots;
        int size = slots.size();
        int count = this.eliteFours.size();
        int maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for (int slot : slots) {
            if (index >= count) {
                break;
            }
            EliteFour e4 = this.eliteFours.get(index);
            buttons.collect(Button.builder()
                    .name(e4.getQualifiedName())
                    .lore(TextHelper.START + Config.format("typing") + e4.getTypeString())
                    .item(e4.getDisplay())
                    .index(slot)
                    .build()
            );
            index++;
        }

        buttons.collect(Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getLeftButtonItem())
                .index(settings.prevPageE4Index)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getRightButtonItem())
                .index(settings.nextPageE4Index)
                .build()
        );
        if (Config.settings().getOnlyCategory(true) == null) {
            buttons.collect(Button.builder()
                    .name(Config.format("categories").prepend(Config.settings().getCategoryButtonColour()))
                    .item(Config.settings().getCategoryButtonItem().newStack())
                    .index(settings.categoriesE4Index)
                    .build()
            );
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        Settings settings = Config.settings();
        if (index == settings.prevPageE4Index) {
            AtlantisUI.open(player, new EliteFoursUI(this.category, this.eliteFours, this.page - 1, player));
        } else if (index == settings.nextPageE4Index) {
            AtlantisUI.open(player, new EliteFoursUI(this.category, this.eliteFours, this.page + 1, player));
        } else if (index == settings.categoriesE4Index) {
            if (Config.settings().getOnlyCategory(true) == null) {
                AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.E4));
            }
        } else {
            List<Integer> slots = settings.e4Slots;
            int slotIndex = slots.indexOf(index);
            if (slotIndex >= 0) {
                int i = (this.page * slots.size()) + slotIndex;
                if (i < this.eliteFours.size()) {
                    EliteFour e4 = this.eliteFours.get(i);
                    AtlantisUI.open(player, new EliteFourPreviewUI(this, e4));
                }
            }
        }
    }
}
