package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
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
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        List<GymData> gyms = gp.getLeaderOfAll();

        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = gyms.size();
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
            GymData gd = gyms.get(index);
            String[] strings = gd.getItemLore().split("\n");
            buttons.collect(Button.builder()
                    .name(strings[0])
                    .lore(strings[1])
                    .item(gd.generateBadge())
                    .index(i)
                    .build()
            );
            index++;
        }

        buttons.collect(Button.builder()
                .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getLeftButtonItem())
                .index(size)
                .build()
        );
        buttons.collect(Button.builder()
                .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                .item(Config.settings().getRightButtonItem())
                .index(size + 8)
                .build()
        );

        buttons.collect(Button.builder()
                .name(Config.format("gymsAllOpenClosed").prepend(Config.settings().getGymsOpenButtonColour()))
                .lore(TextHelper.START + Config.format("gymsAllOpenDesc"))
                .lore(TextHelper.START + Config.format("gymsAllClosedDesc"))
                .item(Config.settings().getGymsOpenButtonItem())
                .index(size + 4)
                .build()
        );
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index < 0) {
            return;
        }
        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        List<GymData> gyms = gp.getLeaderOfAll();
        if (index == size) {
            AtlantisUI.open(player, new GymManagerUI(this.page - 1, this.count));
        } else if (index == size + 8) {
            AtlantisUI.open(player, new GymManagerUI(this.page + 1, this.count));
        } else if (index == size + 4) {
            boolean open = click.style().isNormal();
            for (GymData data : gyms) {
                gp.setOpen(data, open, false);
            }
            if (Config.settings().isAnnounceGymOpenClose()) {
                if (open) {
                    MessageUtils.sendToAll(Config.neutral("openGymsAll", player.name()));
                } else {
                    MessageUtils.sendToAll(Config.neutral("closeGymsAll", player.name()));
                }
            }
        } else if (index <= size - 1) {
            int i = (this.page * size) + index;
            if (i < gyms.size()) {
                GymData gym = gyms.get(i);
                try {
                    AtlantisUI.open(player, new TeamManagerUI(gym, gp));
                } catch (PokemonImportException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
