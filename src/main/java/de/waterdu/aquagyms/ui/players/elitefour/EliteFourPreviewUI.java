package de.waterdu.aquagyms.ui.players.elitefour;

import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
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
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.Items;

import java.util.Set;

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
        if(!this.eliteFour.getAllowedDifficultyIDs().isEmpty()) {
            while (!this.eliteFour.getAllowedDifficultyIDs().contains(this.difficulty.getUuid())) {
                this.difficulty = Config.settings().getNextE4Difficulty(this.difficulty);
            }
        }
        this.first = ((GymDataE4)this.eliteFour.getData(this.difficulty, 0)).getData();;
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
        AquaGyms.CONFIG.get(Decorations.class).createDecorations(buttons, 9);
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);

        if(gp.hasBadge(this.eliteFour.getDataChampion(this.difficulty).getData(), false)) {
            buttons.add(Button.of(Config.format("alreadyDefeated").prepend(ChatFormatting.GOLD),
                    ChatFormatting.RESET + "" + Config.format("alreadyDefeatedE4").prepend(ChatFormatting.GRAY),
                    Config.settings().getAlreadyDefeatedButtonItem(), 10).build());
        } else {
            if(this.first.hasRequirements(gp)) {
                long cooldown = this.first.isOnCooldown(player.uuid());
                if(cooldown <= 0) {
                    buttons.add(Button.of(Config.format("challengeWord").prepend(ChatFormatting.GREEN), null,
                            Config.settings().getJoinQueueButtonItem(), 10).build());
                } else {
                    buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY),
                            TextHelper.START + Config.format("cooldown") +
                            TextHelper.NEWLINE + TimeHelper.millisecondsToHoursAndMinutes(cooldown),
                            Config.settings().getNoQueueButtonItem(), 10).build());
                }
            } else {
                buttons.add(Button.of(Config.format("joinQueue").prepend(ChatFormatting.DARK_GRAY), this.first.getRequirementsLore(true),
                        Config.settings().getNoQueueButtonItem(), 10).build());
            }
        }

        buttons.add(Button.of(this.eliteFour.getQualifiedName(), ChatFormatting.RESET + this.eliteFour.getTypeString(),
                this.eliteFour.getDisplay(), 12).build());

        buttons.add(Button.of(this.difficulty.getName().prepend(this.difficulty.getColor()),
                TextHelper.START + TextHelper.NEWLINE + this.first.getRuleString() +
                        (this.eliteFour.getAllowedDifficultyIDs().size() == 1 || Config.settings().getE4Difficulties().size() == 1 ? "" : TextHelper.NEWLINE +
                                TextHelper.NEWLINE + Config.format("difficultyCycle")),
                ItemHelper.getStackFromString(Config.settings().getRulesButtonItem(), Items.BOOK), 13).build());

        if(this.first.getParent().hasWarp()) {
            if(!this.first.isMeetRequirementsToWarp() || this.first.hasRequirements(gp)) {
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

        buttons.add(Button.of(Config.format("showE4s").prepend(Config.settings().getE4ButtonColour()), null,
                ItemHelper.getStackFromString(Config.settings().getE4ButtonItem(), PixelmonItems.dragon_gem), 16).build());
    }

    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        Player gp = AquaGyms.CONFIG.getFor(Player.class, player.uuid()).getNow(null);
        switch (index) {
            case 13:
                AtlantisUI.open(player, new EliteFourPreviewUI(this.parent, this.eliteFour, Config.settings().getNextE4Difficulty(this.difficulty)));
                break;
            case 14:
                if(this.eliteFour.hasWarp()) {
                    if(!this.first.isMeetRequirementsToWarp() || this.first.hasRequirements(gp)) {
                        this.first.getParent().teleportToWarp(player.entityDirect());
                        AtlantisUI.open(player, null);
                    }
                }
                break;
            case 16:
                AtlantisUI.open(player, this.parent);
                break;
            case 10:
                if(!gp.hasBadge(this.eliteFour.getDataChampion(this.difficulty).getData(), false)) {
                    if(this.first.isOnCooldown(player.uuid()) <= 0 && this.first.hasRequirements(gp)) {
                        gp.setActiveE4Challenge(this.eliteFour, this.difficulty);
                        AtlantisUI.open(player, null);
                    }
                }
                break;
        }
    }
}
