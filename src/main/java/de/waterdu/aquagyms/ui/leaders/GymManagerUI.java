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

import java.util.List;

public class GymManagerUI implements Page {

    private int page;
    private final int count;

    public GymManagerUI() {
        this(0, 0);
    }

    public GymManagerUI(int page, int count) {
        this.page = page;
        this.count = count;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().getManageGymsScreenRows())
                .title(Config.format("management"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var gyms = gp.getLeaderOfAll();

        var rows = this.options(player).rows();
        var size = 9 * (rows - 1);
        var count = gyms.size();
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
            var gd = gyms.get(index);
            var strings = gd.getItemLore().split("\n");
            var slot = i;
            buttons.collect(Button.builder()
                    .name(strings[0])
                    .loreLines(strings[1])
                    .item(gd.generateBadge())
                    .index(slot)
                    .sync()
                    .onClick(click -> this.openTeamManager(player, slot))
                    .build()
            );
            index++;
        }

        buttons.collect(Buttons.previousPage(size).sync().onClick(click -> AtlantisUI.open(player, new GymManagerUI(this.page - 1, this.count))));
        buttons.collect(Buttons.nextPage(size + 8).sync().onClick(click -> AtlantisUI.open(player, new GymManagerUI(this.page + 1, this.count))));

        buttons.collect(Button.builder()
                .name(Config.format("gymsAllOpenClosed").prepend(Config.settings().getGymsOpenButtonColour()))
                .loreLines(TextHelper.START + Config.format("gymsAllOpenDesc"))
                .loreLines(TextHelper.START + Config.format("gymsAllClosedDesc"))
                .item(Config.settings().getGymsOpenButtonItem())
                .index(size + 4)
                .sync()
                .onClick(click -> this.setAllOpen(player, click))
                .build()
        );
    }

    private void setAllOpen(PlayerReference player, Click click) {
        var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var gyms = gp.getLeaderOfAll();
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

    private void openTeamManager(PlayerReference player, int slot) {
        var rows = this.options(player).rows();
        var size = 9 * (rows - 1);
        var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var gyms = gp.getLeaderOfAll();
        var i = (this.page * size) + slot;
        if (i < gyms.size()) {
            var gym = gyms.get(i);
            try {
                AtlantisUI.open(player, new TeamManagerUI(gym, gp));
            } catch (PokemonImportException e) {
                e.printStackTrace();
            }
        }
    }
}
