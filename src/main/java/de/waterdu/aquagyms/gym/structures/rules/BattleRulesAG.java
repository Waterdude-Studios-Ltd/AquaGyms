package de.waterdu.aquagyms.gym.structures.rules;

import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.battle.BattleSettings;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.UPokemon;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.ItemUtils;
import de.waterdu.atlantis.util.item.PokemonItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BattleRulesAG implements Cloneable {

    public List<String> clauses = new ArrayList<>();
    public List<Allowance> bannedPokemon = new ArrayList<>();
    public List<String> bannedItems = new ArrayList<>();
    public List<String> bannedMoves = new ArrayList<>();
    public List<String> bannedAbilities = new ArrayList<>();
    public List<PotionRestriction> potionRestrictions = new ArrayList<>();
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
            List<Allowance> allowances = new CopyOnWriteArrayList<>(this.bannedPokemon);
            for (var allowance : allowances) {
                rules.bannedPokemon.add(allowance.clone());
            }
            rules.bannedItems.addAll(this.bannedItems);
            rules.bannedMoves.addAll(this.bannedMoves);
            rules.bannedAbilities.addAll(this.bannedAbilities);
            List<PotionRestriction> potionRestrictions = new CopyOnWriteArrayList<>(this.potionRestrictions);
            for (var potionRestriction : potionRestrictions) {
                rules.potionRestrictions.add(potionRestriction.clone());
            }
            rules.enforcedCap = this.enforcedCap;
        } catch (CloneNotSupportedException ignored) {
            // Unreachable
        }
        return rules;
    }

    private void init() {
        var pixelmon = PokemonItems.isPixelmon();
        var namespace = PokemonItems.namespace();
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
        for (var allowance : this.bannedPokemon) {
            var validation = allowance.checkValidity(team);
            if (!validation.isEmpty()) {
                return validation;
            }
        }

        for (var pokemon : team) {
            var validation = this.validateSingle(pokemon, skipSpecies);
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

        for (var bannedMove : this.bannedMoves) {
            for (var move : pokemon.moveset().moves()) {
                var name = move.template().displayName().getString();
                if (name.equalsIgnoreCase(bannedMove) || move.name().equalsIgnoreCase(bannedMove)) {
                    return Config.format("moveViolation", name).get();
                }
            }
        }

        for (var bannedAbility : this.bannedAbilities) {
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

        for (var clause : this.clauses) {
            var battleClause = Mods.pokemon().battleClause(clause);
            if (battleClause != null && !battleClause.validate(team).isEmpty()) {
                return Config.format("clauseViolation", battleClause.displayName().getString()).get();
            }
        }

        var items = new ArrayList<ItemStack>();
        for (var i = 0; i < player.getInventory().getContainerSize(); i++) {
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
        for (var pr : this.potionRestrictions) {
            var count = pr.allowed();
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
        for (var bannedItem : this.bannedItems) {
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

            var registryName = ItemUtils.id(item);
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
                .levelCap(data.isRaiseToLevelCap() ? data.levelCap() : BattleSettings.NONE)
                .teamSelectTime(settings.teamSelectTime())
                .turnTime(settings.turnTime())
                .fullHeal(true)
                .teamPreview(data.isPreviewTeams())
                .format(data.format())
                .teamSize(data.teamSize())
                .clauses(this.clauses)
                .gimmick(data.battleGimmick())
                .cloneTeams(cloneTeams)
                .experience(false)
                .build();
    }

    private String stringListToString(List<String> list) {
        var builder = new StringBuilder();
        for (var str : list) {
            if (builder.length() != 0) {
                builder.append(", ");
            }
            builder.append(str);
        }
        return builder.toString();
    }

    public String getLore() {
        var r = "<reset><gray>";
        var w = "<white>";
        var allowances = new StringBuilder();
        for (var allowance : this.bannedPokemon) {
            allowances.append("\n").append(w).append(allowance.count()).append(" allowed out of ");
            var first = true;
            for (var species : allowance.species()) {
                if (species != null) {
                    if (!first) {
                        allowances.append(", ");
                    }
                    if (!species.ability().isEmpty()) {
                        allowances.append(species.ability()).append(" ");
                    }
                    allowances.append(species.species());
                    if (!species.form().isEmpty()) {
                        allowances.append("-").append(species.form());
                    }
                    if (!species.heldItem().isEmpty()) {
                        var item = ConfigurableItemStack.of(PokemonItems.namespace() + ":" + species.heldItem()).stack();
                        if (!item.isEmpty()) {
                            allowances.append(" w/ ").append(item.getHoverName().getString());
                        }
                    }
                    first = false;
                }
            }
        }
        var potions = new StringBuilder();
        for (var pr : this.potionRestrictions) {
            if (potions.length() != 0) {
                potions.append(", ");
            }
            potions.append(pr.allowed()).append("x ").append(pr.item());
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

    public List<String> clauses() {
        return this.clauses;
    }

    public List<Allowance> bannedPokemon() {
        return this.bannedPokemon;
    }

    public List<String> bannedItems() {
        return this.bannedItems;
    }

    public List<String> bannedMoves() {
        return this.bannedMoves;
    }

    public List<String> bannedAbilities() {
        return this.bannedAbilities;
    }

    public List<PotionRestriction> potionRestrictions() {
        return this.potionRestrictions;
    }
}
