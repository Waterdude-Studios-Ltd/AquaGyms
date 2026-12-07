package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.LocationFieldUI;
import de.waterdu.aquagyms.editor.gym.TypingsUI;
import de.waterdu.aquagyms.editor.gymdata.GymDataUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class E4DatasUI implements GatedPage {

    private final EliteFour e4;
    protected Page parent;
    private Difficulty difficulty;

    public E4DatasUI(EliteFour e4, Page parent) {
        this.e4 = e4;
        this.parent = parent;
        Settings config = Config.settings();
        this.difficulty = e4.getAllowedDifficultyIDs().isEmpty() ? config.getE4Difficulties().get(0) : config.getE4Difficulty(e4.getAllowedDifficultyIDs().get(0));
    }

    public E4DatasUI(E4DatasUI copy) {
        this.e4 = copy.e4;
        this.parent = copy.parent;
        this.difficulty = copy.difficulty;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(6)
                .title("Elite Four Data Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        for (int i = 0; i < 4; i++) {
            int ordinal = i;
            GymDataE4 data = this.e4.getDataEliteFour(this.difficulty, i);
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GOLD + "Elite Four " + (i + 1))
                    .item(new ItemStack(Items.NETHER_STAR))
                    .index(i + 10)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataEliteFour(this.difficulty, ordinal).data)))
                    .build()
            );
            buttons.collect(Buttons.location("Leader Position", data.leaderPosition, i + 19)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataEliteFour(this.difficulty, ordinal),
                            ReflectionHelper.field(GymDataE4.class, "leaderPosition"))))
            );
            buttons.collect(Buttons.location("Challenger Position", data.challengerPosition, i + 28)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataEliteFour(this.difficulty, ordinal),
                            ReflectionHelper.field(GymDataE4.class, "challengerPosition"))))
            );
            buttons.collect(Buttons.submenu("Typings", this.e4.getTypeStringForOrdinal(i), i + 37)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new TypingsUI("Typings", this, this.e4, ordinal)))
            );
        }

        int i = 14;
        GymDataChampion data = this.e4.getDataChampion(this.difficulty);
        buttons.collect(Button.builder()
                .name(ChatFormatting.GOLD + "Champion")
                .item(new ItemStack(Items.NETHER_STAR))
                .index(i)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataChampion(this.difficulty).data)))
                .build()
        );
        buttons.collect(Buttons.location("Leader Position", data.leaderPosition, i + 9)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataChampion(this.difficulty),
                        ReflectionHelper.field(GymDataChampion.class, "leaderPosition"))))
        );
        buttons.collect(Buttons.location("Challenger Position", data.challengerPosition, i + 18)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataChampion(this.difficulty),
                        ReflectionHelper.field(GymDataChampion.class, "challengerPosition"))))
        );

        if (this.e4.hasPermanentNPCs()) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.YELLOW + "Respawn NPCs")
                    .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                    .index(41)
                    .sync()
                    .onClick(click -> this.respawnNPCs())
                    .build()
            );
        }

        buttons.collect(Buttons.saveAndGoBack(25).sync().onClick(click -> this.saveAndGoBack(player)));
        buttons.collect(Button.builder()
                .name(this.difficulty.getFormattedName())
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle")
                .item(new ItemStack(Items.BOOK))
                .index(34)
                .sync()
                .onClick(click -> this.cycleDifficulty(player))
                .build()
        );
    }

    private void saveAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.save(this.e4);
        AtlantisUI.open(player, this.parent);
    }

    private void cycleDifficulty(PlayerReference player) {
        if (this.e4.allowedDifficultyIDs.isEmpty()) {
            this.difficulty = Config.settings().getNextE4Difficulty(this.difficulty);
        } else {
            int currentIndex = this.e4.allowedDifficultyIDs.indexOf(this.difficulty.getUuid());
            int nextIndex = currentIndex == -1 || currentIndex == this.e4.allowedDifficultyIDs.size() - 1 ? 0 : currentIndex + 1;
            this.difficulty = Config.settings().getE4Difficulty(this.e4.allowedDifficultyIDs.get(nextIndex));
        }

        AtlantisUI.open(player, new E4DatasUI(this));
    }

    @SneakyThrows
    private void respawnNPCs() {
        if (!this.e4.hasPermanentNPCs()) {
            return;
        }

        for (GymDataE4 gde4 : this.e4.getEliteFourData()) {
            if (this.e4.getAllowedDifficultyIDs().contains(gde4.getData().getDifficultyID())) {
                GymData data = gde4.getData();
                data.killNPC();
                var npc = data.spawnNPC();
                data.setupNPC(null, npc, false);
                EntityUtils.persistentData(npc.entity()).putUUID(EliteFour.PERMANENT_NPC_ID, this.e4.getUUID());
                EntityUtils.persistentData(npc.entity()).putInt(EliteFour.PERMANENT_NPC_ID_ORDINAL, gde4.ordinal);
            }
        }

        AquaGyms.CONFIG.save(this.e4);
    }
}
