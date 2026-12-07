package de.waterdu.aquagyms.gym.structures.rules;

import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.util.item.ItemUtils;
import de.waterdu.atlantis.util.item.PokemonItems;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public class PotionRestriction implements Cloneable {

    private static final Set<String> MEDICINE = Set.of(
            "potion", "super_potion", "hyper_potion", "max_potion", "full_restore", "full_heal", "revive", "max_revive",
            "ether", "max_ether", "elixir", "max_elixir", "fresh_water", "soda_pop", "lemonade", "moomoo_milk",
            "antidote", "awakening", "burn_heal", "ice_heal", "paralyze_heal", "paralyse_heal", "energy_powder",
            "energy_root", "heal_powder", "revival_herb", "medicinal_leek", "berry_juice", "remedy", "fine_remedy", "superb_remedy"
    );

    private String item = PokemonItems.namespace() + ":potion";
    private int allowed = 3;

    public PotionRestriction() {}

    public PotionRestriction(String item, int allowed) {
        this.item = item;
        this.allowed = allowed;
    }

    public PotionRestriction(String toParse) {
        var split = toParse.split("x ");
        if (split.length == 2) {
            this.item = split[1];
            this.allowed = Integer.parseInt(split[0]);
        } else {
            throw new IllegalArgumentException("Invalid PotionRestriction " + toParse);
        }
    }

    public PotionRestriction clone() throws CloneNotSupportedException {
        var restriction = new PotionRestriction();
        restriction.item = this.item;
        restriction.allowed = this.allowed;
        return restriction;
    }

    /**
     * Whether the stack is one this restriction counts, regardless of how many there are.
     */
    public boolean matches(ItemStack stack) {
        var id = ItemUtils.id(stack.getItem());
        var namespace = id.substring(0, Math.max(id.indexOf(':'), 0));
        if (!namespace.equals(Mods.PIXELMON.modId()) && !namespace.equals(Mods.COBBLEMON.modId())) {
            return false;
        }
        return id.equalsIgnoreCase(this.item) || (this.item.equals("*") && PotionRestriction.MEDICINE.contains(id.substring(id.indexOf(':') + 1)));
    }

    public boolean isBanned(ItemStack stack) {
        return this.matches(stack) && stack.getCount() > this.allowed;
    }

    public String item() {
        return this.item;
    }

    public int allowed() {
        return this.allowed;
    }
}
