package de.waterdu.aquagyms.ui.players.gym;

import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.battles.BattleRegistry;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ItemHelper;
import de.waterdu.aquagyms.helper.LevelHelper;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.RandomHelper;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.pixelmon.util.EconomyUtils;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.concurrency.Concurrency;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;

import java.util.Set;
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
        if(!this.gym.getAllowedDifficultyIDs().isEmpty()) {
            while (!this.gym.getAllowedDifficultyIDs().contains(this.difficulty.getUuid())) {
                this.difficulty = Config.settings().getNextGymDifficulty(this.difficulty);
            }
        }
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder()
                .setInventoryHidden(true)
                .setRows(Config.settings().getLeadersScreenRows())
                .setTitle(ChatFormatting.getTextWithoutFormattingCodes(Config.format("gymLeaders", this.gym.getQualifiedName()).get()))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 5);
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
        PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
        GymData data = this.gym.getData(this.difficulty);
        boolean minLevelReq = true;
        for(Pokemon pokemon : pps.getAll()) {
            if(pokemon != null && pokemon.getPokemonLevel() < data.getMinLevel()) {
                minLevelReq = false;
                break;
            }
        }
        boolean gymOpen = false;
        int index = 0;
        for(GymData gd : this.gym.getGymData()) {
            Difficulty difficulty = gd.getDifficulty();
            if(difficulty.getUuid().equals(this.difficulty.getUuid())) {
                for (de.waterdu.aquagyms.gym.structures.data.Player leader : gd.getLeaders()) {
                    ServerPlayer leaderPlayer = leader.getPlayer();
                    Button.Builder builder = Button.builder()
                            .setItem(leader.getSkull())
                            .setIndex(index++);
                    Text name = Config.format("leaderName", leader.getName());
                    if(leader.showStats()) {
                        builder.addLoreLine(ChatFormatting.GREEN + "W " + leader.getWins() + ChatFormatting.GRAY + " - " +
                                        ChatFormatting.RED + "L " + leader.getLosses() + ChatFormatting.GRAY + " - " +
                                        ChatFormatting.YELLOW + "D " + leader.getDraws());
                    }
                    if(leaderPlayer != null) {
                        Player lgp = AquaGyms.CONFIG.getFor(Player.class, leaderPlayer.getUUID()).getNow(null);
                        if(lgp.isOpen(gd)) {
                            if(BattleRegistry.getBattle(leaderPlayer) == null) {
                                builder.addLoreLine(Config.format("available"))
                                    .setName(name.prepend(ChatFormatting.GREEN.toString()));
                                gymOpen = true;
                            } else {
                                builder.addLoreLine(Config.format("inBattle"))
                                        .setName(name.prepend(ChatFormatting.RED.toString()));
                            }
                        } else {
                            builder.addLoreLine(Config.format("unavailable"))
                                    .setName(name.prepend(ChatFormatting.RED.toString()));
                        }
                    } else {
                        builder.addLoreLine(Config.format("offline"))
                                .setName(name.prepend(ChatFormatting.RED.toString()));
                    }
                    buttons.add(builder.build());
                }
            }
        }

        if(gp.hasBadge(data, false)) {
            buttons.add(Button.builder()
                    .setName(Config.format("alreadyDefeated").prepend(ChatFormatting.RED.toString()))
                    .setLore(Config.format("alreadyDefeatedGym"))
                    .setItem(data.generateBadge())
                    .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                    .build());
        }
        else {
            if(data.getFee(gp) <= 0 || EconomyUtils.hasBalance(player, data.getFee(gp))) {
                if (data.hasRequirements(gp)) {
                    if (data.hasQuestRequirements(gp)) {
                        long cooldown = data.isOnCooldown(player.uuid());
                        if (cooldown <= 0) {
                            if(minLevelReq) {
                                if (data.getParent().hasPermanentNPCs()) {
                                    buttons.add(Button.builder()
                                            .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                            .addLoreLine(Config.format("cannotQueueGym1"))
                                            .addLoreLine(Config.format("cannotQueueGym2"))
                                            .setItem(Config.settings().getNoQueueButtonItem())
                                            .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                            .build()
                                    );
                                } else {
                                    if (gymOpen) {
                                        buttons.add(Button.builder()
                                                .setName(Config.format("joinQueue").prepend(ChatFormatting.GREEN))
                                                .addLoreLine(Config.format("playerBattle"))
                                                .setItem(Config.settings().getJoinQueueButtonItem())
                                                .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                                .build()
                                        );
                                    } else {
                                        if (data.getParent().hasNPCLeaders()) {
                                            buttons.add(Button.builder()
                                                    .setName(Config.format("joinQueue").prepend(ChatFormatting.GREEN))
                                                    .addLoreLine(Config.format("npcBattle"))
                                                    .setItem(Config.settings().getJoinQueueButtonItem())
                                                    .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                                    .build()
                                            );
                                        } else {
                                            buttons.add(Button.builder()
                                                    .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                                    .addLoreLine(Config.format("noLeaders"))
                                                    .setItem(Config.settings().getNoQueueButtonItem())
                                                    .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                                    .build()
                                            );
                                        }
                                    }
                                }
                            } else {
                                buttons.add(Button.builder()
                                        .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                        .addLoreLine(Config.format("minLevelViolation", data.getMinLevel()))
                                        .setItem(Config.settings().getNoQueueButtonItem())
                                        .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                        .build()
                                );
                            }
                        } else {
                            buttons.add(Button.builder()
                                    .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                    .addLoreLine(Config.format("cooldown"))
                                    .addLoreLine(TimeHelper.millisecondsToHoursAndMinutes(cooldown).prepend(ChatFormatting.GRAY))
                                    .setItem(Config.settings().getNoQueueButtonItem())
                                    .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                    .build()
                            );
                        }
                    } else {
                        buttons.add(Button.builder()
                                .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                                .setLore(data.getQuestRequirementsLore(true))
                                .setItem(Config.settings().getNoQueueButtonItem())
                                .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                                .build()
                        );
                    }
                } else {
                    buttons.add(Button.builder()
                            .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                            .setLore(data.getRequirementsLore(true))
                            .setItem(Config.settings().getNoQueueButtonItem())
                            .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                            .build()
                    );
                }
            } else {
                buttons.add(Button.builder()
                        .setName(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                        .addLoreLine(Config.format("battleFeeCantAfford", data.getFee(gp)))
                        .setItem(Config.settings().getNoQueueButtonItem())
                        .setIndex((this.getPageOptions(player).getRows() * 9) - 8)
                        .build()
                );
            }
        }

        buttons.add(Button.of(this.difficulty.getName().prepend(this.difficulty.getColor()),
                TextHelper.START + TextHelper.NEWLINE + data.getRuleString() +
                        (this.gym.getAllowedDifficultyIDs().size() == 1 || Config.settings().getDifficulties().size() == 1 ? "" : TextHelper.NEWLINE + TextHelper.NEWLINE +
                                Config.format("difficultyCycle")),
                ItemHelper.getStackFromString(Config.settings().getRulesButtonItem(), Items.BOOK), (this.getPageOptions(player).getRows() * 9) - 6).build());

        if(data.getParent().hasWarp()) {
            if(!data.isMeetRequirementsToWarp() || data.hasRequirements(gp)) {
                buttons.add(Button.of(Config.format("warpGym").prepend(ChatFormatting.LIGHT_PURPLE), null,
                        ItemHelper.getStackFromString(Config.settings().getWarpButtonItem(), Items.ENDER_EYE), (this.getPageOptions(player).getRows() * 9) - 4).build());
            } else {
                if(data.getParent().getSpectatorPositions().isEmpty()) {
                    buttons.add(Button.of(Config.format("warpGym").prepend(ChatFormatting.RED),
                            TextHelper.START + Config.format("warpGymBadges"),
                            ItemHelper.getStackFromString(Config.settings().getCantWarpButtonItem(), Items.ENDER_PEARL), (this.getPageOptions(player).getRows() * 9) - 4).build());
                } else {
                    buttons.add(Button.of(Config.format("spectateGym").prepend(ChatFormatting.LIGHT_PURPLE), null,
                            ItemHelper.getStackFromString(Config.settings().getWarpButtonItem(), Items.ENDER_EYE), (this.getPageOptions(player).getRows() * 9) - 4).build());
                }
            }
        } else {
            if(data.getParent().getSpectatorPositions().isEmpty()) {
                buttons.add(Button.of(Config.format("warpGym").prepend(ChatFormatting.RED),
                        TextHelper.START + Config.format("warpGymCant"),
                        ItemHelper.getStackFromString(Config.settings().getCantWarpButtonItem(), Items.ENDER_PEARL), (this.getPageOptions(player).getRows() * 9) - 4).build());
            } else {
                buttons.add(Button.of(Config.format("spectateGym").prepend(ChatFormatting.LIGHT_PURPLE), null,
                        ItemHelper.getStackFromString(Config.settings().getWarpButtonItem(), Items.ENDER_EYE), (this.getPageOptions(player).getRows() * 9) - 4).build());
            }
        }

        buttons.add(Button.of(Config.format("showGyms").prepend(Config.settings().getGymsButtonColour()), null,
                ItemHelper.getStackFromString(Config.settings().getGymsButtonItem(), PixelmonItems.electric_gem), (this.getPageOptions(player).getRows() * 9) - 2).build());
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
        GymData data = this.gym.getData(this.difficulty);
        if(index == (this.getPageOptions(player).getRows() * 9) - 2) {
            AtlantisUI.open(player, this.parent);
        } else if(index == (this.getPageOptions(player).getRows() * 9) - 8) {
            PlayerPartyStorage pps = StorageProxy.getParty(player.uuid());
            boolean minLevelReq = true;
            for(Pokemon pokemon : pps.getAll()) {
                if(pokemon != null && pokemon.getPokemonLevel() < data.getMinLevel()) {
                    minLevelReq = false;
                    break;
                }
            }
            if(minLevelReq && !gp.hasBadge(data, false) && data.isOnCooldown(player.uuid()) <= 0 && data.hasRequirements(gp) &&
                        data.hasQuestRequirements(gp) && (data.getFee(gp) <= 0 || EconomyUtils.hasBalance(player, data.getFee(gp)))) {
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
        } else if(index == (this.getPageOptions(player).getRows() * 9) - 6) {
            AtlantisUI.open(player, new LeadersUI(this.parent, this.gym, Config.settings().getNextGymDifficulty(this.difficulty)));
        } else if(index == (this.getPageOptions(player).getRows() * 9) - 4) {
            if(data.getParent().hasWarp()) {
                if(!data.isMeetRequirementsToWarp() || (data.hasRequirements(gp) && data.hasQuestRequirements(gp))) {
                    this.warpTo = data.getParent();
                    AtlantisUI.open(player, null);
                } else if(!data.getParent().getSpectatorPositions().isEmpty()) {
                    this.spectate = data.getParent();
                    AtlantisUI.open(player, null);
                }
            } else if(!data.getParent().getSpectatorPositions().isEmpty()) {
                this.spectate = data.getParent();
                AtlantisUI.open(player, null);
            }
        }
    }

    @Override
    public void afterClose(PlayerReference player) {
        player.entity().ifPresent(entity -> AquaGyms.THREAD_POOL.schedule(() -> Concurrency.mainThread(() -> {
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
