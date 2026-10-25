package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

import java.util.Set;

public class BadgesUI implements Page {

    private int page;
    private final PlayerReference player;

    public BadgesUI(PlayerReference player) {
        this(player, 0);
    }

    public BadgesUI(PlayerReference player, int page) {
        this.page = page;
        this.player = player;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setRows(Config.settings().getBadgeScreenRows())
                .setTitle(Config.format("badgesUI",
                        (player.is(this.player) ? "" : this.player.name() + " - ") + "Page " + (this.page + 1)))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, this.player.uuid()).getNow(null);
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 2);

        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        int count = gp.getBadges().size();
        int maxPage = (count - 1) / size;
        if(this.page > maxPage) {
            this.page = 0;
        }
        if(this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for(int i = 0; i < size; i++) {
            if(index >= count) {
                break;
            }
            buttons.add(gp.getBadge(index).getBadgeButton(i));
            index++;
        }

        buttons.add(Button.builder()
                .setName(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .setItem(Config.settings().getLeftButtonItem())
                .setIndex(size)
                .build());
        buttons.add(Button.builder()
                .setName(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .setItem(Config.settings().getRightButtonItem())
                .setIndex(size + 8)
                .build());
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        int rows = this.getPageOptions(player).getRows();
        int size = 9 * (rows - 1);
        if(index == size) {
            AtlantisUI.open(player, new BadgesUI(this.player, this.page - 1));
        } else if(index == size + 8) {
            AtlantisUI.open(player, new BadgesUI(this.player, this.page + 1));
        }
    }
}
