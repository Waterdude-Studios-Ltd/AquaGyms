package de.waterdu.aquagyms.gym.rewards;

import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.item.Items;

public final class RewardCommand {

    private String command = null;
    private Text message = null;
    private Text descriptor = null;
    private int weight = -1;
    private Boolean repeat = null;

    public RewardCommand() {}

    public RewardCommand(String command, Text message, Text descriptor, int weight, Boolean repeat) {
        this.command = command;
        this.message = message;
        this.descriptor = descriptor;
        this.weight = weight;
        this.repeat = repeat;
    }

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

    public boolean repeat() {
        if (this.repeat == null) {
            this.repeat = false;
        }
        return this.repeat;
    }

    public Button.Builder button(int index) {
        return Button.builder()
                .name("<aqua>" + this.command)
                .loreLines("<gray>Message: <white>" + this.message)
                .loreLines("<gray>Description: <white>" + this.descriptor)
                .loreLine("<gray>Weight: <white>" + this.weight)
                .loreLine("<gray>Repeats: <white>" + this.repeat)
                .item(Items.PAPER)
                .index(index);
    }

    public String command() {
        return this.command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public Text message() {
        return this.message;
    }

    public void setMessage(Text message) {
        this.message = message;
    }

    public Text descriptor() {
        return this.descriptor;
    }

    public void setDescriptor(Text descriptor) {
        this.descriptor = descriptor;
    }

    public int weight() {
        return this.weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public void setRepeat(Boolean repeat) {
        this.repeat = repeat;
    }
}
