package de.waterdu.aquagyms.editor.gym;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.TypeHelper;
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
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(4).title("Typings Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        List<TypeHelper> typeList;
        if (this.gym != null) {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + this.name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.gym.getTypeString())
                    .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                    .index(30)
                    .build()
            );
            typeList = this.gym.types;
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + this.name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + this.e4.getTypeStringForOrdinal(this.e4Ordinal))
                    .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                    .index(30)
                    .build()
            );
            typeList = this.e4.getTypes().get(this.e4Ordinal);
        }

        TypeHelper[] values = TypeHelper.values();
        for (int i = 0; i < values.length; i++) {
            TypeHelper type = values[i];
            boolean contains = typeList.contains(type);
            buttons.collect(Button.builder()
                    .name((contains ? ChatFormatting.GREEN : ChatFormatting.RED) + type.getName().get())
                    .item(this.gemToStack(type))
                    .index(i)
                    .effect(contains)
                    .build()
            );
        }

        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Save and Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(32)
                .build()
        );
    }

    private ItemStack gemToStack(TypeHelper gem) {
        return new ItemStack(gem.getItem());
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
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
            TypeHelper type = TypeHelper.values()[index];

            List<TypeHelper> typeList;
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
