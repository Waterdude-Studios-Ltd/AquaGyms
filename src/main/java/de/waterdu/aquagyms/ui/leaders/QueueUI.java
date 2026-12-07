package de.waterdu.aquagyms.ui.leaders;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.aquagyms.gym.queue.QueueData;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class QueueUI implements Page {

    private int page;

    private final List<QueueData> queue;
    private final Challenge challenge;

    public QueueUI(PlayerReference player) {
        this(0, AquaGyms.QUEUE.getQueueForLeader(player.uuid()), AquaGyms.QUEUE.getChallengeForLeader(player.uuid()));
    }

    public QueueUI(int page, List<QueueData> queue, Challenge challenge) {
        this.page = page;
        this.queue = queue;
        this.challenge = challenge;
    }

    public QueueUI(QueueUI copy, int page) {
        this.page = page;
        this.queue = copy.queue;
        this.challenge = copy.challenge;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(2)
                .title(Config.format("queueUI"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int rows = this.options(player).rows();
        int size = 9 * (rows - 1);
        int count = this.queue.size();
        int maxPage = (count - 1) / size;
        if (this.page > maxPage) {
            this.page = 0;
        }
        if (this.page < 0) {
            this.page = maxPage;
        }

        if (this.page != 0) {
            buttons.collect(Button.builder()
                    .name(Config.format("prevPage").prepend(Config.settings().getLeftRightButtonColour()))
                    .item(Config.settings().getLeftButtonItem())
                    .index(size)
                    .build()
            );
        }
        if (this.page != maxPage) {
            buttons.collect(Button.builder()
                    .name(Config.format("nextPage").prepend(Config.settings().getLeftRightButtonColour()))
                    .item(Config.settings().getRightButtonItem())
                    .index(size + 8)
                    .build()
            );
        }

        int index = this.page * size;
        for (int i = 0; i < size; i++) {
            if (index >= count) {
                break;
            }
            QueueData queueData = this.queue.get(index);
            buttons.collect(queueData.getButton(index, i));
            index++;
        }

        if (this.challenge != null) {
            buttons.collect(this.challenge.getButton(13));
        } else {
            buttons.collect(new Button.Builder()
                    .name(Config.format("noChallenger").prepend(ChatFormatting.RED))
                    .item(Blocks.BARRIER)
                    .index(13)
                    .build()
            );
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);

        if (index == -999) {
            AtlantisUI.open(player, new QueueUI(player));
        } else if (index == 13) {
            if (this.challenge != null) {
                if (click.style().isShift()) {
                    ServerPlayer challenger = this.challenge.getChallengerPlayer();
                    if (challenger != null) {
                        MessageUtils.send(Config.neutral("cancelledChallengeByLeader", player.name(), this.challenge.getGymData().getVenueName()), challenger);
                    }
                    AquaGyms.QUEUE.cancelChallenges(this.challenge.getChallenger());
                    AtlantisUI.open(player, new QueueUI(player));
                } else {
                    AtlantisUI.open(player, null);
                    try {
                        Gyms.acceptChallenge(player.entityDirect(), gp);
                    } catch (PokemonImportException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else if (index == 9) {
            AtlantisUI.open(player, new QueueUI(this, this.page - 1));
        } else if (index == 17) {
            AtlantisUI.open(player, new QueueUI(this, this.page + 1));
        } else {
            int rows = this.options(player).rows();
            int size = 9 * (rows - 1);
            int i = (this.page * size) + index;
            if (i >= 0 && i < this.queue.size()) {
                QueueData data = this.queue.get(i);
                if (click.style().isShift()) {
                    ServerPlayer challenger = data.getPlayerEntity();
                    if (challenger != null) {
                        MessageUtils.send(Config.neutral("removedFromQueue", player.name(), data.getData().getVenueName()), challenger);
                    }
                } else {
                    if (this.challenge != null) {
                        ServerPlayer challenger = this.challenge.getChallengerPlayer();
                        if (challenger != null) {
                            MessageUtils.send(Config.neutral("cancelledChallengeByLeader", player.name(), this.challenge.getGymData().getVenueName()), challenger);
                        }
                        AquaGyms.QUEUE.cancelChallenges(this.challenge.getChallenger());
                    }
                    AquaGyms.QUEUE.addChallenge(new Challenge(player.uuid(), player.name(), data.getData().getID(),
                            data.getPlayer(), data.getName()));
                    for (RewardCommand rc : data.getData().getChallengeCommandsPlayer()) {
                        CommandExecutor.run(rc, false, AquaGyms.CONFIG.get(Player.class, data.getPlayer()).getNow(null), data.getData(), player.entityDirect());
                    }
                }
                AquaGyms.QUEUE.removeFromQueue(data.getPlayer());
                AtlantisUI.open(player, new QueueUI(player));
            }
        }
    }
}
