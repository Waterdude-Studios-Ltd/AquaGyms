package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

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
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().getBadgeScreenRows())
                .title(Config.format("badgesUI",
                        (player.is(this.player) ? "" : this.player.name() + " - ") + "Page " + (this.page + 1)))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Player gp = AquaGyms.CONFIG.get(Player.class, this.player.uuid()).getNow(null);
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 2);

        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = gp.getBadges().size();
        int maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        int index = this.page * size;
        for (int i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            buttons.collect(gp.getBadge(index).getBadgeButton(i));
            index++;
        }

        buttons.collect(Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .item(Config.settings().getLeftButtonItem())
                .index(size)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour().toString()))
                .item(Config.settings().getRightButtonItem())
                .index(size + 8)
                .build()
        );
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        if (index == size) {
            AtlantisUI.open(player, new BadgesUI(this.player, this.page - 1));
        } else if (index == size + 8) {
            AtlantisUI.open(player, new BadgesUI(this.player, this.page + 1));
        }
    }
}
