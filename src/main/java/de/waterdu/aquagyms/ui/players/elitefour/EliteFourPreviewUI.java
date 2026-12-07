package de.waterdu.aquagyms.ui.players.elitefour;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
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
                    .lore(ChatFormatting.RESET + "" + Config.format("alreadyDefeatedE4").prepend(ChatFormatting.GRAY))
                    .item(Config.settings().getAlreadyDefeatedButtonItem())
                    .index(10)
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
                            .build()
                    );
                } else {
                    buttons.collect(Button.builder()
                            .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                            .lore(TextHelper.START + Config.format("cooldown"))
                            .lore(TextHelper.START + TimeHelper.millisecondsToHoursAndMinutes(cooldown))
                            .item(Config.settings().getNoQueueButtonItem())
                            .index(10)
                            .build()
                    );
                }
            } else {
                buttons.collect(Button.builder()
                        .name(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY))
                        .lore(this.first.getRequirementsLore(true))
                        .item(Config.settings().getNoQueueButtonItem())
                        .index(10)
                        .build()
                );
            }
        }

        buttons.collect(Button.builder()
                .name(this.eliteFour.getQualifiedName())
                .lore(ChatFormatting.RESET + this.eliteFour.getTypeString())
                .item(this.eliteFour.getDisplay())
                .index(12)
                .build()
        );

        Button.Builder rules = Button.builder()
                .name(this.difficulty.getName().prepend(this.difficulty.getColor()))
                .blankLoreLine()
                .lore(TextHelper.START + this.first.getRuleString())
                .item(Config.settings().getRulesButtonItem().newStack())
                .index(13);
        if (this.eliteFour.getAllowedDifficultyIDs().size() != 1 && Config.settings().getE4Difficulties().size() != 1) {
            rules.blankLoreLine().lore(TextHelper.START + Config.format("difficultyCycle"));
        }

        buttons.collect(rules.build());

        if (this.first.getParent().hasWarp()) {
            if (!this.first.isMeetRequirementsToWarp() || this.first.hasRequirements(gp)) {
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

        buttons.collect(Button.builder()
                .name(Config.format("showE4s").prepend(Config.settings().getE4ButtonColour()))
                .item(Config.settings().getE4ButtonItem().newStack())
                .index(16)
                .build()
        );
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        Player gp = AquaGyms.CONFIG.get(Player.class, player.uuid()).getNow(null);
        switch (index) {
            case 13:
                AtlantisUI.open(player, new EliteFourPreviewUI(this.parent, this.eliteFour, Config.settings().getNextE4Difficulty(this.difficulty)));
                break;
            case 14:
                if (this.eliteFour.hasWarp()) {
                    if (!this.first.isMeetRequirementsToWarp() || this.first.hasRequirements(gp)) {
                        this.first.getParent().teleportToWarp(player.entityDirect());
                        AtlantisUI.open(player, null);
                    }
                }
                break;
            case 16:
                AtlantisUI.open(player, this.parent);
                break;
            case 10:
                if (!gp.hasBadge(this.eliteFour.getDataChampion(this.difficulty).getData(), false)) {
                    if (this.first.isOnCooldown(player.uuid()) <= 0 && this.first.hasRequirements(gp)) {
                        gp.setActiveE4Challenge(this.eliteFour, this.difficulty);
                        AtlantisUI.open(player, null);
                    }
                }
                break;
        }
    }
}
