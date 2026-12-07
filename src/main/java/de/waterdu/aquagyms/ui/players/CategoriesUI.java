package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.ui.players.elitefour.EliteFoursUI;
import de.waterdu.aquagyms.ui.players.gym.GymsUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

public class CategoriesUI implements Page {

    private final Mode mode;

    public CategoriesUI(Mode mode) {
        this.mode = mode;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().getCategoryScreenRows())
                .title(this.mode == Mode.GYM ? Config.format("gyms") : Config.format("eliteFours"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 1);

        Settings settings = Config.settings();

        for (Category category : settings.getCategories()) {
            if (category.getDisplayIndex() > -1) {
                if ((this.mode == Mode.GYM && category.isGym()) || (this.mode == Mode.E4 && category.isE4())) {
                    int slot = category.getDisplayIndex();
                    buttons.collect(Button.builder()
                            .name(category.getName())
                            .item(category.generateDisplayItem())
                            .index(category.getDisplayIndex())
                            .sync()
                            .onClick(click -> this.openCategory(player, slot))
                            .build()
                    );
                }
            }
        }

        int i = settings.getCategoryPageGoBackIndex();
        if (i > -1) {
            buttons.collect(Button.builder()
                    .name(Config.format("back").prepend(ChatFormatting.RED.toString()))
                    .item(settings.goBackButton)
                    .index(i)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new GymOrE4UI()))
                    .build()
            );
        }
    }

    private void openCategory(PlayerReference player, int index) {
        for (Category category : Config.settings().getCategories()) {
            if (category.getDisplayIndex() == index && ((this.mode == Mode.GYM && category.isGym()) || (this.mode == Mode.E4 && category.isE4()))) {
                AtlantisUI.open(player, this.mode == Mode.GYM ? new GymsUI(category, player) : new EliteFoursUI(category, player));
            }
        }
    }

    public enum Mode {

        GYM,
        E4,
        ;
    }
}
