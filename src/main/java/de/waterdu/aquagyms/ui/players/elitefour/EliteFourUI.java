package de.waterdu.aquagyms.ui.players.elitefour;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TimeHelper;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.TimeUnit;

public class EliteFourUI implements Page {

    private final EliteFour eliteFour;
    private final GymData data;
    private final int ordinal;

    private transient NPCGym warpTo = null;

    public EliteFourUI(ServerPlayer player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null);
        this.eliteFour = gp.getActiveE4Challenge();
        this.data = gp.getCurrentE4Stage();
        this.ordinal = gp.getCurrentE4StageValue();
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .title(this.eliteFour.getQualifiedNameNoColour())
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 7);
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        boolean gymOpen = this.data.isALeaderOnline(gp);
        if (this.data.hasRequirements(gp)) {
            long cooldown = this.data.isOnCooldown(player.uuid());
            if (cooldown <= 0) {
                if (this.eliteFour.hasPermanentNPCs()) {
                    buttons.collect(Button.builder()
                            .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                            .lore(TextHelper.START + Config.format("cannotQueueE41"))
                            .lore(TextHelper.START + Config.format("cannotQueueE42"))
                            .item(Config.settings().getNoQueueButtonItem().newStack())
                            .index(10)
                            .build()
                    );
                } else {
                    if (gymOpen) {
                        buttons.collect(Button.builder()
                                .name(Config.format("joinQueue").prepend(ChatFormatting.GREEN))
                                .lore(TextHelper.START + Config.format("playerBattle"))
                                .item(Config.settings().getJoinQueueButtonItem().newStack())
                                .index(10)
                                .build()
                        );
                    } else {
                        if (this.eliteFour.hasNPCLeaders()) {
                            buttons.collect(Button.builder()
                                    .name(Config.format("joinQueue").prepend(ChatFormatting.GREEN))
                                    .lore(TextHelper.START + Config.format("npcBattle"))
                                    .item(Config.settings().getJoinQueueButtonItem().newStack())
                                    .index(10)
                                    .build()
                            );
                        } else {
                            buttons.collect(Button.builder()
                                    .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                    .lore(TextHelper.START + (this.ordinal == 4 ? Config.format("noChampOnline") : Config.format("noE4Online")))
                                    .item(Config.settings().getNoQueueButtonItem().newStack())
                                    .index(10)
                                    .build()
                            );
                        }
                    }
                }
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                        .lore(TextHelper.START + Config.format("cooldown"))
                        .lore(TextHelper.START + TimeHelper.millisecondsToHoursAndMinutes(cooldown))
                        .item(Config.settings().getNoQueueButtonItem().newStack())
                        .index(10)
                        .build()
                );
            }
        } else {
            buttons.collect(Button.builder()
                    .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                    .lore(this.data.getRequirementsLore(true))
                    .item(Config.settings().getNoQueueButtonItem().newStack())
                    .index(10)
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(this.eliteFour.getQualifiedName())
                .lore(TextHelper.START + Config.format("versus") + ChatFormatting.WHITE + this.eliteFour.getLeaderTitle(this.ordinal))
                .lore(TextHelper.START + Config.format("typing") + this.eliteFour.getTypeStringForOrdinal(this.ordinal))
                .lore(TextHelper.START + Config.format("difficulty") + this.data.getDifficulty().getFormattedName())
                .blankLoreLine()
                .lore(TextHelper.START + this.data.getRuleString())
                .item(this.eliteFour.getDisplay())
                .index(12)
                .build()
        );

        buttons.collect(Button.builder()
                .name(Config.format("forfeit").prepend(ChatFormatting.DARK_RED))
                .item(new ItemStack(Blocks.TNT))
                .index(16)
                .build()
        );

        StringBuilder checkpointStr = new StringBuilder();
        for (Integer checkpoint : this.eliteFour.getCheckpoints()) {
            if (checkpointStr.length() != 0) {
                checkpointStr.append(TextHelper.NEWLINE);
            }
            checkpointStr.append(this.eliteFour.getLeaderTitle(checkpoint));
        }

        buttons.collect(Button.builder()
                .name(Config.format("checkpoints").prepend(Config.settings().getE4CheckpointButtonColour()))
                .lore(TextHelper.START + (checkpointStr.length() == 0 ? Config.format("noCheckpoints").prepend(ChatFormatting.RED) : checkpointStr))
                .item(Config.settings().getE4CheckpointButtonItem().newStack())
                .index(13)
                .build()
        );

        if (this.data.getParent().hasWarp()) {
            if (!this.data.isMeetRequirementsToWarp() || this.data.hasRequirements(gp)) {
                buttons.collect(Button.builder()
                        .name(Config.format("warpE4").prepend(ChatFormatting.LIGHT_PURPLE))
                        .item(Config.settings().getWarpButtonItem().newStack())
                        .index(14)
                        .build()
                );
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("warpE4").prepend(ChatFormatting.RED))
                        .lore(TextHelper.START + Config.format("warpE4Badges"))
                        .item(Config.settings().getCantWarpButtonItem().newStack())
                        .index(14)
                        .build()
                );
            }
        } else {
            buttons.collect(Button.builder()
                    .name(Config.format("warpE4").prepend(ChatFormatting.RED))
                    .lore(TextHelper.START + Config.format("warpE4Cant"))
                    .item(Config.settings().getCantWarpButtonItem().newStack())
                    .index(14)
                    .build()
            );
        }
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == 10) {
            Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
            boolean gymOpen = this.data.isALeaderOnline(gp);
            boolean canUseNPCs = this.eliteFour.hasNPCLeaders();
            if ((gymOpen || canUseNPCs) && !this.eliteFour.hasPermanentNPCs()) {
                if (this.data.isOnCooldown(player.uuid()) <= 0 && this.data.hasRequirements(gp)) {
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
        } else if (index == 16) {
            Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
            gp.onForfeitE4Battle();
            AtlantisUI.open(player, null);
        } else if (index == 14) {
            Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
            if (this.eliteFour.hasWarp()) {
                if (!this.data.isMeetRequirementsToWarp() || this.data.hasRequirements(gp)) {
                    this.warpTo = this.data.getParent();
                    AtlantisUI.open(player, null);
                }
            }
        }
    }

    @Override
    public void afterClose(PlayerReference player) {
        if (this.warpTo != null) {
            player.entity().ifPresent(entity -> AquaGyms.THREAD_POOL.schedule(() -> Concurrency.sync(() -> this.warpTo.teleportToWarp(entity)), 1, TimeUnit.SECONDS));
        }
    }
}
