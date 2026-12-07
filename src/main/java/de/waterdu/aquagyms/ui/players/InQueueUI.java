package de.waterdu.aquagyms.ui.players;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.data.Player;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

public class InQueueUI implements Page {

    private final GymData queuingFor;
    private final Challenge challenge;

    public InQueueUI(GymData queuingFor, Challenge challenge) {
        this.queuingFor = queuingFor;
        this.challenge = challenge;
    }

    public InQueueUI(ServerPlayer player) {
        this.queuingFor = AquaGyms.QUEUE.activeQueue(player);
        this.challenge = AquaGyms.QUEUE.activeChallenge(player);
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .title(this.queuingFor != null ? Config.format("queuing") : Config.format("challengeSent"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 3);
        var data = this.queuingFor != null ? this.queuingFor : this.challenge.gymData();
        var gym = data.parent();
        String typeString;
        if (gym instanceof Gym) {
            var g = (Gym) gym;
            typeString = g.typeString();
        } else if (gym instanceof GymDataE4) {
            var e4 = ((GymDataE4)gym).parent();
            typeString = e4.typeString();
        } else {
            var e4 = ((GymDataChampion)gym).parent();
            typeString = e4.typeString();
        }
        buttons.collect(Button.builder()
                .name(gym.qualifiedName())
                .loreLine(Config.format("typing").append(typeString))
                .loreLine(Config.format("difficulty").append(data.difficulty().formattedName()))
                .item(data.generateBadge())
                .index(10)
                .build()
        );
        if (this.queuingFor != null) {
            buttons.collect(Button.builder()
                    .name(Config.format("leaveQueue"))
                    .item(Blocks.BARRIER)
                    .index(16)
                    .sync()
                    .onClick(click -> this.leaveQueue(player))
                    .build()
            );
        } else if (this.challenge != null) {
            var p = this.challenge.leaderPlayerObject();
            buttons.collect(Button.builder()
                    .name(Text.of("<aqua>" + p.name()))
                    .item(p.skull())
                    .index(11)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(Config.format("withdrawChallenge"))
                    .item(Blocks.BARRIER)
                    .index(16)
                    .sync()
                    .onClick(click -> this.withdrawChallenge(player))
                    .build()
            );
        } else {
            TridentLogger.error("{} is viewing InQueueUI with neither a queue or challenge active!", player.name());
            AtlantisUI.close(player);
        }
    }

    private void leaveQueue(PlayerReference player) {
        AquaGyms.QUEUE.removeFromQueue(player);
        MessageUtils.send(Config.neutral("leftQueue"), player);
        AtlantisUI.open(player, null);
    }

    private void withdrawChallenge(PlayerReference player) {
        AquaGyms.QUEUE.cancelChallenges(player.uuid());
        MessageUtils.send(Config.neutral("withdrawnChallenge"), player);
        var leader = this.challenge.leaderPlayer();
        if (leader != null) {
            MessageUtils.send(Config.neutral("withdrawnChallengeL"), player);
        }

        AtlantisUI.open(player, null);
    }
}
