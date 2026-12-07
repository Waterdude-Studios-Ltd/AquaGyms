package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.generic.ColorFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.LocationFieldUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.gymdata.GymDatasUI;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

public class GymUI implements GatedPage {
    
    private final GymsUI parent;
    private final Gym gym;

    public GymUI(GymsUI parent, Gym gym) {
        this.parent = parent;
        this.gym = gym;
    }

    public GymUI(GymUI copy) {
        this.parent = copy.parent;
        this.gym = copy.gym;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .title("Gym Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Buttons.Gated fields = Buttons.gated(player, this);
        buttons.collect(fields.text("Gym Name", this.gym.getName(), 0)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.gym, this.field("name"), this))
        );
        buttons.collect(fields.text("Scoreboard Name", this.gym.getScoreboardName(), 1)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.gym, this.field("scoreboardName"), this))
        );
        buttons.collect(fields.colour("Gym Colour", this.gym.getColour(), 2)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new ColorFieldUI("Gym Colour", this, this.gym, this.field("colour"))))
        );
        buttons.collect(fields.submenu("Gym Typings", this.gym.getTypeString(), 3)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new TypingsUI("Gym Typings", this, this.gym)))
        );
        buttons.collect(fields.category("Gym Category", this.gym.getCategoryObject(), 4).sync().onClick(click -> this.cycleCategory(player)));
        buttons.collect(fields.number("Gym Weight", this.gym.getWeight(), 5)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Gym Weight", this, this.gym, this.field("weight"), 1, 2, 3)))
        );
        buttons.collect(fields.location("Leader Position", this.gym.getLeaderPosition(), 6)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.gym, this.field("leaderPosition"))))
        );
        buttons.collect(fields.location("Challenger Position", this.gym.getChallengerPosition(), 7)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.gym, this.field("challengerPosition"))))
        );
        buttons.collect(fields.submenu("Dimension", this.gym.getDimension().key().location().toString(), 8)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.gym, this.field("dimension"), this))
        );
        buttons.collect(fields.location("Warp Position", this.gym.getWarpPosition(), 9)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new LocationFieldUI("Warp Position", this, this.gym, this.field("warpPosition"))))
        );
        buttons.collect(fields.submenu("Spectator Positions", "Count: " + this.gym.getSpectatorPositions().size(), 10)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new SpectatorsUI("Spectator Positions", this, this.gym, this.field("spectatorPositions"))))
        );
        buttons.collect(fields.submenu("Allowed Difficulties", this.getAllowedDifficulties(), 11)
                .sync()
                .onClick(click -> AtlantisUI.open(player, new DifficultiesUI("Allowed Difficulties", this, this.gym)))
        );
        buttons.collect(fields.toggle("Permanent NPCs", this.gym.isPermanentNPCs(), 12).sync().onClick(click -> this.togglePermanentNPCs(player)));
        buttons.collect(fields.toggle("Leader NPCs", this.gym.isUseLeaderNPCs(), 13).sync().onClick(click -> this.toggleLeaderNPCs(player)));
        buttons.collect(fields.toggle("Virtual Pokémon", this.gym.isVirtualPokemon(), 14).sync().onClick(click -> this.toggleVirtualPokemon(player)));
        buttons.collect(fields.dataMenu("Gym Data", 15).sync().onClick(click -> AtlantisUI.open(player, new GymDatasUI(this.gym, this))));

        buttons.collect(Buttons.deleteAndGoBack(20).sync().onClick(click -> this.deleteAndGoBack(player, click)));
        buttons.collect(Buttons.saveAndGoBack(22).sync().onClick(click -> this.saveAndGoBack(player)));
        buttons.collect(Button.builder()
                .name(ChatFormatting.YELLOW + "Clone and Go Back")
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(24)
                .sync()
                .onClick(click -> this.cloneAndGoBack(player))
                .build()
        );
    }

    private Field field(String name) {
        return ReflectionHelper.field(this.gym.getClass(), name);
    }

    private void cycleCategory(PlayerReference player) {
        Settings config = Config.settings();
        List<Category> categories = config.categories;
        int currentIndex = categories.indexOf(this.gym.getCategoryObject());
        int nextIndex = currentIndex == -1 || currentIndex == categories.size() - 1 ? 0 : currentIndex + 1;
        this.gym.setCategoryID(categories.get(nextIndex).getUuid());
        AtlantisUI.open(player, new GymUI(this));
    }

    private void togglePermanentNPCs(PlayerReference player) {
        this.gym.setPermanentNPCs(!this.gym.isPermanentNPCs());
        AtlantisUI.open(player, new GymUI(this));
    }

    private void toggleLeaderNPCs(PlayerReference player) {
        this.gym.setUseLeaderNPCs(!this.gym.isUseLeaderNPCs());
        AtlantisUI.open(player, new GymUI(this));
    }

    private void toggleVirtualPokemon(PlayerReference player) {
        this.gym.setVirtualPokemon(!this.gym.isVirtualPokemon());
        AtlantisUI.open(player, new GymUI(this));
    }

    private void deleteAndGoBack(PlayerReference player, Click click) {
        if (!click.style().isShift()) {
            return;
        }

        AquaGyms.CONFIG.remove(Gym.class, this.gym.getUUID());
        AquaGyms.CONFIG.save(Gym.class);
        AtlantisUI.open(player, new GymsUI(this.parent.page));
    }

    private void saveAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.save(this.gym);
        AtlantisUI.open(player, this.parent);
    }

    private void cloneAndGoBack(PlayerReference player) {
        AquaGyms.CONFIG.put(Gym.class, new Gym(this.gym));
        AquaGyms.CONFIG.save(this.gym);
        AtlantisUI.open(player, new GymsUI());
    }

    private String getAllowedDifficulties() {
        if (this.gym.getAllowedDifficultyIDs().isEmpty()) {
            return "All";
        }
        boolean broken = false;
        Settings config = Config.settings();
        StringBuilder builder = new StringBuilder();
        for (UUID uuid : this.gym.getAllowedDifficultyIDs()) {
            Difficulty difficulty = config.getGymDifficulty(uuid);
            if (difficulty == null) {
                broken = true;
                break;
            }
            if (builder.length() != 0) {
                builder.append(ChatFormatting.GRAY).append(", ");
            }
            builder.append(difficulty.getFormattedName());
        }
        if (broken) {
            this.gym.getAllowedDifficultyIDs().clear();
            return "All";
        }
        return builder.toString();
    }
}
