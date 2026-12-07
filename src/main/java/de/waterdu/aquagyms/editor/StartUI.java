package de.waterdu.aquagyms.editor;

import de.waterdu.aquagyms.editor.config.ConfigUI;
import de.waterdu.aquagyms.editor.e4.EliteFoursUI;
import de.waterdu.aquagyms.editor.gym.GymsUI;
import de.waterdu.aquagyms.editor.lang.LangUI;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class StartUI implements GatedPage {
    
    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().title("AquaGyms Editor").inventoryHidden(true).build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        if (!PermGates.hasPermission(player, this, 10)) {
            this.addNoPermButton(buttons, 10);
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.AQUA + "Configuration")
                    .item(new ItemStack(Items.PAPER))
                    .index(10)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new ConfigUI()))
                    .build()
            );
        }

        if (!PermGates.hasPermission(player, this, 12)) {
            this.addNoPermButton(buttons, 12);
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.AQUA + "Language")
                    .item(new ItemStack(Items.BOOK))
                    .index(12)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new LangUI()))
                    .build()
            );
        }

        if (!PermGates.hasPermission(player, this, 14)) {
            this.addNoPermButton(buttons, 14);
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.AQUA + "Gyms")
                    .item(new ItemStack(Items.IRON_INGOT))
                    .index(14)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new GymsUI()))
                    .build()
            );
        }

        if (!PermGates.hasPermission(player, this, 16)) {
            this.addNoPermButton(buttons, 16);
        } else {
            buttons.collect(Button.builder()
                    .name(ChatFormatting.AQUA + "Elite Fours")
                    .item(new ItemStack(Items.GOLD_INGOT))
                    .index(16)
                    .sync()
                    .onClick(click -> AtlantisUI.open(player, new EliteFoursUI()))
                    .build()
            );
        }
    }

    private void addNoPermButton(ButtonCollector buttons, int index) {
        buttons.collect(Buttons.noPermission(index));
    }
}
