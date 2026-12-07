package de.waterdu.aquagyms.ui.players.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.EconomyHelper;
import de.waterdu.aquagyms.helper.LevelHelper;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.RandomHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.concurrent.TimeUnit;

public class LeadersUI implements Page {

    private final GymsUI parent;
    private final Gym gym;
    private Difficulty difficulty;

    private transient NPCGym warpTo = null;
    private transient NPCGym spectate = null;

    public LeadersUI(GymsUI parent, Gym gym) {
        this(parent, gym, Config.settings().getDifficulties().get(0));
    }

    public LeadersUI(GymsUI parent, Gym gym, Difficulty difficulty) {
        this.parent = parent;
        this.gym = gym;
        this.difficulty = difficulty;
        if (!this.gym.getAllowedDifficultyIDs().isEmpty()) {
            while (!this.gym.getAllowedDifficultyIDs().contains(this.difficulty.getUuid())) {
                this.difficulty = Config.settings().getNextGymDifficulty(this.difficulty);
            }
        }
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .inventoryHidden(true)
                .rows(Config.settings().getLeadersScreenRows())
                .title(ChatFormatting.getTextWithoutFormattingCodes(Config.format("gymLeaders", this.gym.getQualifiedName()).get()))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 5);
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        GymData data = this.gym.getData(this.difficulty);
        boolean minLevelReq = this.meetsMinLevel(player, data);
        boolean gymOpen = false;
        int index = 0;
        for (GymData gd : this.gym.getGymData()) {
            Difficulty difficulty = gd.getDifficulty();
            if (difficulty.getUuid().equals(this.difficulty.getUuid())) {
                for (de.waterdu.aquagyms.gym.structures.data.Player leader : gd.getLeaders()) {
                    ServerPlayer leaderPlayer = leader.getPlayer();
                    Button.Builder builder = Button.builder()
                            .item(leader.getSkull())
                            .index(index++);
                    Text name = Config.format("leaderName", leader.getName());
                    if (leader.showStats()) {
                        builder.loreLine(ChatFormatting.GREEN + "W " + leader.getWins() + ChatFormatting.GRAY + " - " +
                                        ChatFormatting.RED + "L " + leader.getLosses() + ChatFormatting.GRAY + " - " +
                                        ChatFormatting.YELLOW + "D " + leader.getDraws());
                    }
                    if (leaderPlayer != null) {
                        Player lgp = AquaGyms.CONFIG.get(Player.class, leaderPlayer.getUUID()).getNow(null);
                        if (lgp.isOpen(gd)) {
                            if (!Mods.pokemon().isInBattle(leaderPlayer)) {
                                builder.loreLine(Config.format("available"))
                                    .name(name.prepend(ChatFormatting.GREEN.toString()));
                                gymOpen = true;
                            } else {
                                builder.loreLine(Config.format("inBattle"))
                                        .name(name.prepend(ChatFormatting.RED.toString()));
                            }
                        } else {
                            builder.loreLine(Config.format("unavailable"))
                                    .name(name.prepend(ChatFormatting.RED.toString()));
                        }
                    } else {
                        builder.loreLine(Config.format("offline"))
                                .name(name.prepend(ChatFormatting.RED.toString()));
                    }
                    buttons.collect(builder.build());
                }
            }
        }

        if (gp.hasBadge(data, false)) {
            buttons.collect(Button.builder()
                    .name(Config.format("alreadyDefeated").prepend(ChatFormatting.RED.toString()))
                    .loreLines(Config.format("alreadyDefeatedGym"))
                    .item(data.generateBadge())
                    .index((this.options(player).rows() * 9) - 8)
                    .sync()
                    .onClick(click -> this.joinQueue(player))
                    .build()
            );
        }
        else {
            if (data.getFee(gp) <= 0 || EconomyHelper.canProbablyAfford(player.entityDirect(), data.getFee(gp))) {
                if (data.hasRequirements(gp)) {
                    {
                        long cooldown = data.isOnCooldown(player.uuid());
                        if (cooldown <= 0) {
                            if (minLevelReq) {
                                if (data.getParent().hasPermanentNPCs()) {
                                    buttons.collect(Button.builder()
                                            .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                            .loreLine(Config.format("cannotQueueGym1"))
                                            .loreLine(Config.format("cannotQueueGym2"))
                                            .item(Config.settings().getNoQueueButtonItem())
                                            .index((this.options(player).rows() * 9) - 8)
                                            .sync()
                                            .onClick(click -> this.joinQueue(player))
                                            .build()
                                    );
                                } else {
                                    if (gymOpen) {
                                        buttons.collect(Button.builder()
                                                .name(Config.format("joinQueue").prepend(ChatFormatting.GREEN))
                                                .loreLine(Config.format("playerBattle"))
                                                .item(Config.settings().getJoinQueueButtonItem())
                                                .index((this.options(player).rows() * 9) - 8)
                                                .sync()
                                                .onClick(click -> this.joinQueue(player))
                                                .build()
                                        );
                                    } else {
                                        if (data.getParent().hasNPCLeaders()) {
                                            buttons.collect(Button.builder()
                                                    .name(Config.format("joinQueue").prepend(ChatFormatting.GREEN))
                                                    .loreLine(Config.format("npcBattle"))
                                                    .item(Config.settings().getJoinQueueButtonItem())
                                                    .index((this.options(player).rows() * 9) - 8)
                                                    .sync()
                                                    .onClick(click -> this.joinQueue(player))
                                                    .build()
                                            );
                                        } else {
                                            buttons.collect(Button.builder()
                                                    .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                                    .loreLine(Config.format("noLeaders"))
                                                    .item(Config.settings().getNoQueueButtonItem())
                                                    .index((this.options(player).rows() * 9) - 8)
                                                    .sync()
                                                    .onClick(click -> this.joinQueue(player))
                                                    .build()
                                            );
                                        }
                                    }
                                }
                            } else {
                                buttons.collect(Button.builder()
                                        .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                        .loreLine(Config.format("minLevelViolation", data.getMinLevel()))
                                        .item(Config.settings().getNoQueueButtonItem())
                                        .index((this.options(player).rows() * 9) - 8)
                                        .sync()
                                        .onClick(click -> this.joinQueue(player))
                                        .build()
                                );
                            }
                        } else {
                            buttons.collect(Button.builder()
                                    .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                    .loreLine(Config.format("cooldown"))
                                    .loreLine(TimeHelper.millisecondsToHoursAndMinutes(cooldown).prepend(ChatFormatting.GRAY))
                                    .item(Config.settings().getNoQueueButtonItem())
                                    .index((this.options(player).rows() * 9) - 8)
                                    .sync()
                                    .onClick(click -> this.joinQueue(player))
                                    .build()
                            );
                        }
                    }
                } else {
                    buttons.collect(Button.builder()
                            .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                            .loreLines(data.getRequirementsLore(true))
                            .item(Config.settings().getNoQueueButtonItem())
                            .index((this.options(player).rows() * 9) - 8)
                            .sync()
                            .onClick(click -> this.joinQueue(player))
                            .build()
                    );
                }
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                        .loreLine(Config.format("battleFeeCantAfford", data.getFee(gp)))
                        .item(Config.settings().getNoQueueButtonItem())
                        .index((this.options(player).rows() * 9) - 8)
                        .sync()
                        .onClick(click -> this.joinQueue(player))
                        .build()
                );
            }
        }

        Button.Builder rules = Button.builder()
                .name(this.difficulty.getName().prepend(this.difficulty.getColor()))
                .blankLoreLine()
                .loreLines(TextHelper.START + data.getRuleString())
                .item(Config.settings().getRulesButtonItem().newStack())
                .index((this.options(player).rows() * 9) - 6)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new LeadersUI(this.parent, this.gym, Config.settings().getNextGymDifficulty(this.difficulty))));
        if (this.gym.getAllowedDifficultyIDs().size() != 1 && Config.settings().getDifficulties().size() != 1) {
            rules.blankLoreLine().loreLines(TextHelper.START + Config.format("difficultyCycle"));
        }

        buttons.collect(rules.build());

        if (data.getParent().hasWarp()) {
            if (!data.isMeetRequirementsToWarp() || data.hasRequirements(gp)) {
                buttons.collect(Button.builder()
                        .name(Config.format("warpGym").prepend(ChatFormatting.LIGHT_PURPLE))
                        .item(Config.settings().getWarpButtonItem().newStack())
                        .index((this.options(player).rows() * 9) - 4)
                        .sync()
                        .onClick(click -> this.warp(player))
                        .build()
                );
            } else {
                if (data.getParent().getSpectatorPositions().isEmpty()) {
                    buttons.collect(Button.builder()
                            .name(Config.format("warpGym").prepend(ChatFormatting.RED))
                            .loreLines(TextHelper.START + Config.format("warpGymBadges"))
                            .item(Config.settings().getCantWarpButtonItem().newStack())
                            .index((this.options(player).rows() * 9) - 4)
                            .sync()
                            .onClick(click -> this.warp(player))
                            .build()
                    );
                } else {
                    buttons.collect(Buttons.spectateGym((this.options(player).rows() * 9) - 4).sync().onClick(click -> this.warp(player)));
                }
            }
        } else {
            if (data.getParent().getSpectatorPositions().isEmpty()) {
                buttons.collect(Button.builder()
                        .name(Config.format("warpGym").prepend(ChatFormatting.RED))
                        .loreLines(TextHelper.START + Config.format("warpGymCant"))
                        .item(Config.settings().getCantWarpButtonItem().newStack())
                        .index((this.options(player).rows() * 9) - 4)
                        .sync()
                        .onClick(click -> this.warp(player))
                        .build()
                );
            } else {
                buttons.collect(Buttons.spectateGym((this.options(player).rows() * 9) - 4).sync().onClick(click -> this.warp(player)));
            }
        }

        buttons.collect(Button.builder()
                .name(Config.format("showGyms").prepend(Config.settings().getGymsButtonColour()))
                .item(Config.settings().getGymsButtonItem().newStack())
                .index((this.options(player).rows() * 9) - 2)
                .sync()
                .onClick(click -> AtlantisUI.open(player, this.parent))
                .build()
        );
    }

    private boolean meetsMinLevel(PlayerReference player, GymData data) {
        for (var pokemon : Mods.pokemon().party(player).all()) {
            if (pokemon.level() < data.getMinLevel()) {
                return false;
            }
        }
        return true;
    }

    private void joinQueue(PlayerReference player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        GymData data = this.gym.getData(this.difficulty);
        boolean minLevelReq = this.meetsMinLevel(player, data);
        if (minLevelReq && !gp.hasBadge(data, false) && data.isOnCooldown(player.uuid()) <= 0 && data.hasRequirements(gp) &&
                    (data.getFee(gp) <= 0 || EconomyHelper.canProbablyAfford(player.entityDirect(), data.getFee(gp)))) {
            if ((data.isALeaderOnline(gp) || data.getParent().hasNPCLeaders()) && !data.getParent().hasPermanentNPCs()) {
                String response = AquaGyms.QUEUE.addToQueue(player, data);
                if (response.isEmpty()) {
                    MessageUtils.send(Config.neutral("joinedQueue2", this.gym.getQualifiedName()), player);
                } else {
                    MessageUtils.send(Config.negative("joinedQueueError2", response), player);
                }

                AtlantisUI.open(player, null);
            }
        }
    }

    private void warp(PlayerReference player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        GymData data = this.gym.getData(this.difficulty);
        if (data.getParent().hasWarp()) {
            if (!data.isMeetRequirementsToWarp() || data.hasRequirements(gp)) {
                this.warpTo = data.getParent();
                AtlantisUI.open(player, null);
            } else if (!data.getParent().getSpectatorPositions().isEmpty()) {
                this.spectate = data.getParent();
                AtlantisUI.open(player, null);
            }
        } else if (!data.getParent().getSpectatorPositions().isEmpty()) {
            this.spectate = data.getParent();
            AtlantisUI.open(player, null);
        }
    }

    @Override
    public void afterClose(PlayerReference player) {
        player.entity().ifPresent(entity -> AquaGyms.THREAD_POOL.schedule(() -> Concurrency.sync(() -> {
            if (this.warpTo != null) {
                this.warpTo.teleportToWarp(entity);
            } else if (this.spectate != null) {
                Position position = RandomHelper.getRandomElementFromCollection(this.spectate.getSpectatorPositions());
                entity.level().playSound(null, entity.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
                MessageUtils.send(Config.neutral("onSpectate", this.spectate.getQualifiedName()), player);
                PlayerHelper.teleport(entity, LevelHelper.getWorldOrOverworld(this.spectate.getDimension()), position);
                entity.level().playSound(null, entity.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.MASTER, 1F, 1F);
            }
        }), 1, TimeUnit.SECONDS));
    }
}
