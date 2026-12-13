package de.waterdu.aquagyms.gym.structures.rules;

import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.util.item.ItemUtils;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * Limits how many of a healing item a player can carry into a battle.
 *
 * @param item the ID of the item, or {@code *} for every medicine
 * @param allowed the most of the item that a player can carry
 */
public record PotionRestriction(String item, int allowed) {

    private static final Set<String> MEDICINE = Set.of(
            "potion", "super_potion", "hyper_potion", "max_potion", "full_restore", "full_heal", "revive", "max_revive",
            "ether", "max_ether", "elixir", "max_elixir", "fresh_water", "soda_pop", "lemonade", "moomoo_milk",
            "antidote", "awakening", "burn_heal", "ice_heal", "paralyze_heal", "paralyse_heal", "energy_powder",
            "energy_root", "heal_powder", "revival_herb", "medicinal_leek", "berry_juice", "remedy", "fine_remedy", "superb_remedy"
    );

    /**
     * Parses a restriction in the form {@code <allowed>x <item>}, for example {@code 3x pixelmon:potion}.
     *
     * @param text the text to parse
     * @return the restriction
     * @throws IllegalArgumentException if the text does not have that form
     */
    public static PotionRestriction parse(String text) {
        var split = text.split("x ");
        if (split.length != 2) {
            throw new IllegalArgumentException("Invalid PotionRestriction " + text);
        }
        return new PotionRestriction(split[1], Integer.parseInt(split[0]));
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
}
