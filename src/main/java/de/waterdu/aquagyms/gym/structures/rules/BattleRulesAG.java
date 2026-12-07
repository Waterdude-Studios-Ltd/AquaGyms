package de.waterdu.aquagyms.gym.structures.rules;

import com.google.common.collect.Lists;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ModItems;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.battle.BattleSettings;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.ItemUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class BattleRulesAG implements Cloneable {

    public List<String> clauses = Lists.newArrayList();
    public List<Allowance> bannedPokemon = Lists.newArrayList();
    public List<String> bannedItems = Lists.newArrayList();
    public List<String> bannedMoves = Lists.newArrayList();
    public List<String> bannedAbilities = Lists.newArrayList();
    public List<PotionRestriction> potionRestrictions = Lists.newArrayList();
    public int enforcedCap = 100;

    public BattleRulesAG() {
        this(false);
    }

    public BattleRulesAG(boolean noInit) {
        if (!noInit) {
            this.init();
        }
    }

    public BattleRulesAG clone() {
        BattleRulesAG rules = null;
        try {
            rules = new BattleRulesAG(true);
            rules.clauses.addAll(this.clauses);
            List<Allowance> allowances = Lists.newCopyOnWriteArrayList(this.bannedPokemon);
            for (Allowance allowance : allowances) {
                rules.bannedPokemon.add(allowance.clone());
            }
            rules.bannedItems.addAll(this.bannedItems);
            rules.bannedMoves.addAll(this.bannedMoves);
            rules.bannedAbilities.addAll(this.bannedAbilities);
            List<PotionRestriction> potionRestrictions = Lists.newCopyOnWriteArrayList(this.potionRestrictions);
            for (PotionRestriction potionRestriction : potionRestrictions) {
                rules.potionRestrictions.add(potionRestriction.clone());
            }
            rules.enforcedCap = this.enforcedCap;
        } catch (CloneNotSupportedException ignored) {
            // Unreachable
        }
        return rules;
    }

    private void init() {
        var pixelmon = ModItems.isPixelmon();
        var namespace = ModItems.namespace();
        this.clauses.add("ohko_clause");
        this.clauses.add(pixelmon ? "ban/baton_pass_clause" : "baton_pass_clause");
        this.bannedPokemon.add(new Allowance(0, new SpeciesAG("Rayquaza"), new SpeciesAG("Xerneas"),
                new SpeciesAG("Groudon"), new SpeciesAG("Kyogre"), new SpeciesAG("Necrozma", "", "", "ultranecrozium_z"),
                new SpeciesAG("Necrozma", "", "duskmane", ""), new SpeciesAG("Blaziken", "Speed Boost", "", "")));
        this.bannedPokemon.add(new Allowance(1, new SpeciesAG("Arceus"), new SpeciesAG("Deoxys"),
                new SpeciesAG("Darkrai"), new SpeciesAG("Mewtwo")));
        this.bannedMoves.add("Sketch");
        this.bannedItems.add("held@" + namespace + ":soul_dew");
        this.bannedItems.add("inventory@" + namespace + ":x_attack");
        this.potionRestrictions.add(new PotionRestriction(namespace + ":potion", 3));
        this.potionRestrictions.add(new PotionRestriction(namespace + ":super_potion", 1));
        this.potionRestrictions.add(new PotionRestriction("*", 0));
    }

    public void reset() {
        this.clauses.clear();
        this.bannedPokemon.clear();
        this.bannedItems.clear();
        this.bannedMoves.clear();
        this.bannedAbilities.clear();
        this.potionRestrictions.clear();
        this.enforcedCap = 100;
        this.init();
    }

    public String validate(ServerPlayer player, boolean skipSpecies) {
        return this.validate(player, Mods.pokemon().party(PlayerReference.get(player)).all(), skipSpecies);
    }

    public String validate(ServerPlayer player, List<? extends UPokemon<?>> team, boolean skipSpecies) {
        for (Allowance allowance : this.bannedPokemon) {
            String validation = allowance.checkValidity(team);
            if (!validation.isEmpty()) {
                return validation;
            }
        }

        for (var pokemon : team) {
            String validation = this.validateSingle(pokemon, skipSpecies);
            if (!validation.isEmpty()) {
                return validation;
            }
        }

        return this.validatePlayer(player, team);
    }

    public String validateSingle(UPokemon<?> pokemon) {
        return this.validateSingle(pokemon, false);
    }

    public String validateSingle(UPokemon<?> pokemon, boolean skipSpecies) {
        var heldItem = pokemon.heldItem();
        var ability = pokemon.ability();

        for (String bannedMove : this.bannedMoves) {
            for (var move : pokemon.moveset().moves()) {
                var name = move.template().displayName().getString();
                if (name.equalsIgnoreCase(bannedMove) || move.name().equalsIgnoreCase(bannedMove)) {
                    return Config.format("moveViolation", name).get();
                }
            }
        }

        for (String bannedAbility : this.bannedAbilities) {
            if (ability.name().equalsIgnoreCase(bannedAbility) || ability.displayName().getString().equalsIgnoreCase(bannedAbility)) {
                return Config.format("abilityViolation", ability.displayName().getString()).get();
            }
        }

        if (!heldItem.isEmpty() && this.isItemBanned(heldItem.getItem(), true)) {
            return Config.format("heldItemViolation", heldItem.getHoverName().getString()).get();
        }

        if (pokemon.level() > this.enforcedCap) {
            return Config.format("levelViolation", Integer.toString(this.enforcedCap)).get();
        }

        return "";
    }

    public String validatePlayer(ServerPlayer player, List<? extends UPokemon<?>> team) {
        if (player.isCreative()) {
            return "";
        }

        for (String clause : this.clauses) {
            var battleClause = Mods.pokemon().battleClause(clause);
            if (battleClause != null && !battleClause.validate(team).isEmpty()) {
                return Config.format("clauseViolation", battleClause.displayName().getString()).get();
            }
        }

        var items = new ArrayList<ItemStack>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            this.collectItems(player.getInventory().getItem(i), items);
        }
        return this.validateInventory(items);
    }

    private void collectItems(ItemStack stack, List<ItemStack> into) {
        if (stack.isEmpty()) {
            return;
        }
        into.add(stack);
        for (var contained : Mods.pokemon().containedItems(stack)) {
            this.collectItems(contained, into);
        }
    }

    private String validateInventory(List<ItemStack> items) {
        for (var stack : items) {
            if (this.isItemBanned(stack.getItem(), false)) {
                return Config.format("itemViolation", stack.getHoverName().getString()).get();
            }
        }
        for (PotionRestriction pr : this.potionRestrictions) {
            int count = pr.getAllowed();
            for (var stack : items) {
                if (pr.matches(stack)) {
                    count -= stack.getCount();
                    if (count < 0) {
                        return Config.format("potionViolation", stack.getHoverName().getString()).get();
                    }
                }
            }
        }
        return "";
    }

    private boolean isItemBanned(Item item, boolean held) {
        for (String bannedItem : this.bannedItems) {
            if (bannedItem.contains("@")) {
                if (bannedItem.contains("held@") && !held) {
                    return false;
                } else if (bannedItem.contains("inventory@") && held) {
                    return false;
                } else {
                    bannedItem = bannedItem.replace("held@", "").replace("inventory@", "");
                }
            }

            if (bannedItem.equalsIgnoreCase("any") || bannedItem.equalsIgnoreCase("*")) {
                return true;
            }

            String registryName = ItemUtils.id(item);
            if (registryName != null && registryName.equalsIgnoreCase(bannedItem)) {
                return true;
            }
        }
        return false;
    }

    public BattleSettings getBattleSettings(GymData data, boolean cloneTeams) {
        var settings = Config.settings();
        return BattleSettings.builder()
                .raiseToCap(data.isRaiseToLevelCap())
                .levelCap(data.isRaiseToLevelCap() ? data.getLevelCap() : BattleSettings.NONE)
                .teamSelectTime(settings.getTeamSelectTime())
                .turnTime(settings.getTurnTime())
                .fullHeal(true)
                .teamPreview(data.isPreviewTeams())
                .format(data.getFormat())
                .teamSize(data.getTeamSize())
                .clauses(this.clauses)
                .gimmick(data.getBattleGimmick())
                .cloneTeams(cloneTeams)
                .experience(false)
                .build();
    }

    private String stringListToString(List<String> list) {
        StringBuilder builder = new StringBuilder();
        for (String str : list) {
            if (builder.length() != 0) {
                builder.append(", ");
            }
            builder.append(str);
        }
        return builder.toString();
    }

    public String getLore() {
        String r = ChatFormatting.RESET + "" + ChatFormatting.GRAY;
        String w = ChatFormatting.WHITE + "";
        StringBuilder allowances = new StringBuilder();
        for (Allowance allowance : this.bannedPokemon) {
            allowances.append("\n").append(w).append(allowance.getCount()).append(" allowed out of ");
            boolean first = true;
            for (SpeciesAG species : allowance.getSpecies()) {
                if (species != null) {
                    if (!first) {
                        allowances.append(", ");
                    }
                    if (!species.getAbility().isEmpty()) {
                        allowances.append(species.getAbility()).append(" ");
                    }
                    allowances.append(species.getSpecies());
                    if (!species.getForm().isEmpty()) {
                        allowances.append("-").append(species.getForm());
                    }
                    if (!species.getHeldItem().isEmpty()) {
                        var item = ConfigurableItemStack.of(ModItems.namespace() + ":" + species.getHeldItem()).stack();
                        if (!item.isEmpty()) {
                            allowances.append(" w/ ").append(item.getHoverName().getString());
                        }
                    }
                    first = false;
                }
            }
        }
        StringBuilder potions = new StringBuilder();
        for (PotionRestriction pr : this.potionRestrictions) {
            if (potions.length() != 0) {
                potions.append(", ");
            }
            potions.append(pr.getAllowed()).append("x ").append(pr.getItem());
        }
        return r + "Clauses: " + w + this.stringListToString(this.clauses) + "\n" +
                r + "Allowances: " + w + allowances.toString() + "\n" +
                r + "Banned Items: " + w + this.stringListToString(this.bannedItems) + "\n" +
                r + "Banned Moves: " + w + this.stringListToString(this.bannedMoves) + "\n" +
                r + "Banned Abilities: " + w + this.stringListToString(this.bannedAbilities) + "\n" +
                r + "Potion Allowances: " + w + potions.toString() + "\n" +
                r + "Enforced Level Cap: " + w + this.enforcedCap;
    }

    public boolean isMega() {
        return this.clauses.contains("mustmega");
    }

    public boolean isDynamax() {
        return this.clauses.contains("mustdynamax");
    }
}
