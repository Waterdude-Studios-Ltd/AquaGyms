package de.waterdu.aquagyms.editor.gym;

import com.pixelmonmod.pixelmon.api.pokemon.Element;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;

public class TypingsUI implements Page {

    private final String name;
    private final Page parent;
    private final Gym gym;
    private final EliteFour e4;
    private final int e4Ordinal;

    public TypingsUI(String name, Page parent, Gym gym) {
        this.name = name;
        this.parent = parent;
        this.gym = gym;
        this.e4 = null;
        this.e4Ordinal = 0;
    }

    public TypingsUI(String name, Page parent, EliteFour e4, int e4Ordinal) {
        this.name = name;
        this.parent = parent;
        this.e4 = e4;
        this.gym = null;
        this.e4Ordinal = e4Ordinal;
    }

    public TypingsUI(TypingsUI copy) {
        this.name = copy.name;
        this.parent = copy.parent;
        this.gym = copy.gym;
        this.e4 = copy.e4;
        this.e4Ordinal = copy.e4Ordinal;
    }

    @Override
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(4).setTitle("Typings Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        List<Element> typeList;
        if(this.gym != null) {
            buttons.add(Button.of(ChatFormatting.LIGHT_PURPLE + this.name,
                    ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.gym.getTypeString(),
                    new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE), 30).build());
            typeList = this.gym.types;
        } else {
            buttons.add(Button.of(ChatFormatting.LIGHT_PURPLE + this.name,
                    ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.e4.getTypeStringForOrdinal(this.e4Ordinal),
                    new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE), 30).build());
            typeList = this.e4.getTypes().get(this.e4Ordinal);
        }

        Element[] values = Element.values();
        for(int i = 0; i < values.length; i++) {
            Element type = values[i];
            boolean contains = typeList.contains(type);
            buttons.add(Button.of((contains ? ChatFormatting.GREEN : ChatFormatting.RED) + type.getName(),
                    null, this.gemToStack(type), i).setEffect(contains).build());
        }

        buttons.add(Button.of(ChatFormatting.BLUE + "Save and Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 32).build());
    }

    private ItemStack gemToStack(Element gem) {
        Item item = PixelmonItems.normal_gem;
        switch (gem) {
            case BUG:
                item = PixelmonItems.bug_gem;
                break;
            case ICE:
                item = PixelmonItems.ice_gem;
                break;
            case DARK:
                item = PixelmonItems.dark_gem;
                break;
            case FIRE:
                item = PixelmonItems.fire_gem;
                break;
            case ROCK:
                item = PixelmonItems.rock_gem;
                break;
            case FAIRY:
                item = PixelmonItems.fairy_gem;
                break;
            case GHOST:
                item = PixelmonItems.ghost_gem;
                break;
            case GRASS:
                item = PixelmonItems.grass_gem;
                break;
            case STEEL:
                item = PixelmonItems.steel_gem;
                break;
            case WATER:
                item = PixelmonItems.water_gem;
                break;
            case DRAGON:
                item = PixelmonItems.dragon_gem;
                break;
            case FLYING:
                item = PixelmonItems.flying_gem;
                break;
            case GROUND:
                item = PixelmonItems.ground_gem;
                break;
            case POISON:
                item = PixelmonItems.poison_gem;
                break;
            case PSYCHIC:
                item = PixelmonItems.psychic_gem;
                break;
            case ELECTRIC:
                item = PixelmonItems.electric_gem;
                break;
            case FIGHTING:
                item = PixelmonItems.fighting_gem;
                break;
        }
        return new ItemStack(item);
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        if (index == 32) {
            if (this.gym != null) {
                AquaGyms.CONFIG.save(this.gym);
            } else {
                AquaGyms.CONFIG.save(this.e4);
            }
            AtlantisUI.open(player, this.parent);
        } else if (index >= 0 && index <= 18) {
            Element type = Element.values()[index];

            List<Element> typeList;
            if (this.gym != null) {
                typeList = this.gym.types;
            } else {
                typeList = this.e4.getTypes().get(this.e4Ordinal);
            }

            if (typeList.contains(type)) {
                typeList.remove(type);
            } else {
                typeList.add(type);
            }

            AtlantisUI.open(player, new TypingsUI(this));
        }
    }
}
