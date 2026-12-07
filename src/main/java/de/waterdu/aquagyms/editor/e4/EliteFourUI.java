package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.ColorFieldUI;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.gym.DifficultiesUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.UUID;

public class EliteFourUI implements Page {

    private final EliteFoursUI parent;
    private final EliteFour e4;

    public EliteFourUI(EliteFoursUI parent, EliteFour e4) {
        this.parent = parent;
        this.e4 = e4;
    }

    public EliteFourUI(EliteFourUI copy) {
        this.parent = copy.parent;
        this.e4 = copy.e4;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().title("Elite Four Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Buttons.Gated fields = Buttons.gated(player, this);

        buttons.collect(fields.text("Elite Four Name", this.e4.getName(), 0));
        buttons.collect(fields.colour("Elite Four Colour", this.e4.getColour(), 1));
        buttons.collect(fields.category("Elite Four Category", this.e4.getCategoryObject(), 2));
        buttons.collect(fields.number("Elite Four Weight", this.e4.getWeight(), 3));
        buttons.collect(fields.submenu("Dimension", this.e4.getDimension().key().location().toString(), 4));
        buttons.collect(fields.item("Display Item", this.e4.getDisplayItem(), 5));
        buttons.collect(fields.submenu("Checkpoints", 6));
        buttons.collect(fields.submenu("Allowed Difficulties", this.getAllowedDifficulties(), 7));
        buttons.collect(fields.toggle("Permanent NPCs", this.e4.isPermanentNPCs(), 8));
        buttons.collect(fields.toggle("Leader NPCs", this.e4.isUseLeaderNPCs(), 9));
        buttons.collect(fields.toggle("Virtual Pokémon", this.e4.isVirtualPokemon(), 10));
        buttons.collect(fields.dataMenu("Elite Four Data", 11));

        buttons.collect(Buttons.deleteAndGoBack(21));
        buttons.collect(Buttons.saveAndGoBack(23));
    }

    private String getAllowedDifficulties() {
        if (this.e4.getAllowedDifficultyIDs().isEmpty()) {
            return "All";
        }
        Settings config = Config.settings();
        StringBuilder builder = new StringBuilder();
        for (UUID uuid : this.e4.getAllowedDifficultyIDs()) {
            Difficulty difficulty = config.getE4Difficulty(uuid);
            if (builder.length() != 0) {
                builder.append(ChatFormatting.GRAY).append(", ");
            }
            builder.append(difficulty.getFormattedName());
        }
        return builder.toString();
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
        Class<?> clazz = this.e4.getClass();
        switch (index) {
            case 0:
                AquaGyms.TEXT_LISTENER.put(player, this.e4, clazz.getDeclaredField("name"), this);
                break;
            case 1:
                AtlantisUI.open(player, new ColorFieldUI("Elite Four Colour", this, this.e4, clazz.getDeclaredField("colour")));
                break;
            case 2:
                Settings config = Config.settings();
                List<Category> categories = config.categories;
                int currentIndex = categories.indexOf(this.e4.getCategoryObject());
                int nextIndex = currentIndex == -1 || currentIndex == categories.size() - 1 ? 0 : currentIndex + 1;
                this.e4.setCategoryID(categories.get(nextIndex).getUuid());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 3:
                AtlantisUI.open(player, new NumericalFieldUI("Elite Four Weight", this, this.e4, clazz.getDeclaredField("weight"), 1, 2, 3));
                break;
            case 4:
                AquaGyms.TEXT_LISTENER.put(player, this.e4, clazz.getDeclaredField("dimension"), this);
                break;
            case 5:
                AtlantisUI.open(player, new ItemFieldUI("Display Item", this, this.e4, clazz.getDeclaredField("displayItem")));
                break;
            case 6:
                AtlantisUI.open(player, new CheckpointsUI(this, this.e4));
                break;
            case 7:
                AtlantisUI.open(player, new DifficultiesUI("Allowed Difficulties", this, this.e4));
                break;
            case 8:
                this.e4.setPermanentNPCs(!this.e4.isPermanentNPCs());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 9:
                this.e4.setUseLeaderNPCs(!this.e4.isUseLeaderNPCs());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 10:
                this.e4.setVirtualPokemon(!this.e4.isVirtualPokemon());
                AtlantisUI.open(player, new EliteFourUI(this));
                break;
            case 11:
                AtlantisUI.open(player, new E4DatasUI(this.e4, this));
                break;
            case 21:
                if (click.style().isShift()) {
                    AquaGyms.CONFIG.remove(EliteFour.class, this.e4.getUUID());
                    AquaGyms.CONFIG.save(EliteFour.class);
                    AtlantisUI.open(player, new EliteFoursUI(this.parent.page));
                }
                break;
            case 23:
                AquaGyms.CONFIG.save(this.e4);
                AtlantisUI.open(player, this.parent);
                break;
        }
    }
}
