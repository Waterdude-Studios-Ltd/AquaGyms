package de.waterdu.aquagyms.gym.structures.rules;

import com.pixelmonmod.pixelmon.items.PixelmonItem;
import com.pixelmonmod.pixelmon.items.medicine.MedicineItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PotionRestriction implements Cloneable {

    private String item = "pixelmon:potion";
    private int allowed = 3;

    public PotionRestriction(String toParse) {
        String[] split = toParse.split("x ");
        if(split.length == 2) {
            this.item = split[1];
            this.allowed = Integer.parseInt(split[0]);
        } else {
            throw new IllegalArgumentException("Invalid PotionRestriction " + toParse);
        }
    }

    public PotionRestriction clone() throws CloneNotSupportedException {
        PotionRestriction restriction = new PotionRestriction();
        restriction.item = this.item;
        restriction.allowed = this.allowed;
        return restriction;
    }

    public boolean isBanned(ItemStack stack) {
        if(stack.getItem() instanceof PixelmonItem) {
            PixelmonItem item = (PixelmonItem) stack.getItem();
            ResourceLocation rl = item.builtInRegistryHolder().key().location();
            if(rl != null) {
                return (rl.toString().equalsIgnoreCase(this.item) || (this.item.equalsIgnoreCase("*") && item instanceof MedicineItem)) &&
                        stack.getCount() > this.allowed;
            }
        }
        return false;
    }
}
