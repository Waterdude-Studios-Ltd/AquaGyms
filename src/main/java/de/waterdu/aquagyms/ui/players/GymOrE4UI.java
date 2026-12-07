package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.ui.players.elitefour.EliteFoursUI;
import de.waterdu.aquagyms.ui.players.gym.GymsUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

public class GymOrE4UI implements Page {

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 0);
        buttons.collect(Button.builder()
                .name(Config.format("gyms").prepend(Config.settings().getGymsButtonColour().toString()))
                .item(Config.settings().getGymsButtonItem())
                .index(11)
                .sync()
                .onClick(click -> this.openGyms(player))
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("eliteFours").prepend(Config.settings().getE4ButtonColour().toString()))
                .item(Config.settings().getE4ButtonItem())
                .index(15)
                .sync()
                .onClick(click -> this.openEliteFours(player))
                .build()
        );
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .title(Config.format("mainUI"))
                .build();
    }

    private void openGyms(PlayerReference player) {
        Category category = Config.settings().getOnlyCategory(false);
        if (category != null) {
            AtlantisUI.open(player, new GymsUI(category, player));
        } else {
            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.GYM));
        }
    }

    private void openEliteFours(PlayerReference player) {
        Category category = Config.settings().getOnlyCategory(true);
        if (category != null) {
            AtlantisUI.open(player, new EliteFoursUI(category, player));
        } else {
            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.E4));
        }
    }
}
