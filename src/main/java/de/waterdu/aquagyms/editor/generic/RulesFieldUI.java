package de.waterdu.aquagyms.editor.generic;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.gymdata.GymDataUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.ReflectionHelper;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;

public class RulesFieldUI implements Page {

    private final String name;
    private final GymDataUI parent;
    private final BattleRulesAG instance;
    private final boolean npc;

    public RulesFieldUI(String name, GymDataUI parent, BattleRulesAG instance, boolean npc) {
        this.name = name;
        this.parent = parent;
        this.instance = instance;
        this.npc = npc;
    }

    public RulesFieldUI(RulesFieldUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.instance = copy.instance;
        this.npc = copy.npc;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder()
                .rows(5)
                .title("Rules Field")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Clause")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(10)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.instance, this.field("clauses"), this))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Clauses")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(19)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.getClauses().clear()))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add To Allowance")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Examples:")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "0 Blaziken - 2")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "1 Necrozma ultranecrozium_z")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "0 Landorus-Therian")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(11)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.instance, this.field("bannedPokemon"), this))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Allowances")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(20)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.getBannedPokemon().clear()))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Banned Item")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(12)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.instance, this.field("bannedItems"), this))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Banned Items")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(21)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.getBannedItems().clear()))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Banned Move")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(13)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.instance, this.field("bannedMoves"), this))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Banned Moves")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(22)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.getBannedMoves().clear()))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Banned Ability")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(14)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.instance, this.field("bannedAbilities"), this))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Banned Abilities")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(23)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.getBannedAbilities().clear()))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Potion Restriction")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Example - 3x pixelmon:hyper_potion")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(15)
                .sync()
                .onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.instance, this.field("potionRestrictions"), this))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Potion Restrictions")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(24)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.getPotionRestrictions().clear()))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Increase Enforced Level Cap")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click +5")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(16)
                .sync()
                .onClick(click -> this.changeEnforcedCap(player, click, 1))
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Decrease Enforced Level Cap")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click -1")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -5")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(25)
                .sync()
                .onClick(click -> this.changeEnforcedCap(player, click, -1))
                .build()
        );

        buttons.collect(this.getRulesButton(this.name, this.instance, 38).sync().onClick(click -> this.cloneRules(click)));
        buttons.collect(Button.builder()
                .name(ChatFormatting.DARK_RED + "Reset")
                .item(new ItemStack(Blocks.BARRIER))
                .index(40)
                .sync()
                .onClick(click -> this.changeAndReopen(player, () -> this.instance.reset()))
                .build()
        );
        buttons.collect(Buttons.goBack(42).sync().onClick(click -> AtlantisUI.open(player, this.parent)));
    }

    private Button.Builder getRulesButton(String name, BattleRulesAG value, int index) {
        Item item = Config.settings().getRulesButtonItem().stack().getItem();
        if (item == null) {
            item = Items.BOOK;
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getLore())
                .blankLoreLine()
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to clone these rules throughout this facility")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to clone these rules throughout this Category")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Middle click to clone these rules throughout this Difficulty")
                .item(new ItemStack(item))
                .index(index);
    }

    private void changeAndReopen(PlayerReference player, Runnable change) {
        change.run();
        AtlantisUI.open(player, new RulesFieldUI(this));
    }

    private void changeEnforcedCap(PlayerReference player, Click click, int sign) {
        if (click.style().isShift()) {
            this.instance.enforcedCap += 5 * sign;
        } else {
            this.instance.enforcedCap += sign;
        }

        AtlantisUI.open(player, new RulesFieldUI(this));
    }

    private void cloneRules(Click click) {
        NPCGym parent = this.parent.getData().getParent();
        boolean isGym = parent instanceof Gym;
        boolean isE4 = parent instanceof GymDataE4;
        Gym gym = isGym ? (Gym) parent : null;
        GymDataE4 e4 = isE4 ? (GymDataE4) parent : null;
        GymDataChampion champ = !isGym && !isE4 ? (GymDataChampion) parent : null;
        EliteFour trueE4 = null;
        if (!isGym) {
            if (isE4) {
                trueE4 = e4.getParent();
            } else {
                trueE4 = champ.getParent();
            }
        }

        if (click.button().isMiddle()) {
            Difficulty difficulty = this.parent.getData().getDifficulty();
            for (GymData gd : Gyms.getEverything()) {
                if (gd.getDifficulty() == difficulty) {
                    if (this.npc) {
                        gd.setBattleRulesNPC(this.instance.clone());
                    } else {
                        gd.setBattleRulesPlayer(this.instance.clone());
                    }
                }
            }
        } else if (click.style().isNormal()) {
            if (isGym) {
                for (GymData data : gym.getGymData()) {
                    if (this.npc) {
                        data.setBattleRulesNPC(this.instance.clone());
                    } else {
                        data.setBattleRulesPlayer(this.instance.clone());
                    }
                }
            } else {
                for (GymDataE4 dataE4 : trueE4.getEliteFourData()) {
                    if (this.npc) {
                        dataE4.getData().setBattleRulesNPC(this.instance.clone());
                    } else {
                        dataE4.getData().setBattleRulesPlayer(this.instance.clone());
                    }
                }
                for (GymDataChampion dataE4 : trueE4.getChampionData()) {
                    if (this.npc) {
                        dataE4.getData().setBattleRulesNPC(this.instance.clone());
                    } else {
                        dataE4.getData().setBattleRulesPlayer(this.instance.clone());
                    }
                }
            }
        } else if (click.style().isShift()) {
            Category category = parent.getCategoryObject();
            for (Gym g : Gyms.getGymsForCategory(category)) {
                for (GymData data : g.getGymData()) {
                    if (this.npc) {
                        data.setBattleRulesNPC(this.instance.clone());
                    } else {
                        data.setBattleRulesPlayer(this.instance.clone());
                    }
                }
            }
            for (EliteFour e : Gyms.getEliteFoursForCategory(category)) {
                for (GymDataE4 dataE4 : e.getEliteFourData()) {
                    if (this.npc) {
                        dataE4.getData().setBattleRulesNPC(this.instance.clone());
                    } else {
                        dataE4.getData().setBattleRulesPlayer(this.instance.clone());
                    }
                }
                for (GymDataChampion dataE4 : e.getChampionData()) {
                    if (this.npc) {
                        dataE4.getData().setBattleRulesNPC(this.instance.clone());
                    } else {
                        dataE4.getData().setBattleRulesPlayer(this.instance.clone());
                    }
                }
            }
        }
    }

    private Field field(String name) {
        return ReflectionHelper.field(this.instance.getClass(), name);
    }
}
