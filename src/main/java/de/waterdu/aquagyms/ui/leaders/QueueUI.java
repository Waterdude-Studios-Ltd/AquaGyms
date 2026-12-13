package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.aquagyms.gym.queue.QueueData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.stream.IntStream;

public final class QueueUI implements Page {

    private final List<QueueData> queue;
    private final Challenge challenge;

    public QueueUI(PlayerReference player) {
        this.queue = AquaGyms.QUEUE.queueForLeader(player.uuid());
        this.challenge = AquaGyms.QUEUE.challengeForLeader(player.uuid());
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(2)
                .title(Config.format("queueUi"))
                .outsideScreenClick(click -> Concurrency.sync(() -> AtlantisUI.open(player, new QueueUI(player))))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        var size = 9 * (this.options(player).rows() - 1);
        var ordinals = IntStream.range(0, this.queue.size()).boxed().toList();
        var pages = Buttons.paged(buttons, ordinals, size, (ordinal, slot) -> this.queue.get(ordinal).button(ordinal, slot)
                .sync()
                .onClick(click -> this.respondToQueueEntry(player, click, this.queue.get(ordinal)))
        );
        Buttons.pageButtons(buttons, pages, () -> Buttons.previousPage(size), () -> Buttons.nextPage(size + 8));

        if (this.challenge != null) {
            buttons.collect(this.challenge.button(13).sync().onClick(click -> this.respondToChallenge(player, click)));
        } else {
            buttons.collect(new Button.Builder()
                    .name(Config.format("noChallenger").prepend("<red>"))
                    .item(Blocks.BARRIER)
                    .index(13)
                    .build()
            );
        }
    }

    private void respondToChallenge(PlayerReference player, Click click) {
        if (click.style().isShift()) {
            var challenger = this.challenge.challengerPlayer();
            if (challenger != null) {
                MessageUtils.send(Config.neutral("cancelledChallengeByLeader", player.name(), this.challenge.gymData().venueName()), challenger);
            }

            AquaGyms.QUEUE.cancelChallenges(this.challenge.challenger());
            AtlantisUI.open(player, new QueueUI(player));
        } else {
            var gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
            AtlantisUI.open(player, null);
            try {
                Gyms.acceptChallenge(player.entityDirect(), gp);
            } catch (PokemonImportException e) {
                e.printStackTrace();
            }
        }
    }

    private void respondToQueueEntry(PlayerReference player, Click click, QueueData data) {
        if (click.style().isShift()) {
            var challenger = data.playerEntity();
            if (challenger != null) {
                MessageUtils.send(Config.neutral("removedFromQueue", player.name(), data.data().venueName()), challenger);
            }
        } else {
            if (this.challenge != null) {
                var challenger = this.challenge.challengerPlayer();
                if (challenger != null) {
                    MessageUtils.send(Config.neutral("cancelledChallengeByLeader", player.name(), this.challenge.gymData().venueName()), challenger);
                }

                AquaGyms.QUEUE.cancelChallenges(this.challenge.challenger());
            }

            AquaGyms.QUEUE.addChallenge(new Challenge(player.uuid(), player.name(), data.data().id(),
                    data.player(), data.name()));
            for (var rc : data.data().vsPlayer().challengeCommands()) {
                CommandExecutor.run(rc, false, AquaGyms.CONFIG.get(Player.class, data.player()).getNow(null), data.data(), player.entityDirect());
            }
        }

        AquaGyms.QUEUE.removeFromQueue(data.player());
        AtlantisUI.open(player, new QueueUI(player));
    }
}
