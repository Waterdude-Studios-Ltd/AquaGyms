package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.permission.PermissionDefault;
import de.waterdu.atlantis.permission.Permissions;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class BadgeManagerUI implements Page {

    private final ServerPlayer target;
    private final Mode mode;
    private int page;

    public BadgeManagerUI(ServerPlayer target, Mode mode) {
        this(target, mode, 0);
    }

    public BadgeManagerUI(ServerPlayer target, Mode mode, int page) {
        this.target = target;
        this.mode = mode;
        this.page = page;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().getBadgeScreenRows())
                .title(Config.format(this.mode == Mode.GIVE ? "giveBadgesUI" : "takeBadgesUI", this.target.getName()))
                .outsideScreenClick(click -> Concurrency.sync(() -> this.closeIfOffline(player)))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Player leader = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        Player target = AquaGyms.CONFIG.get(Player.class, this.target.getUUID()).getNow(null);

        List<GymData> badges;
        if (Permissions.check(player, "aquagyms.admin", PermissionDefault.GAMEMASTER)) {
            badges = Gyms.getEverything();
        } else {
            badges = leader.getLeaderOfAll();
        }

        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = badges.size();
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
            GymData gd = badges.get(index);
            int slot = i;
            if (this.mode == Mode.GIVE) {
                buttons.collect(Button.builder()
                        .name(gd.getBadgeName() + " " + (target.hasBadge(gd, true) ? Config.format("owned").prepend(ChatFormatting.RED) : Config.format("notOwned").prepend(ChatFormatting.GREEN)))
                        .loreLines(gd.getItemLore())
                        .item(gd.generateBadge())
                        .index(i)
                        .sync()
                        .onClick(click -> this.toggleBadge(player, slot))
                        .build()
                );
            } else {
                buttons.collect(Button.builder()
                        .name(gd.getBadgeName() + " " + (target.hasBadge(gd, true) ? Config.format("owned").prepend(ChatFormatting.GREEN) : Config.format("notOwned").prepend(ChatFormatting.RED)))
                        .loreLines(gd.getItemLore())
                        .item(gd.generateBadge())
                        .index(i)
                        .sync()
                        .onClick(click -> this.toggleBadge(player, slot))
                        .build()
                );
            }
            index++;
        }

        buttons.collect(Buttons.previousPage(size).sync().onClick(click -> this.changePage(player, -1)));
        buttons.collect(Buttons.nextPage(size + 8).sync().onClick(click -> this.changePage(player, 1)));
    }

    private boolean closeIfOffline(PlayerReference player) {
        if (player == null || this.target == null || player.entityDirect().hasDisconnected() || this.target.hasDisconnected()) {
            if (player != null) {
                MessageUtils.send(Config.negative("goneOffline"), player);
            }

            AtlantisUI.open(player, null);
            return true;
        }

        Player leader = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        Player target = AquaGyms.CONFIG.get(Player.class, this.target.getUUID()).getNow(null);
        if (leader == null || target == null) {
            MessageUtils.send(Config.negative("goneOffline"), player);
            AtlantisUI.open(player, null);
            return true;
        }

        return false;
    }

    private void changePage(PlayerReference player, int change) {
        if (this.closeIfOffline(player)) {
            return;
        }

        AtlantisUI.open(player, new BadgeManagerUI(this.target, this.mode, this.page + change));
    }

    private void toggleBadge(PlayerReference player, int slot) {
        if (this.closeIfOffline(player)) {
            return;
        }

        Player leader = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        Player target = AquaGyms.CONFIG.get(Player.class, this.target.getUUID()).getNow(null);
        List<GymData> badges;
        if (Permissions.check(player, "aquagyms.admin", PermissionDefault.GAMEMASTER)) {
            badges = Gyms.getEverything();
        } else {
            badges = leader.getLeaderOfAll();
        }

        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int i = (this.page * size) + slot;
        if (i >= badges.size()) {
            return;
        }

        GymData badge = badges.get(i);
        if (this.mode == Mode.GIVE) {
            if (target.addBadge(badge, player.name())) {
                MessageUtils.send(Config.positive("giveGymBadge", badge.getBadgeName(), this.target.getName()), player);
            } else {
                MessageUtils.send(Config.negative("giveGymBadgeMissing", badge.getBadgeName(), this.target.getName()), player);
            }
        } else {
            if (target.removeBadge(badge)) {
                MessageUtils.send(Config.positive("takeGymBadge", badge.getBadgeName(), this.target.getName()), player);
            } else {
                MessageUtils.send(Config.negative("takeGymBadgeMissing", badge.getBadgeName(), this.target.getName()), player);
            }
        }

        AtlantisUI.open(player, this);
    }

    public enum Mode {
        GIVE,
        TAKE
    }
}
