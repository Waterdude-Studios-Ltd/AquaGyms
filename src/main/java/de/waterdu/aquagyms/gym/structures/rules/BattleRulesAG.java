package de.waterdu.aquagyms.gym.structures.rules;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.config.PixelmonConfigProxy;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.ability.Ability;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.battles.api.rules.BattleRuleRegistry;
import com.pixelmonmod.pixelmon.battles.api.rules.BattleRules;
import com.pixelmonmod.pixelmon.battles.api.rules.clauses.BattleClause;
import com.pixelmonmod.pixelmon.battles.api.rules.clauses.BattleClauseRegistry;
import com.pixelmonmod.pixelmon.battles.attacks.Attack;
import com.pixelmonmod.pixelmon.items.HeldItem;
import com.pixelmonmod.pixelmon.items.PixelmonItem;
import com.pixelmonmod.pixelmon.items.PokeBagItem;
import de.waterdu.aquagyms.api.GymBattleProperty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.atlantis.util.item.ItemUtils;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.List;
import java.util.function.IntFunction;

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
        if(!noInit) {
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
        this.clauses.add("ohko");
        this.clauses.add("batonpass");
        this.bannedPokemon.add(new Allowance(0, new SpeciesAG("Rayquaza"), new SpeciesAG("Xerneas"),
                new SpeciesAG("Groudon"), new SpeciesAG("Kyogre"), new SpeciesAG("Necrozma", -1, "", "ultranecrozium_z"),
                new SpeciesAG("Necrozma", -1, "duskmane", ""), new SpeciesAG("Blaziken", 2, "", "")));
        this.bannedPokemon.add(new Allowance(1, new SpeciesAG("Arceus"), new SpeciesAG("Deoxys"),
                new SpeciesAG("Darkrai"), new SpeciesAG("Mewtwo")));
        this.bannedMoves.add("Sketch");
        this.bannedItems.add("held@pixelmon:soul_dew");
        this.bannedItems.add("inventory@pixelmon:x_attack");
        this.potionRestrictions.add(new PotionRestriction("pixelmon:potion", 3));
        this.potionRestrictions.add(new PotionRestriction("pixelmon:super_potion", 1));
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
        return this.validate(player, StorageProxy.getParty(player), skipSpecies);
    }

    private String validate(ServerPlayer player, PlayerPartyStorage pps, boolean skipSpecies) {
        for(Allowance allowance : this.bannedPokemon) {
            String validation = allowance.checkValidity(pps);
            if(!validation.isEmpty()) {
                return validation;
            }
        }

        for(Pokemon pokemon : pps.getAll()) {
            if(pokemon != null) {
                String validation = this.validateSingle(pokemon, skipSpecies);
                if(!validation.isEmpty()) {
                    return validation;
                }
            }
        }

        String validation = this.validatePlayer(player, pps);
        if(!validation.isEmpty()) {
            return validation;
        }

        return "";
    }

    public String validateSingle(Pokemon pokemon) {
        return this.validateSingle(pokemon, false);
    }

    public String validateSingle(Pokemon pokemon, boolean skipSpecies) {
        HeldItem heldItem = pokemon.getHeldItemAsItemHeld();
        String ability = pokemon.getAbilityName();

        for(String bannedMove : this.bannedMoves) {
            for(Attack attack : pokemon.getMoveset().attacks) {
                if(attack != null) {
                    if(attack.getActualMove().getAttackName().equalsIgnoreCase(bannedMove)) {
                        return Config.format("moveViolation", attack.getActualMove().getAttackName()).get();
                    }
                }
            }
        }

        for(String bannedAbility : this.bannedAbilities) {
            if(ability.equalsIgnoreCase(bannedAbility)) {
                return Config.format("abilityViolation", ability).get();
            }
        }

        if(heldItem != null && heldItem != PixelmonItems.no_item) {
            if(this.isItemBanned(heldItem, true)) {
                return Config.format("heldItemViolation", heldItem.getLocalizedName()).get();
            }
        }

        if(pokemon.getPokemonLevel() > this.enforcedCap) {
            return Config.format("levelViolation", Integer.toString(this.enforcedCap)).get();
        }

        return "";
    }

    public String validatePlayer(ServerPlayer player, PlayerPartyStorage pps) {
        if(player.isCreative()) {
            return "";
        }

        for(String clause : this.clauses) {
            BattleClause bc = BattleClauseRegistry.getClause(clause);
            if(bc != null) {
                if(!bc.validateTeam(pps.getTeam())) {
                    return Config.format("clauseViolation", bc.getLocalizedName()).get();
                }
            }
        }

        return this.validateInventory(player, player.getInventory()::getItem, player.getInventory().getContainerSize());
    }

    private String validateInventory(ServerPlayer player, IntFunction<ItemStack> items, int size) {
        boolean firstPass = true;
        for(PotionRestriction pr : this.potionRestrictions) {
            for (int i = 0; i < size; i++) {
                ItemStack stack = items.apply(i);

                if (Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
                    CompoundTag tag = stack.getTagElement("BlockEntityTag");
                    if (tag != null && tag.contains("Items")) {
                        NonNullList<ItemStack> contents = NonNullList.withSize(27, ItemStack.EMPTY);
                        ContainerHelper.loadAllItems(tag, contents);
                        String validation = this.validateInventory(player, contents::get, contents.size());
                        if(!validation.isEmpty()) {
                            return validation;
                        }
                    }
                } else if (stack.getItem() instanceof PixelmonItem) {
                    PixelmonItem item = (PixelmonItem) stack.getItem();

                    if(firstPass && this.isItemBanned(item, false)) {
                        return Config.format("itemViolation", item.getLocalizedName()).get();
                    }

                    if(item instanceof PokeBagItem) {
                        PokeBagItem.PokeBag pokeBag = PokeBagItem.PokeBag.readFromItemStack(player, stack);
                        if (pokeBag != null) {
                            String validation = this.validateInventory(player, pokeBag.inventory::getItem, pokeBag.inventory.getContainerSize());
                            if(!validation.isEmpty()) {
                                return validation;
                            }
                        }
                    }

                    int count = pr.getAllowed();
                    if(pr.isBanned(stack)) {
                        count -= stack.getCount();
                        if(count < 0) {
                            return Config.format("potionViolation", item.getLocalizedName()).get();
                        }
                    }
                }

                firstPass = false;
            }
        }
        return "";
    }

    private boolean isItemBanned(Item item, boolean held) {
        for (String bannedItem : this.bannedItems) {
            if(bannedItem.contains("@")) {
                if(bannedItem.contains("held@") && !held) {
                    return false;
                } else if(bannedItem.contains("inventory@") && held) {
                    return false;
                } else {
                    bannedItem = bannedItem.replace("held@", "").replace("inventory@", "");
                }
            }

            if(bannedItem.equalsIgnoreCase("any") || bannedItem.equalsIgnoreCase("*")) {
                return true;
            }

            String registryName = ItemUtils.id(item);
            if (registryName != null && registryName.equalsIgnoreCase(bannedItem)) {
                return true;
            }
        }
        return false;
    }

    public BattleRules getPixelmonBattleRulesObject(GymData data) {
        BattleRules rules = new BattleRules();
        rules.set(BattleRuleRegistry.RAISE_TO_CAP, data.isRaiseToLevelCap());
        rules.set(BattleRuleRegistry.LEVEL_CAP, data.isRaiseToLevelCap() ? data.getLevelCap() : PixelmonConfigProxy.getGeneral().getMaxLevel());
        rules.set(BattleRuleRegistry.TEAM_SELECT, Config.settings().getTeamSelectTime());
        rules.set(BattleRuleRegistry.TURN_TIME, Config.settings().getTurnTime());
        rules.set(BattleRuleRegistry.FULL_HEAL, true);
        rules.set(BattleRuleRegistry.TEAM_PREVIEW, data.isPreviewTeams());
        rules.set(BattleRuleRegistry.BATTLE_TYPE, data.battleType);
        rules.set(BattleRuleRegistry.NUM_POKEMON, data.teamSize);
        rules.set(GymBattleProperty.PROPERTY, true);
        List<BattleClause> clauses = Lists.newArrayList();
        for(String clause : this.clauses) {
            BattleClause c = BattleClauseRegistry.getClause(clause);
            if(c != null) {
                clauses.add(c);
            }
        }
        rules.set(BattleRuleRegistry.GEN_MODE, data.battleGimmick);
        rules.setNewClauses(clauses);
        return rules;
    }

    private String stringListToString(List<String> list) {
        StringBuilder builder = new StringBuilder();
        for(String str : list) {
            if(builder.length() != 0) {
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
        for(Allowance allowance : this.bannedPokemon) {
            allowances.append("\n").append(w).append(allowance.getCount()).append(" allowed out of ");
            boolean first = true;
            for(SpeciesAG species : allowance.getSpecies()) {
                if(species != null) {
                    if (!first) {
                        allowances.append(", ");
                    }
                    if (species.getAbility() > -1) {
                        species.getPixelmonSpecies().ifPresent(s -> {
                            Ability ability = s.getForm(species.getForm()).getAbilities().resolveFromOldStyleSlot(species.getAbility());
                            if(ability != null) {
                                allowances.append(ability.getLocalizedName()).append(" ");
                            }
                        });
                    }
                    allowances.append(species.getSpecies());
                    if (!species.getForm().isEmpty()) {
                        allowances.append("-").append(species.getForm());
                    }
                    if (!species.getHeldItem().isEmpty()) {
                        Item item = ParsedItemStack.of("pixelmon:" + species.getHeldItem()).stack().getItem();
                        if(item != null) {
                            allowances.append(" w/ ").append(Component.translatable(item.getDescriptionId()).getString());
                        }
                    }
                    first = false;
                }
            }
        }
        StringBuilder potions = new StringBuilder();
        for(PotionRestriction pr : this.potionRestrictions) {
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
