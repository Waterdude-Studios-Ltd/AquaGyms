package de.waterdu.aquagyms.ui.players.elitefour;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.aquagyms.helper.TimeHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;

public class EliteFourPreviewUI implements Page {

    private final EliteFoursUI parent;
    private final EliteFour eliteFour;
    private Difficulty difficulty;
    private final GymData first;

    public EliteFourPreviewUI(EliteFoursUI parent, EliteFour eliteFour) {
        this(parent, eliteFour, Config.settings().getE4Difficulties().get(0));
    }

    public EliteFourPreviewUI(EliteFoursUI parent, EliteFour eliteFour, Difficulty difficulty) {
        this.parent = parent;
        this.eliteFour = eliteFour;
        this.difficulty = difficulty;
        if (!this.eliteFour.getAllowedDifficultyIDs().isEmpty()) {
            while (!this.eliteFour.getAllowedDifficultyIDs().contains(this.difficulty.getUuid())) {
                this.difficulty = Config.settings().getNextE4Difficulty(this.difficulty);
            }
        }
        this.first = ((GymDataE4)this.eliteFour.getData(this.difficulty, 0)).getData();;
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
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 9);
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);

        if (gp.hasBadge(this.eliteFour.getDataChampion(this.difficulty).getData(), false)) {
            buttons.collect(Button.builder()
                    .name(Config.format("alreadyDefeated").prepend(ChatFormatting.GOLD))
                    .loreLines(ChatFormatting.RESET + "" + Config.format("alreadyDefeatedE4").prepend(ChatFormatting.GRAY))
                    .item(Config.settings().getAlreadyDefeatedButtonItem())
                    .index(10)
                    .sync()
                    .onClick(click -> this.challenge(player))
                    .build()
            );
        } else {
            if (this.first.hasRequirements(gp)) {
                long cooldown = this.first.isOnCooldown(player.uuid());
                if (cooldown <= 0) {
                    buttons.collect(Button.builder()
                            .name(Config.format("challengeWord").prepend(ChatFormatting.GREEN))
                            .item(Config.settings().getJoinQueueButtonItem())
                            .index(10)
                            .sync()
                            .onClick(click -> this.challenge(player))
                            .build()
                    );
                } else {
                    buttons.collect(Button.builder()
                            .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                            .loreLines(TextHelper.START + Config.format("cooldown"))
                            .loreLines(TextHelper.START + TimeHelper.millisecondsToHoursAndMinutes(cooldown))
                            .item(Config.settings().getNoQueueButtonItem())
                            .index(10)
                            .sync()
                            .onClick(click -> this.challenge(player))
                            .build()
                    );
                }
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                        .loreLines(this.first.getRequirementsLore(true))
                        .item(Config.settings().getNoQueueButtonItem())
                        .index(10)
                        .sync()
                        .onClick(click -> this.challenge(player))
                        .build()
                );
            }
        }

        buttons.collect(Button.builder()
                .name(this.eliteFour.getQualifiedName())
                .loreLines(ChatFormatting.RESET + this.eliteFour.getTypeString())
                .item(this.eliteFour.getDisplay())
                .index(12)
                .build()
        );

        Button.Builder rules = Button.builder()
                .name(this.difficulty.getName().prepend(this.difficulty.getColor()))
                .blankLoreLine()
                .loreLines(TextHelper.START + this.first.getRuleString())
                .item(Config.settings().getRulesButtonItem().newStack())
                .index(13)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new EliteFourPreviewUI(this.parent, this.eliteFour, Config.settings().getNextE4Difficulty(this.difficulty))));
        if (this.eliteFour.getAllowedDifficultyIDs().size() != 1 && Config.settings().getE4Difficulties().size() != 1) {
            rules.blankLoreLine().loreLines(TextHelper.START + Config.format("difficultyCycle"));
        }

        buttons.collect(rules.build());

        buttons.collect(Buttons.warpE4(this.first, gp, 14).sync().onClick(click -> this.warp(player)));

        buttons.collect(Button.builder()
                .name(Config.format("showE4s").prepend(Config.settings().getE4ButtonColour()))
                .item(Config.settings().getE4ButtonItem().newStack())
                .index(16)
                .sync()
                .onClick(click -> AtlantisUI.open(player, this.parent))
                .build()
        );
    }

    private void warp(PlayerReference player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        if (this.eliteFour.hasWarp()) {
            if (!this.first.isMeetRequirementsToWarp() || this.first.hasRequirements(gp)) {
                this.first.getParent().teleportToWarp(player.entityDirect());
                AtlantisUI.open(player, null);
            }
        }
    }

    private void challenge(PlayerReference player) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        if (!gp.hasBadge(this.eliteFour.getDataChampion(this.difficulty).getData(), false)) {
            if (this.first.isOnCooldown(player.uuid()) <= 0 && this.first.hasRequirements(gp)) {
                gp.setActiveE4Challenge(this.eliteFour, this.difficulty);
                AtlantisUI.open(player, null);
            }
        }
    }
}
