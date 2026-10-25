package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.ui.players.elitefour.EliteFoursUI;
import de.waterdu.aquagyms.ui.players.gym.GymsUI;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.Set;

public class GymOrE4UI implements Page {

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 0);
        buttons.add(Button.builder()
                .setName(Config.format("gyms").prepend(Config.settings().getGymsButtonColour().toString()))
                .setItem(Config.settings().getGymsButtonItem())
                .setIndex(11)
                .build()
        );
        buttons.add(Button.builder()
                .setName(Config.format("eliteFours").prepend(Config.settings().getE4ButtonColour().toString()))
                .setItem(Config.settings().getE4ButtonItem())
                .setIndex(15)
                .build()
        );
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setTitle(Config.format("mainUI"))
                .build();
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == 11) {
            Category category = Config.settings().getOnlyCategory(false);
            if(category != null) {
                AtlantisUI.open(player, new GymsUI(category, player));
            } else {
                AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.GYM));
            }
        } else if(index == 15) {
            Category category = Config.settings().getOnlyCategory(true);
            if(category != null) {
                AtlantisUI.open(player, new EliteFoursUI(category, player));
            } else {
                AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.E4));
            }
        }
    }
}
