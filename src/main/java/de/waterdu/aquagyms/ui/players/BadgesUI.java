package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

public final class BadgesUI implements Page {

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
                .rows(Config.settings().badgeScreenRows())
                .title(Config.format("badgesUi",
                        (player.is(this.player) ? "" : this.player.name() + " - ") + "Page " + (this.page + 1)))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var gp = AquaGyms.CONFIG.get(Player.class, this.player.uuid()).getNow(null);
        AquaGyms.CONFIG.get(Decorations.class).addTo(buttons, Decorations.Menu.BADGES);

        var rows = this.options(player).rows();
        var size = 9 * (rows - 1);
        var count = gp.badges().size();
        var maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        var index = this.page * size;
        for (var i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            buttons.collect(gp.badges().get(index).button(i));
            index++;
        }

        buttons.collect(Buttons.previousPage(size).sync().onClick(click -> AtlantisUI.open(player, new BadgesUI(this.player, this.page - 1))));
        buttons.collect(Buttons.nextPage(size + 8).sync().onClick(click -> AtlantisUI.open(player, new BadgesUI(this.player, this.page + 1))));
    }
}
