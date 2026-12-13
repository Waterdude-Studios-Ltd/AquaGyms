package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.permission.PermissionDefault;
import de.waterdu.atlantis.permission.Permissions;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class BadgeManagerUI implements Page {

    private final ServerPlayer target;
    private final Mode mode;

    public BadgeManagerUI(ServerPlayer target, Mode mode) {
        this.target = target;
        this.mode = mode;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().badgeScreenRows())
                .title(Config.format(this.mode == Mode.GIVE ? "giveBadgesUi" : "takeBadgesUi", this.target.getName()))
                .outsideScreenClick(click -> Concurrency.sync(() -> this.closeIfOffline(player)))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var leader = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var target = AquaGyms.CONFIG.get(Player.class, this.target.getUUID()).getNow(null);

        List<GymData> badges;
        if (Permissions.check(player, "aquagyms.admin", PermissionDefault.GAMEMASTER)) {
            badges = Gyms.everything();
        } else {
            badges = leader.leaderOfAll();
        }

        var size = 9 * (this.options(player).rows() - 1);
        Buttons.paged(buttons, badges, size, (gd, slot) -> {
            var owned = target.hasBadge(gd, true);
            var good = owned == (this.mode == Mode.TAKE);
            var status = owned ? Config.format("owned") : Config.format("notOwned");
            return Button.builder()
                    .name(gd.badgeName() + " " + status.prepend(good ? "<green>" : "<red>"))
                    .lore(gd.itemLore())
                    .item(gd.generateBadge())
                    .index(slot)
                    .sync()
                    .onClick(click -> this.toggleBadge(player, gd));
        });

        buttons.collect(Buttons.previousPage(size).sync().onClick(click -> this.changePage(player, click, -1)));
        buttons.collect(Buttons.nextPage(size + 8).sync().onClick(click -> this.changePage(player, click, 1)));
    }

    private boolean closeIfOffline(PlayerReference player) {
        if (player == null || this.target == null || player.entityDirect().hasDisconnected() || this.target.hasDisconnected()) {
            if (player != null) {
                MessageUtils.send(Config.negative("goneOffline"), player);
            }

            AtlantisUI.open(player, null);
            return true;
        }

        var leader = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        var target = AquaGyms.CONFIG.get(Player.class, this.target.getUUID()).getNow(null);
        if (leader == null || target == null) {
            MessageUtils.send(Config.negative("goneOffline"), player);
            AtlantisUI.open(player, null);
            return true;
        }

        return false;
    }

    private void changePage(PlayerReference player, Click click, int change) {
        if (!this.closeIfOffline(player)) {
            click.change(click.group(), change);
        }
    }

    private void toggleBadge(PlayerReference player, GymData badge) {
        if (this.closeIfOffline(player)) {
            return;
        }

        var target = AquaGyms.CONFIG.get(Player.class, this.target.getUUID()).getNow(null);
        if (this.mode == Mode.GIVE) {
            if (target.addBadge(badge, player.name())) {
                MessageUtils.send(Config.positive("giveGymBadge", badge.badgeName(), this.target.getName()), player);
            } else {
                MessageUtils.send(Config.negative("giveGymBadgeMissing", badge.badgeName(), this.target.getName()), player);
            }
        } else {
            if (target.removeBadge(badge)) {
                MessageUtils.send(Config.positive("takeGymBadge", badge.badgeName(), this.target.getName()), player);
            } else {
                MessageUtils.send(Config.negative("takeGymBadgeMissing", badge.badgeName(), this.target.getName()), player);
            }
        }

        AtlantisUI.update(player, this);
    }

    public enum Mode {
        GIVE,
        TAKE
    }
}
