package de.waterdu.aquagyms.editor.e4;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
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
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.Item;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

public class EliteFourUI implements GatedPage {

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
        return PageOptions.builder()
                .title("Elite Four Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Buttons.Gated fields = Buttons.gated(player, this);

        buttons.collect(fields.text("Elite Four Name", this.e4.getName(), 0)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.e4, this.field("name"), this))
        );
        buttons.collect(fields.colour("Elite Four Colour", this.e4.getColour(), 1)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Elite Four Colour", this, this.e4, this.field("colour"))))
        );
        buttons.collect(fields.category("Elite Four Category", this.e4.getCategoryObject(), 2).sync().onClick(click -> this.cycleCategory(player)));
        buttons.collect(fields.number("Elite Four Weight", this.e4.getWeight(), 3)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Elite Four Weight", this, this.e4, this.field("weight"), 1, 2, 3)))
        );
        buttons.collect(fields.submenu("Dimension", this.e4.getDimension().key().location().toString(), 4)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.e4, this.field("dimension"), this))
        );
        buttons.collect(fields.item("Display Item", this.e4.getDisplayItem(), 5)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Display Item", this, this.e4, this.field("displayItem"))))
        );
        buttons.collect(fields.submenu("Checkpoints", 6).sync().onClick(click -> AtlantisUI.open(player, new CheckpointsUI(this, this.e4))));
        buttons.collect(fields.submenu("Allowed Difficulties", this.getAllowedDifficulties(), 7)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new DifficultiesUI("Allowed Difficulties", this, this.e4)))
        );
        buttons.collect(fields.toggle("Permanent NPCs", this.e4.isPermanentNPCs(), 8).sync().onClick(click -> this.togglePermanentNPCs(player)));
        buttons.collect(fields.toggle("Leader NPCs", this.e4.isUseLeaderNPCs(), 9).sync().onClick(click -> this.toggleLeaderNPCs(player)));
        buttons.collect(fields.toggle("Virtual Pokémon", this.e4.isVirtualPokemon(), 10).sync().onClick(click -> this.toggleVirtualPokemon(player)));
        buttons.collect(fields.dataMenu("Elite Four Data", 11).sync().onClick(click -> AtlantisUI.open(player, new E4DatasUI(this.e4, this))));

        buttons.collect(Buttons.deleteAndGoBack(21).sync().onClick(click -> this.deleteAndGoBack(player, click)));
        buttons.collect(Buttons.saveAndGoBack(23).sync().onClick(click -> this.saveAndGoBack(player)));
    }

    private Field field(String name) {
        return ReflectionHelper.field(this.e4.getClass(), name);
    }

    private void cycleCategory(PlayerReference player) {
        Settings config = Config.settings();
        List<Category> categories = config.categories;
        int currentIndex = categories.indexOf(this.e4.getCategoryObject());
        int nextIndex = currentIndex == -1 || currentIndex == categories.size() - 1 ? 0 : currentIndex + 1;
        this.e4.setCategoryID(categories.get(nextIndex).getUuid());
        AtlantisUI.open(player, new EliteFourUI(this));
    }

    private void togglePermanentNPCs(PlayerReference player) {
        this.e4.setPermanentNPCs(!this.e4.isPermanentNPCs());
        AtlantisUI.open(player, new EliteFourUI(this));
    }

    private void toggleLeaderNPCs(PlayerReference player) {
        this.e4.setUseLeaderNPCs(!this.e4.isUseLeaderNPCs());
        AtlantisUI.open(player, new EliteFourUI(this));
    }

    private void toggleVirtualPokemon(PlayerReference player) {
        this.e4.setVirtualPokemon(!this.e4.isVirtualPokemon());
        AtlantisUI.open(player, new EliteFourUI(this));
    }

    private void deleteAndGoBack(PlayerReference player, Click click) {
        if (!click.style().isShift()) {
            return;
        }

        AquaGyms.CONFIG.remove(EliteFour.class, this.e4.getUUID());
        AquaGyms.CONFIG.save(EliteFour.class);
        AtlantisUI.open(player, new EliteFoursUI(this.parent.page));
    }

    private void saveAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.save(this.e4);
        AtlantisUI.open(player, this.parent);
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
}
