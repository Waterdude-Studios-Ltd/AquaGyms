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
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.trident.TridentLogger;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import lombok.AllArgsConstructor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

@AllArgsConstructor
public class InQueueUI implements Page {

    private final GymData queuingFor;
    private final Challenge challenge;

    public InQueueUI(ServerPlayer player) {
        this.queuingFor = AquaGyms.QUEUE.getActiveQueue(player);
        this.challenge = AquaGyms.QUEUE.getActiveChallenge(player);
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
        GymData data = this.queuingFor != null ? this.queuingFor : this.challenge.getGymData();
        NPCGym gym = data.getParent();
        String typeString;
        if (gym instanceof Gym) {
            Gym g = (Gym) gym;
            typeString = g.getTypeString();
        } else if (gym instanceof GymDataE4) {
            EliteFour e4 = ((GymDataE4)gym).getParent();
            typeString = e4.getTypeString();
        } else {
            EliteFour e4 = ((GymDataChampion)gym).getParent();
            typeString = e4.getTypeString();
        }
        buttons.collect(Button.builder()
                .name(gym.getQualifiedName())
                .loreLine(Config.format("typing").append(typeString))
                .loreLine(Config.format("difficulty").append(data.getDifficulty().getFormattedName()))
                .item(data.generateBadge())
                .index(10)
                .build()
        );
        if (this.queuingFor != null) {
            buttons.collect(Button.builder()
                    .name(Config.format("leaveQueue"))
                    .item(Blocks.BARRIER)
                    .index(16)
                    .build()
            );
        } else if (this.challenge != null) {
            Player p = this.challenge.getLeaderPlayerObject();
            buttons.collect(Button.builder()
                    .name(Text.of(ChatFormatting.AQUA + p.getName()))
                    .item(p.getSkull())
                    .index(11)
                    .build()
            );
            buttons.collect(Button.builder()
                    .name(Config.format("withdrawChallenge"))
                    .item(Blocks.BARRIER)
                    .index(16)
                    .build()
            );
        } else {
            TridentLogger.error("{} is viewing InQueueUI with neither a queue or challenge active!", player.name());
            AtlantisUI.close(player);
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == 16) {
            if (this.queuingFor != null) {
                AquaGyms.QUEUE.removeFromQueue(player);
                MessageUtils.send(Config.neutral("leftQueue"), player);
            } else if (this.challenge != null) {
                AquaGyms.QUEUE.cancelChallenges(player.uuid());
                MessageUtils.send(Config.neutral("withdrawnChallenge"), player);
                ServerPlayer leader = this.challenge.getLeaderPlayer();
                if (leader != null) {
                    MessageUtils.send(Config.neutral("withdrawnChallengeL"), player);
                }
            } else {
                AquaGyms.QUEUE.removeFromQueue(player);
                AquaGyms.QUEUE.cancelChallenges(player.uuid());
                MessageUtils.send(Config.negative("leftQueue"), player);
            }
            AtlantisUI.open(player, null);
        }
    }
}
