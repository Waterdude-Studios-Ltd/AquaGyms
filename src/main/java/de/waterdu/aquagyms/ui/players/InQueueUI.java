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
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import lombok.AllArgsConstructor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

@AllArgsConstructor
public class InQueueUI implements Page {

    private final GymData queuingFor;
    private final Challenge challenge;

    public InQueueUI(ServerPlayer player) {
        this.queuingFor = AquaGyms.QUEUE.getActiveQueue(player);
        this.challenge = AquaGyms.QUEUE.getActiveChallenge(player);
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setTitle(this.queuingFor != null ? Config.format("queuing") : Config.format("challengeSent"))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 3);
        GymData data = this.queuingFor != null ? this.queuingFor : this.challenge.getGymData();
        NPCGym gym = data.getParent();
        String typeString;
        if(gym instanceof Gym) {
            Gym g = (Gym) gym;
            typeString = g.getTypeString();
        } else if(gym instanceof GymDataE4) {
            EliteFour e4 = ((GymDataE4)gym).getParent();
            typeString = e4.getTypeString();
        } else {
            EliteFour e4 = ((GymDataChampion)gym).getParent();
            typeString = e4.getTypeString();
        }
        buttons.add(Button.builder()
                .setName(gym.getQualifiedName())
                .addLoreLine(Config.format("typing").append(typeString))
                .addLoreLine(Config.format("difficulty").append(data.getDifficulty().getFormattedName()))
                .setItem(data.generateBadge())
                .setIndex(10)
                .build()
        );
        if(this.queuingFor != null) {
            buttons.add(Button.builder()
                    .setName(Config.format("leaveQueue"))
                    .setItem(Blocks.BARRIER)
                    .setIndex(16)
                    .build()
            );
        } else if(this.challenge != null) {
            Player p = this.challenge.getLeaderPlayerObject();
            buttons.add(Button.builder()
                    .setName(Text.of(ChatFormatting.AQUA + p.getName()))
                    .setItem(p.getSkull())
                    .setIndex(11)
                    .build()
            );
            buttons.add(Button.builder()
                    .setName(Config.format("withdrawChallenge"))
                    .setItem(Blocks.BARRIER)
                    .setIndex(16)
                    .build()
            );
        } else {
            AquaGyms.LOG.error("{} is viewing InQueueUI with neither a queue or challenge active!", player.name());
            AtlantisUI.close(player);
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == 16) {
            if(this.queuingFor != null) {
                AquaGyms.QUEUE.removeFromQueue(player);
                MessageUtils.send(Config.neutral("leftQueue"), player);
            } else if(this.challenge != null) {
                AquaGyms.QUEUE.cancelChallenges(player.uuid());
                MessageUtils.send(Config.neutral("withdrawnChallenge"), player);
                ServerPlayer leader = this.challenge.getLeaderPlayer();
                if(leader != null) {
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
