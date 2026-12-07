package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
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
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.EntityUtils;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class E4DatasUI implements Page {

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
        return PageOptions.builder().rows(6).title("Elite Four Data Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        for (int i = 0; i < 4; i++) {
            GymDataE4 data = this.e4.getDataEliteFour(this.difficulty, i);
            buttons.collect(Button.builder()
                    .name(ChatFormatting.GOLD + "Elite Four " + (i + 1))
                    .item(new ItemStack(Items.NETHER_STAR))
                    .index(i + 10)
                    .build()
            );
            buttons.collect(this.getLocationButton("Leader Position", data.leaderPosition, i + 19));
            buttons.collect(this.getLocationButton("Challenger Position", data.challengerPosition, i + 28));
            buttons.collect(this.getSpecialButton("Typings", this.e4.getTypeStringForOrdinal(i), i + 37));
        }

        int i = 14;
        GymDataChampion data = this.e4.getDataChampion(this.difficulty);
        buttons.collect(Button.builder()
                .name(ChatFormatting.GOLD + "Champion")
                .item(new ItemStack(Items.NETHER_STAR))
                .index(i)
                .build()
        );
        buttons.collect(this.getLocationButton("Leader Position", data.leaderPosition, i + 9));
        buttons.collect(this.getLocationButton("Challenger Position", data.challengerPosition, i + 18));

        if (this.e4.hasPermanentNPCs()) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.YELLOW + "Respawn NPCs")
                    .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                    .index(41)
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(25)
                .build()
        );
        buttons.collect(Button.builder()
                .name(this.difficulty.getFormattedName())
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to cycle")
                .item(new ItemStack(Items.BOOK))
                .index(34)
                .build()
        );
    }

    private Button getLocationButton(String name, Position value, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()))
                .item(new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getSpecialButton(String name, String value, int index) {
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 25) {
            AquaGyms.CONFIG.save(this.e4);
            AtlantisUI.open(player, this.parent);
        } else if (index == 34) {
            if (this.e4.allowedDifficultyIDs.isEmpty()) {
                this.difficulty = Config.settings().getNextE4Difficulty(this.difficulty);
            } else {
                int currentIndex = this.e4.allowedDifficultyIDs.indexOf(this.difficulty.getUuid());
                int nextIndex = currentIndex == -1 || currentIndex == this.e4.allowedDifficultyIDs.size() - 1 ? 0 : currentIndex + 1;
                this.difficulty = Config.settings().getE4Difficulty(this.e4.allowedDifficultyIDs.get(nextIndex));
            }
            AtlantisUI.open(player, new E4DatasUI(this));
        } else if (this.e4.hasPermanentNPCs() && index == 41) {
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
        else {
            switch (index) {
                case 10:
                    AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataEliteFour(this.difficulty, 0).data));
                    break;
                case 11:
                    AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataEliteFour(this.difficulty, 1).data));
                    break;
                case 12:
                    AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataEliteFour(this.difficulty, 2).data));
                    break;
                case 13:
                    AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataEliteFour(this.difficulty, 3).data));
                    break;
                case 14:
                    AtlantisUI.open(player, new GymDataUI(this, this.e4.getDataChampion(this.difficulty).data));
                    break;

                case 19:
                    AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataEliteFour(this.difficulty, 0),
                            GymDataE4.class.getDeclaredField("leaderPosition")));
                    break;
                case 20:
                    AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataEliteFour(this.difficulty, 1),
                            GymDataE4.class.getDeclaredField("leaderPosition")));
                    break;
                case 21:
                    AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataEliteFour(this.difficulty, 2),
                            GymDataE4.class.getDeclaredField("leaderPosition")));
                    break;
                case 22:
                    AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataEliteFour(this.difficulty, 3),
                            GymDataE4.class.getDeclaredField("leaderPosition")));
                    break;
                case 23:
                    AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.e4.getDataChampion(this.difficulty),
                            GymDataChampion.class.getDeclaredField("leaderPosition")));
                    break;

                case 28:
                    AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataEliteFour(this.difficulty, 0),
                            GymDataE4.class.getDeclaredField("challengerPosition")));
                    break;
                case 29:
                    AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataEliteFour(this.difficulty, 1),
                            GymDataE4.class.getDeclaredField("challengerPosition")));
                    break;
                case 30:
                    AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataEliteFour(this.difficulty, 2),
                            GymDataE4.class.getDeclaredField("challengerPosition")));
                    break;
                case 31:
                    AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataEliteFour(this.difficulty, 3),
                            GymDataE4.class.getDeclaredField("challengerPosition")));
                    break;
                case 32:
                    AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.e4.getDataChampion(this.difficulty),
                            GymDataChampion.class.getDeclaredField("challengerPosition")));
                    break;

                case 37:
                    AtlantisUI.open(player, new TypingsUI("Typings", this, this.e4, 0));
                    break;
                case 38:
                    AtlantisUI.open(player, new TypingsUI("Typings", this, this.e4, 1));
                    break;
                case 39:
                    AtlantisUI.open(player, new TypingsUI("Typings", this, this.e4, 2));
                    break;
                case 40:
                    AtlantisUI.open(player, new TypingsUI("Typings", this, this.e4, 3));
                    break;
            }
        }
    }
}
