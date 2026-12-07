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
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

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
        return PageOptions.builder().rows(5).title("Rules Field").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Clause")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(10)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Clauses")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(19)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add To Allowance")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Examples:")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "0 Blaziken - 2")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "1 Necrozma ultranecrozium_z")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "0 Landorus-Therian")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(11)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Allowances")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(20)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Banned Item")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(12)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Banned Items")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(21)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Banned Move")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(13)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Banned Moves")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(22)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Banned Ability")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(14)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Banned Abilities")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(23)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Add Potion Restriction")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Example - 3x pixelmon:hyper_potion")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(15)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Clear Potion Restrictions")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(24)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.GREEN + "Increase Enforced Level Cap")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click +1")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click +5")
                .item(new ItemStack(Blocks.LIME_STAINED_GLASS_PANE))
                .index(16)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.RED + "Decrease Enforced Level Cap")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Left click -1")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click -5")
                .item(new ItemStack(Blocks.RED_STAINED_GLASS_PANE))
                .index(25)
                .build()
        );

        buttons.collect(this.getRulesButton(this.name, this.instance, 38));
        buttons.collect(Button.builder()
                .name(ChatFormatting.DARK_RED + "Reset")
                .item(new ItemStack(Blocks.BARRIER))
                .index(40)
                .build()
        );
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(42)
                .build()
        );
    }

    private Button getRulesButton(String name, BattleRulesAG value, int index) {
        Item item = Config.settings().getRulesButtonItem().stack().getItem();
        if (item == null) {
            item = Items.BOOK;
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getLore())
                .blankLoreLine()
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Click to clone these rules throughout this facility")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Shift click to clone these rules throughout this Category")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_GRAY + "Middle click to clone these rules throughout this Difficulty")
                .item(new ItemStack(item))
                .index(index)
                .build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        } else if (index == 38) {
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
                if (click.style().isShift()) {
                    this.instance.enforcedCap += 5;
                } else {
                    this.instance.enforcedCap += 1;
                }
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
            case 25:
                if (click.style().isShift()) {
                    this.instance.enforcedCap -= 5;
                } else {
                    this.instance.enforcedCap -= 1;
                }
                AtlantisUI.open(player, new RulesFieldUI(this));
                break;
        }
    }
}
