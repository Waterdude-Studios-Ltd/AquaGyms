package de.waterdu.aquagyms.gym.rewards;

import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.text.Text;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RewardCommand {

    public String command = null;
    public Text message = null;
    public Text descriptor = null;
    public int weight = -1;
    public Boolean repeat = null;

    public RewardCommand(String command, String message, String descriptor) {
        this.command = command;
        this.message = Text.of(message);
        this.descriptor = Text.of(descriptor);
        this.weight = 5;
    }

    public RewardCommand(RewardCommand rc) {
        this.command = rc.command;
        this.message = rc.message.copy();
        this.descriptor = rc.descriptor.copy();
        this.weight = rc.weight;
    }

    public boolean isRepeatSet() {
        return this.repeat != null;
    }

    public boolean getRepeat() {
        if (this.repeat == null) {
            this.repeat = false;
        }
        return this.repeat;
    }

    public Button.Builder getButton(int index) {
        return Button.builder()
                .name(ChatFormatting.AQUA + this.command)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Message: " + ChatFormatting.WHITE + this.message)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Description: " + ChatFormatting.WHITE + this.descriptor)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Weight: " + ChatFormatting.WHITE + this.weight)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Repeats: " + ChatFormatting.WHITE + this.repeat)
                .item(new ItemStack(Items.PAPER))
                .index(index);
    }
}
