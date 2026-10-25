package de.waterdu.aquagyms.ui.players.elitefour;

import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ItemHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;
import java.util.concurrent.TimeUnit;

public class EliteFourUI implements Page {

    private final EliteFour eliteFour;
    private final GymData data;
    private final int ordinal;

    private transient NPCGym warpTo = null;

    public EliteFourUI(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.getUUID()).getNow(null);
        this.eliteFour = gp.getActiveE4Challenge();
        this.data = gp.getCurrentE4Stage();
        this.ordinal = gp.getCurrentE4StageValue();
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setTitle(this.eliteFour.getQualifiedNameNoColour())
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 7);
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
        boolean gymOpen = this.data.isALeaderOnline(gp);
        if(this.data.hasRequirements(gp)) {
            long cooldown = this.data.isOnCooldown(player.uuid());
            if (cooldown <= 0) {
                if(this.eliteFour.hasPermanentNPCs()) {
                    buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY),
                            TextHelper.START + Config.format("cannotQueueE41") +
                            TextHelper.NEWLINE + Config.format("cannotQueueE42"),
                            ItemHelper.getStackFromString(Config.settings().getNoQueueButtonItem(), PixelmonItems.hard_stone),
                            10).build());
                } else {
                    if (gymOpen) {
                        buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.GREEN),
                                TextHelper.START + Config.format("playerBattle"),
                                ItemHelper.getStackFromString(Config.settings().getJoinQueueButtonItem(), PixelmonItems.metronome), 10).build());
                    } else {
                        if (this.eliteFour.hasNPCLeaders()) {
                            buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.GREEN),
                                    TextHelper.START + Config.format("npcBattle"),
                                    ItemHelper.getStackFromString(Config.settings().getJoinQueueButtonItem(), PixelmonItems.metronome), 10).build());
                        } else {
                            buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY), TextHelper.START +
                                    (this.ordinal == 4 ? Config.format("noChampOnline") : Config.format("noE4Online")),
                                    ItemHelper.getStackFromString(Config.settings().getNoQueueButtonItem(), PixelmonItems.hard_stone), 10).build());
                        }
                    }
                }
            } else {
                buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY),
                        TextHelper.START + Config.format("cooldown") +
                        TextHelper.NEWLINE + TimeHelper.millisecondsToHoursAndMinutes(cooldown),
                        ItemHelper.getStackFromString(Config.settings().getNoQueueButtonItem(), PixelmonItems.hard_stone), 10).build());
            }
        } else {
            buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY), this.data.getRequirementsLore(true),
                    ItemHelper.getStackFromString(Config.settings().getNoQueueButtonItem(), PixelmonItems.hard_stone), 10).build());
        }

        buttons.add(Button.of(this.eliteFour.getQualifiedName(), TextHelper.START + Config.format("versus") + ChatFormatting.WHITE +
                this.eliteFour.getLeaderTitle(this.ordinal) + TextHelper.NEWLINE + Config.format("typing") +
                this.eliteFour.getTypeStringForOrdinal(this.ordinal) +
                TextHelper.NEWLINE + Config.format("difficulty") + this.data.getDifficulty().getFormattedName() +
                TextHelper.NEWLINE + TextHelper.NEWLINE + this.data.getRuleString(),
                this.eliteFour.getDisplay(), 12).build());

        buttons.add(Button.of(Config.format("forfeit").prepend(ChatFormatting.DARK_RED), null, new ItemStack(Blocks.TNT), 16).build());

        StringBuilder checkpointStr = new StringBuilder();
        for(Integer checkpoint : this.eliteFour.getCheckpoints()) {
            if(checkpointStr.length() != 0) {
                checkpointStr.append(TextHelper.NEWLINE);
            }
            checkpointStr.append(this.eliteFour.getLeaderTitle(checkpoint));
        }

        buttons.add(Button.of(Config.format("checkpoints").prepend(Config.settings().getE4CheckpointButtonColour()),
                TextHelper.START + (checkpointStr.length() == 0 ? Config.format("noCheckpoints").prepend(ChatFormatting.RED) : checkpointStr),
                ItemHelper.getStackFromString(Config.settings().getE4CheckpointButtonItem(), Items.NETHER_STAR), 13).build());

        if(this.data.getParent().hasWarp()) {
            if(!this.data.isMeetRequirementsToWarp() || this.data.hasRequirements(gp)) {
                buttons.add(Button.of(Config.format("warpE4").prepend(ChatFormatting.LIGHT_PURPLE), null,
                        ItemHelper.getStackFromString(Config.settings().getWarpButtonItem(), Items.ENDER_EYE), 14).build());
            } else {
                buttons.add(Button.of(Config.format("warpE4").prepend(ChatFormatting.RED),
                        TextHelper.START + Config.format("warpE4Badges"),
                        ItemHelper.getStackFromString(Config.settings().getCantWarpButtonItem(), Items.ENDER_PEARL), 14).build());
            }
        } else {
            buttons.add(Button.of(Config.format("warpE4").prepend(ChatFormatting.RED),
                    TextHelper.START + Config.format("warpE4Cant"),
                    ItemHelper.getStackFromString(Config.settings().getCantWarpButtonItem(), Items.ENDER_PEARL), 14).build());
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == 10) {
            Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
            boolean gymOpen = this.data.isALeaderOnline(gp);
            boolean canUseNPCs = this.eliteFour.hasNPCLeaders();
            if((gymOpen || canUseNPCs) && !this.eliteFour.hasPermanentNPCs()) {
                if(this.data.isOnCooldown(player.uuid()) <= 0 && this.data.hasRequirements(gp)) {
                    String response = AquaGyms.QUEUE.addToQueue(player, this.data);
                    if (response.isEmpty()) {
                        MessageUtils.send(Config.neutral("joinedQueue", this.eliteFour.getLeaderTitle(this.ordinal),
                                        this.eliteFour.getQualifiedName(),
                                        this.data.getDifficulty().getFormattedName()),
                                player);
                    } else {
                        MessageUtils.send(Config.negative("joinedQueueError", response), player);
                    }
                    AtlantisUI.open(player, null);
                }
            }
        } else if(index == 16) {
            Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
            gp.onForfeitE4Battle();
            AtlantisUI.open(player, null);
        } else if(index == 14) {
            Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
            if(this.eliteFour.hasWarp()) {
                if(!this.data.isMeetRequirementsToWarp() || this.data.hasRequirements(gp)) {
                    this.warpTo = this.data.getParent();
                    AtlantisUI.open(player, null);
                }
            }
        }
    }

    @Override
    public void afterClose(PlayerReference player) {
        if(this.warpTo != null) {
            player.entity().ifPresent(entity -> AquaGyms.THREAD_POOL.schedule(() -> Concurrency.mainThread(() -> this.warpTo.teleportToWarp(entity)), 1, TimeUnit.SECONDS));
        }
    }
}
