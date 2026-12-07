package de.waterdu.aquagyms.ui.players.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.ui.players.CategoriesUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.Comparator;
import java.util.List;

public class GymsUI implements Page {
    
    private final List<Gym> gyms;
    private final Category category;
    private int page;

    public GymsUI(Category category, PlayerReference player) {
        this(category, 0, player);
    }

    public GymsUI(Category category, int page, PlayerReference player) {
        this(category, Gyms.getGymsForCategory(category), page, player);
    }

    public GymsUI(Category category, List<Gym> gyms, int page, PlayerReference player) {
        this.category = category;
        this.gyms = gyms;
        this.page = page;
        this.gyms.sort(Comparator.comparing(Gym::getWeight));
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .title(Config.format("gymsUI", this.category.getNameNoFormatting(), this.page + 1))
                .inventoryHidden(true)
                .rows(Config.settings().getGymScreenRows())
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 6);

        Settings settings = Config.settings();

        List<Integer> slots = settings.gymSlots;
        int size = slots.size();
        int count = this.gyms.size();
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
            Gym gym = this.gyms.get(index);
            buttons.collect(Button.builder()
                    .name(gym.getQualifiedName())
                    .loreLines(TextHelper.START + Config.format("typing") + gym.getTypeString())
                    .blankLoreLine()
                    .loreLines(TextHelper.START + (gym.isOpen() ? Config.format("open").prepend(ChatFormatting.GREEN).get() : Config.format("closed").prepend(ChatFormatting.RED).get()))
                    .item(gym.getFirstData().generateBadge())
                    .index(slot)
                    .sync()
                    .onClick(click -> this.openGym(player, slot))
                    .build()
            );

            index++;
        }

        buttons.collect(Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getLeftButtonItem().newStack())
                .index(settings.prevPageGymsIndex)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new GymsUI(this.category, this.gyms, this.page - 1, player)))
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getRightButtonItem().newStack())
                .index(settings.nextPageGymsIndex)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new GymsUI(this.category, this.gyms, this.page + 1, player)))
                .build()
        );
        if (Config.settings().getOnlyCategory(false) == null) {
            buttons.collect(Buttons.categories(settings.categoriesGymsIndex).sync().onClick(click -> this.openCategories(player)));
        }
    }

    private void openCategories(PlayerReference player) {
        if (Config.settings().getOnlyCategory(false) == null) {
            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.GYM));
        }
    }

    private void openGym(PlayerReference player, int index) {
        List<Integer> slots = Config.settings().gymSlots;
        int slotIndex = slots.indexOf(index);
        if (slotIndex < 0) {
            return;
        }

        int i = (this.page * slots.size()) + slotIndex;
        if (i < 0 || i >= this.gyms.size()) {
            return;
        }

        Gym gym = this.gyms.get(i);
        AtlantisUI.open(player, new LeadersUI(this, gym));
    }
}
