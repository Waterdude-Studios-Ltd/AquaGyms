package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;

public final class GymManagerUI implements Page {

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().manageGymsScreenRows())
                .title(Config.format("management"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var gyms = gp.leaderOfAll();

        var size = 9 * (this.options(player).rows() - 1);
        Buttons.paged(buttons, gyms, size, (gd, slot) -> {
            var strings = gd.itemLore().split("\n");
            return Button.builder()
                    .name(strings[0])
                    .lore(strings[1])
                    .item(gd.generateBadge())
                    .index(slot)
                    .sync()
                    .onClick(click -> this.openTeamManager(player, gd));
        });

        buttons.collect(Buttons.previousPage(size).prevPage());
        buttons.collect(Buttons.nextPage(size + 8).nextPage());

        buttons.collect(Button.builder()
                .name(Config.format("gymsAllOpenClosed").prepend(Config.settings().gymsOpenButtonColour()))
                .loreLines(TextHelper.START + Config.format("gymsAllOpenDesc"))
                .loreLines(TextHelper.START + Config.format("gymsAllClosedDesc"))
                .item(Config.settings().gymsOpenButtonItem())
                .index(size + 4)
                .sync()
                .onClick(click -> this.setAllOpen(player, click))
                .build()
        );
    }

    private void setAllOpen(PlayerReference player, Click click) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var gyms = gp.leaderOfAll();
        var open = click.style().isNormal();
        for (var data : gyms) {
            gp.setOpen(data, open, false);
        }

        if (Config.settings().isAnnounceGymOpenClose()) {
            if (open) {
                MessageUtils.sendToAll(Config.neutral("openGymsAll", player.name()));
            } else {
                MessageUtils.sendToAll(Config.neutral("closeGymsAll", player.name()));
            }
        }
    }

    private void openTeamManager(PlayerReference player, GymData gym) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        try {
            AtlantisUI.open(player, new TeamManagerUI(gym, gp));
        } catch (PokemonImportException e) {
            e.printStackTrace();
        }
    }
}
