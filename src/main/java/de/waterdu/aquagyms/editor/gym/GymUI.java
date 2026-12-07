package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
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
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.UUID;

public class GymUI implements Page {
    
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
        return PageOptions.builder().title("Gym Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Buttons.Gated fields = Buttons.gated(player, this);
        buttons.collect(fields.text("Gym Name", this.gym.getName(), 0));
        buttons.collect(fields.text("Scoreboard Name", this.gym.getScoreboardName(), 1));
        buttons.collect(fields.colour("Gym Colour", this.gym.getColour(), 2));
        buttons.collect(fields.submenu("Gym Typings", this.gym.getTypeString(), 3));
        buttons.collect(fields.category("Gym Category", this.gym.getCategoryObject(), 4));
        buttons.collect(fields.number("Gym Weight", this.gym.getWeight(), 5));
        buttons.collect(fields.location("Leader Position", this.gym.getLeaderPosition(), 6));
        buttons.collect(fields.location("Challenger Position", this.gym.getChallengerPosition(), 7));
        buttons.collect(fields.submenu("Dimension", this.gym.getDimension().key().location().toString(), 8));
        buttons.collect(fields.location("Warp Position", this.gym.getWarpPosition(), 9));
        buttons.collect(fields.submenu("Spectator Positions", "Count: " + this.gym.getSpectatorPositions().size(), 10));
        buttons.collect(fields.submenu("Allowed Difficulties", this.getAllowedDifficulties(), 11));
        buttons.collect(fields.toggle("Permanent NPCs", this.gym.isPermanentNPCs(), 12));
        buttons.collect(fields.toggle("Leader NPCs", this.gym.isUseLeaderNPCs(), 13));
        buttons.collect(fields.toggle("Virtual Pokémon", this.gym.isVirtualPokemon(), 14));
        buttons.collect(fields.dataMenu("Gym Data", 15));

        buttons.collect(Buttons.deleteAndGoBack(20));
        buttons.collect(Buttons.saveAndGoBack(22));
        buttons.collect(Button.builder()
                .name(ChatFormatting.YELLOW + "Clone and Go Back")
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(24)
                .build()
        );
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
        Class<?> clazz = this.gym.getClass();
        switch (index) {
            case 0:
                AquaGyms.TEXT_LISTENER.put(player, this.gym, clazz.getDeclaredField("name"), this);
                break;
            case 1:
                AquaGyms.TEXT_LISTENER.put(player, this.gym, clazz.getDeclaredField("scoreboardName"), this);
                break;
            case 2:
                AtlantisUI.open(player, new ColorFieldUI("Gym Colour", this, this.gym, clazz.getDeclaredField("colour")));
                break;
            case 3:
                AtlantisUI.open(player, new TypingsUI("Gym Typings", this, this.gym));
                break;
            case 4:
                Settings config = Config.settings();
                List<Category> categories = config.categories;
                int currentIndex = categories.indexOf(this.gym.getCategoryObject());
                int nextIndex = currentIndex == -1 || currentIndex == categories.size() - 1 ? 0 : currentIndex + 1;
                this.gym.setCategoryID(categories.get(nextIndex).getUuid());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 5:
                AtlantisUI.open(player, new NumericalFieldUI("Gym Weight", this, this.gym, clazz.getDeclaredField("weight"), 1, 2, 3));
                break;
            case 6:
                AtlantisUI.open(player, new LocationFieldUI("Leader Position", this, this.gym, clazz.getDeclaredField("leaderPosition")));
                break;
            case 7:
                AtlantisUI.open(player, new LocationFieldUI("Challenger Position", this, this.gym, clazz.getDeclaredField("challengerPosition")));
                break;
            case 8:
                AquaGyms.TEXT_LISTENER.put(player, this.gym, clazz.getDeclaredField("dimension"), this);
                break;
            case 9:
                AtlantisUI.open(player, new LocationFieldUI("Warp Position", this, this.gym, clazz.getDeclaredField("warpPosition")));
                break;
            case 10:
                AtlantisUI.open(player, new SpectatorsUI("Spectator Positions", this, this.gym, clazz.getDeclaredField("spectatorPositions")));
                break;
            case 11:
                AtlantisUI.open(player, new DifficultiesUI("Allowed Difficulties", this, this.gym));
                break;
            case 12:
                this.gym.setPermanentNPCs(!this.gym.isPermanentNPCs());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 13:
                this.gym.setUseLeaderNPCs(!this.gym.isUseLeaderNPCs());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 14:
                this.gym.setVirtualPokemon(!this.gym.isVirtualPokemon());
                AtlantisUI.open(player, new GymUI(this));
                break;
            case 15:
                AtlantisUI.open(player, new GymDatasUI(this.gym, this));
                break;
            case 20:
                if (click.style().isShift()) {
                    AquaGyms.CONFIG.remove(Gym.class, this.gym.getUUID());
                    AquaGyms.CONFIG.save(Gym.class);
                    AtlantisUI.open(player, new GymsUI(this.parent.page));
                }
                break;
            case 22:
                AquaGyms.CONFIG.save(this.gym);
                AtlantisUI.open(player, this.parent);
                break;
            case 24:
                AquaGyms.CONFIG.put(Gym.class, new Gym(this.gym));
                AquaGyms.CONFIG.save(this.gym);
                AtlantisUI.open(player, new GymsUI());
                break;
        }
    }
}
