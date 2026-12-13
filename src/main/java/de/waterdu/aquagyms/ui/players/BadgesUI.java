package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

public final class BadgesUI implements Page {

    private final PlayerReference player;

    public BadgesUI(PlayerReference player) {
        this.player = player;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        var owner = player.is(this.player) ? "" : this.player.name() + " - ";
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().badgeScreenRows())
                .pageTitle(page -> Config.format("badgesUi", owner + "Page " + (page + 1)))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var gp = AquaGyms.CONFIG.get(Player.class, this.player.uuid()).getNow(null);
        var size = 9 * (this.options(player).rows() - 1);
        Buttons.paged(buttons, gp.badges(), size, (badge, slot) -> badge.button(slot));

        buttons.collect(Buttons.previousPage(size).prevPage());
        buttons.collect(Buttons.nextPage(size + 8).nextPage());

        AquaGyms.CONFIG.get(Decorations.class).addTo(buttons, Decorations.Menu.BADGES);
    }
}
