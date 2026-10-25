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
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(5).setTitle("Rules Field").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        buttons.add(Button.of(ChatFormatting.GREEN + "Add Clause", null,
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 10).build());
        buttons.add(Button.of(ChatFormatting.RED + "Clear Clauses", null,
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 19).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Add To Allowance", ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "Examples:\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "0 Blaziken - 2\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "1 Necrozma ultranecrozium_z\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "0 Landorus-Therian",
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 11).build());
        buttons.add(Button.of(ChatFormatting.RED + "Clear Allowances", null,
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 20).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Add Banned Item", null,
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 12).build());
        buttons.add(Button.of(ChatFormatting.RED + "Clear Banned Items", null,
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 21).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Add Banned Move", null,
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 13).build());
        buttons.add(Button.of(ChatFormatting.RED + "Clear Banned Moves", null,
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 22).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Add Banned Ability", null,
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 14).build());
        buttons.add(Button.of(ChatFormatting.RED + "Clear Banned Abilities", null,
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 23).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Add Potion Restriction", ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "Example - 3x pixelmon:hyper_potion",
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 15).build());
        buttons.add(Button.of(ChatFormatting.RED + "Clear Potion Restrictions", null,
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 24).build());
        buttons.add(Button.of(ChatFormatting.GREEN + "Increase Enforced Level Cap", ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "Left click +1\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click +5",
                new ItemStack(Blocks.LIME_STAINED_GLASS_PANE), 16).build());
        buttons.add(Button.of(ChatFormatting.RED + "Decrease Enforced Level Cap", ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY +
                "Left click -1\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -5",
                new ItemStack(Blocks.RED_STAINED_GLASS_PANE), 25).build());

        buttons.add(this.getRulesButton(this.name, this.instance, 38));
        buttons.add(Button.of(ChatFormatting.DARK_RED + "Reset", null, new ItemStack(Blocks.BARRIER), 40).build());
        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 42).build());
    }

    private Button getRulesButton(String name, BattleRulesAG value, int index) {
        Item item = Config.settings().getRulesButtonItem().stack().getItem();
        if(item == null) {
            item = Items.BOOK;
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getLore()
                + "\n\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to clone these rules throughout this facility"
                + "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to clone these rules throughout this Category"
                + "\n" + ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Middle click to clone these rules throughout this Difficulty",
                new ItemStack(item), index).build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        } else if(index == 38) {
            NPCGym parent = this.parent.getData().getParent();
            boolean isGym = parent instanceof Gym;
            boolean isE4 = parent instanceof GymDataE4;
            Gym gym = isGym ? (Gym) parent : null;
            GymDataE4 e4 = isE4 ? (GymDataE4) parent : null;
            GymDataChampion champ = !isGym && !isE4 ? (GymDataChampion) parent : null;
            EliteFour trueE4 = null;
            if(!isGym) {
                if(isE4) {
                    trueE4 = e4.getParent();
                } else {
                    trueE4 = champ.getParent();
                }
            }
            if(clickState.getButton() == ClickState.MouseButton.MIDDLE) {
                Difficulty difficulty = this.parent.getData().getDifficulty();
                for(GymData gd : Gyms.getEverything()) {
                    if(gd.getDifficulty() == difficulty) {
                        if(this.npc) {
                            gd.setBattleRulesNPC(this.instance.clone());
                        } else {
                            gd.setBattleRulesPlayer(this.instance.clone());
                        }
                    }
                }
            } else if(clickState.getStyle() == ClickState.ClickStyle.NORMAL) {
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
            } else if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                Category category = parent.getCategoryObject();
                for(Gym g : Gyms.getGymsForCategory(category)) {
                    for(GymData data : g.getGymData()) {
                        if(this.npc) {
                            data.setBattleRulesNPC(this.instance.clone());
                        } else {
                            data.setBattleRulesPlayer(this.instance.clone());
                        }
                    }
                }
                for(EliteFour e : Gyms.getEliteFoursForCategory(category)) {
                    for(GymDataE4 dataE4 : e.getEliteFourData()) {
                        if (this.npc) {
                            dataE4.getData().setBattleRulesNPC(this.instance.clone());
                        } else {
                            dataE4.getData().setBattleRulesPlayer(this.instance.clone());
                        }
                    }
                    for(GymDataChampion dataE4 : e.getChampionData()) {
                        if (this.npc) {
                            dataE4.getData().setBattleRulesNPC(this.instance.clone());
                        } else {
                            dataE4.getData().setBattleRulesPlayer(this.instance.clone());
                        }
                    }
                }
            }
        }
        Class<?> clazz = this.instance.getClass();
        switch (index) {
            case 42:
                AtlantisUI.open(player, this.parent);
                break;
            case 40:
                this.instance.reset();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 10:
                AquaGyms.TEXT_LISTENER.put(player, this.instance, clazz.getDeclaredField("clauses"), this);
                break;
            case 19:
                this.instance.getClauses().clear();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 11:
                AquaGyms.TEXT_LISTENER.put(player, this.instance, clazz.getDeclaredField("bannedPokemon"), this);
                break;
            case 20:
                this.instance.getBannedPokemon().clear();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 12:
                AquaGyms.TEXT_LISTENER.put(player, this.instance, clazz.getDeclaredField("bannedItems"), this);
                break;
            case 21:
                this.instance.getBannedItems().clear();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 13:
                AquaGyms.TEXT_LISTENER.put(player, this.instance, clazz.getDeclaredField("bannedMoves"), this);
                break;
            case 22:
                this.instance.getBannedMoves().clear();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 14:
                AquaGyms.TEXT_LISTENER.put(player, this.instance, clazz.getDeclaredField("bannedAbilities"), this);
                break;
            case 23:
                this.instance.getBannedAbilities().clear();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 15:
                AquaGyms.TEXT_LISTENER.put(player, this.instance, clazz.getDeclaredField("potionRestrictions"), this);
                break;
            case 24:
                this.instance.getPotionRestrictions().clear();
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 16:
                if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                    this.instance.enforcedCap += 5;
                } else {
                    this.instance.enforcedCap += 1;
                }
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 25:
                if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
                    this.instance.enforcedCap -= 5;
                } else {
                    this.instance.enforcedCap -= 1;
                }
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
        }
    }
}
