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
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.Set;

public class CategoriesUI implements Page {

    private final Mode mode;

    public CategoriesUI(Mode mode) {
        this.mode = mode;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setRows(Config.settings().getCategoryScreenRows())
                .setTitle(this.mode == Mode.GYM ? Config.format("gyms") : Config.format("eliteFours"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 1);

        Settings settings = Config.settings();

        for(Category category : settings.getCategories()) {
            if(category.getDisplayIndex() > -1) {
                if ((this.mode == Mode.GYM && category.isGym()) || (this.mode == Mode.E4 && category.isE4())) {
                    buttons.add(Button.builder()
                            .setName(category.getName())
                            .setItem(category.generateDisplayItem())
                            .setIndex(category.getDisplayIndex())
                            .build());
                }
            }
        }

        int i = settings.getCategoryPageGoBackIndex();
        if(i > -1) {
            buttons.add(Button.builder()
                    .setName(Config.format("back").prepend(ChatFormatting.RED.toString()))
                    .setItem(settings.goBackButton)
                    .setIndex(i)
                    .build());
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        for(Category category : Config.settings().getCategories()) {
            if(category.getDisplayIndex() == index && ((this.mode == Mode.GYM && category.isGym()) || (this.mode == Mode.E4 && category.isE4()))) {
                AtlantisUI.open(player, this.mode == Mode.GYM ? new GymsUI(category, player) : new EliteFoursUI(category, player));
            }
        }
        int i = Config.settings().getCategoryPageGoBackIndex();
        if(i > -1 && i == index) {
            AtlantisUI.open(player, new GymOrE4UI());
        }
    }

    public enum Mode {

        GYM,
        E4,
        ;
    }
}
