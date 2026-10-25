package de.waterdu.aquagyms.api;

import com.google.common.collect.Lists;
import com.pixelmonmod.api.registry.RegistryValue;
import com.pixelmonmod.pixelmon.api.battles.attack.AttackRegistry;
import com.pixelmonmod.pixelmon.api.config.PixelmonServerConfig;
import com.pixelmonmod.pixelmon.api.pokemon.Nature;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.pokemon.PokemonBuilder;
import com.pixelmonmod.pixelmon.api.pokemon.ability.Ability;
import com.pixelmonmod.pixelmon.api.pokemon.ability.AbilityRegistry;
import com.pixelmonmod.pixelmon.api.pokemon.export.PokemonConverterProxy;
import com.pixelmonmod.pixelmon.api.pokemon.item.pokeball.PokeBallRegistry;
import com.pixelmonmod.pixelmon.api.pokemon.species.Species;
import com.pixelmonmod.pixelmon.api.pokemon.species.Stats;
import com.pixelmonmod.pixelmon.api.pokemon.species.gender.Gender;
import com.pixelmonmod.pixelmon.api.pokemon.stats.BattleStatsType;
import com.pixelmonmod.pixelmon.api.registries.PixelmonForms;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.api.registries.PixelmonPalettes;
import com.pixelmonmod.pixelmon.api.registries.PixelmonSpecies;
import com.pixelmonmod.pixelmon.api.storage.PartyStorage;
import com.pixelmonmod.pixelmon.api.util.helpers.ResourceLocationHelper;
import com.pixelmonmod.pixelmon.battles.attacks.Attack;
import com.pixelmonmod.pixelmon.battles.attacks.specialAttacks.basic.HiddenPower;
import com.pixelmonmod.pixelmon.enums.EnumGrowth;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.TextHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Copyright Smogon/Pokémon Showdown - <a href="https://github.com/smogon/pokemon-showdown">Pokémon Showdown Github</a>
 * Original code issued under The MIT License - <a href="https://github.com/smogon/pokemon-showdown/blob/master/LICENSE">The MIT License</a>
 * Converted to Java from TypeScript by ChatGPT by OpenAI - <a href="https://chat.openai.com">ChatGPT</a>
 */
public class FixedShowdownConverter implements PokemonConverterProxy {

    public static final String SPECIES_TEXT = "Pokémon";
    public static final String GENDER_TEXT = "Gender";
    public static final String ABILITY_TEXT = "Ability";
    public static final String LEVEL_TEXT = "Level";
    public static final String SHINY_TEXT = "Shiny";
    public static final String HAPPINESS_TEXT = "Happiness";
    public static final String EV_TEXT = "EVs";
    public static final String NATURE_TEXT = "Nature";
    public static final String IV_TEXT = "IVs";
    public static final String POKE_BALL_TEXT = "Poke Ball";
    public static final String GROWTH_TEXT = "Growth";
    public static final String CLONES_TEXT = "Clones";
    public static final String RUBY_TEXT = "Rubies";
    public static final String MINIOR_CORE_TEXT = "MiniorCore";
    public static final String SMELT_TEXT = "Smelts";
    public static final String MOVE_TEXT = "Moves";
    public static final String[] STAT_TEXT = new String[] { "hp", "Atk", "Def", "SpA", "SpD", "Spe" };
    public static final char MALE_SYMBOL = 'M';
    public static final char FEMALE_SYMBOL = 'F';
    public static final String YES = "Yes";

    public FixedShowdownConverter() {}

    public String getExportedText(PartyStorage party) {
        StringBuilder output = new StringBuilder();
        for (Pokemon set : party.getAll()) {
            output.append(this.getExportText(set)).append("\n");
        }
        return output.toString();
    }

    public String getExportedText(Collection<Pokemon> pokemon) {
        StringBuilder output = new StringBuilder();
        for (Pokemon set : pokemon) {
            output.append(this.getExportText(set)).append("\n");
        }
        return output.toString();
    }

    public String getExportedText(Pokemon... pokemon) {
        StringBuilder output = new StringBuilder();
        for (Pokemon set : pokemon) {
            output.append(this.getExportText(set)).append("\n");
        }
        return output.toString();
    }

    private String getPokemonName(Pokemon pokemon) {
        if(pokemon.getForm().is(PixelmonForms.NONE)) {
            return pokemon.getSpecies().getLocalizedName();
        } else {
            return pokemon.getSpecies().getLocalizedName() + "-" + pokemon.getForm().getLocalizedName();
        }
    }

    private void setPokemon(PokemonBuilder pokemon, String species, Gender gender) {
        Species actualSpecies = null;
        boolean formSet = false;

        Optional<RegistryValue<Species>> initialTest = PixelmonSpecies.get(species);
        if(initialTest.isPresent() && initialTest.get().isInitialized()) {
            actualSpecies = initialTest.get().getValueUnsafe();
            pokemon.species(actualSpecies);
        } else {
            String[] formSplit = species.trim().split("-");
            if (formSplit.length == 1) {
                Optional<RegistryValue<Species>> registry = PixelmonSpecies.get(formSplit[0].trim());
                if (registry.isPresent() && registry.get().isInitialized()) {
                    actualSpecies = registry.get().getValueUnsafe();
                    pokemon.species(actualSpecies);
                }
            } else {
                for (int i = 0; i < formSplit.length - 1; i++) {
                    String speciesTest = FixedShowdownConverter.concat(i, i + 1, "-", formSplit);
                    String formTest = FixedShowdownConverter.concat(i + 1, formSplit.length, "-", formSplit);
                    Optional<RegistryValue<Species>> registry = PixelmonSpecies.get(speciesTest);
                    if (registry.isPresent() && registry.get().isInitialized()) {
                        actualSpecies = registry.get().getValueUnsafe();
                        pokemon.species(actualSpecies);
                        Stats actualForm = actualSpecies.getForm(Config.settings().remapFormName(formTest));
                        if (actualForm != null) {
                            if (!actualForm.isTemporary()) {
                                pokemon.form(actualForm);
                                formSet = true;
                            }
                            break;
                        }
                    }
                }
            }
        }

        if(!formSet && actualSpecies != null) {
            if(gender == Gender.MALE) {
                Stats maleForm = actualSpecies.getForm("male");
                if(maleForm != null) {
                    pokemon.form(maleForm);
                }
            } else if(gender == Gender.FEMALE) {
                Stats femaleForm = actualSpecies.getForm("female");
                if(femaleForm != null) {
                    pokemon.form(femaleForm);
                }
            }
        }
    }

    public String getExportText(Pokemon set) {
        String out = "";

        // core
        if (set.getFormattedNickname() != null && !set.getFormattedNickname().getString().isEmpty() && !set.getFormattedNickname().getString().equals(set.getSpecies().getLocalizedName())) {
            out += set.getFormattedNickname().getString() + " (" + this.getPokemonName(set) + ")";
        } else {
            out += this.getPokemonName(set);
        }
        if (set.getGender() != null && set.getGender().equals(Gender.MALE)) {
            out += " (" + FixedShowdownConverter.MALE_SYMBOL + ")";
        }
        if (set.getGender() != null && set.getGender().equals(Gender.FEMALE)) {
            out += " (" + FixedShowdownConverter.FEMALE_SYMBOL + ")";
        }
        if (set.getHeldItemAsItemHeld() != null && set.getHeldItemAsItemHeld() != PixelmonItems.no_item) {
            out += " @ " + set.getHeldItemAsItemHeld().getLocalizedName();
        }
        out += "\n";

        if (set.getAbility() != null) {
            out += FixedShowdownConverter.ABILITY_TEXT + ": " + set.getAbility().getLocalizedName() + "\n";
        }

        // details
        if (set.getPokemonLevel() != 100) {
            out += FixedShowdownConverter.LEVEL_TEXT + ": " + set.getPokemonLevel() + "\n";
        }
        if (set.isShiny()) {
            out += FixedShowdownConverter.SHINY_TEXT + ": " + FixedShowdownConverter.YES + "\n";
        } else if(!set.getPalette().is(PixelmonPalettes.NONE)) {
            out += "Palette: " + set.getPalette().getLocalizedName() + "\n";
        }
        if (set.getFriendship() != 255) {
            out += FixedShowdownConverter.HAPPINESS_TEXT + ": " + set.getFriendship() + "\n";
        }
        if (set.getBall() != null) {
            out += FixedShowdownConverter.POKE_BALL_TEXT + ": " + set.getBall().getLocalizedName() + "\n";
        }
        if (set.getGrowth() != null) {
            out += "Growth: " + set.getGrowth().getLocalizedName() + "\n";
        }
        String hiddenPower = HiddenPower.getHiddenPowerType(null, set, set.getIVs(), AquaGyms.MODNAME).getLocalizedName();
        out += "Hidden Power: " + hiddenPower + "\n";
        if (set.getDynamaxLevel() != 10) {
            out += "Dynamax Level: " + set.getDynamaxLevel() + "\n";
        }
        if (set.hasGigantamaxFactor()) {
            out += ": " + FixedShowdownConverter.YES + "\n";
        }
//        if (set.getTeraType() != null) {
//            out += "Tera Type: " + set.getTeraType() + "\n";
//        }

        // stats
        out += FixedShowdownConverter.EV_TEXT + ": " + TextHelper.concatenateStats(set.getEVs(), " / ") + "\n";
        if (set.getNature() != null) {
            out += set.getNature().getLocalizedName() + " " + FixedShowdownConverter.NATURE_TEXT + "\n";
        }
        out += FixedShowdownConverter.IV_TEXT + ": " + TextHelper.concatenateStats(set.getIVs(), " / ") + "\n";

        // moves
        for (Attack move : set.getMoveset()) {
            String moveName = move.getActualMove().getLocalizedName();
            if (move.isAttack(AttackRegistry.HIDDEN_POWER)) {
                moveName += " [" + hiddenPower + "]";
            }
            out += "- " + moveName + "\n";
        }

        return out;
    }

    private void parseExportedTeamLine(String line, boolean isFirstLine, PokemonBuilder set, PokemonBuilderExtras extras) {
        line = line.trim();
        if (isFirstLine) {
            String[] parts = line.split(" @ ");
            if (parts.length > 1) {
                String item = parts[1];
                Item actualItem = ForgeRegistries.ITEMS.getValue(ResourceLocationHelper.of("pixelmon:" + item.replace(" ", "_").replace("-", "_").toLowerCase(Locale.ROOT)));
                if (actualItem != null) {
                    set.heldItem(new ItemStack(actualItem));
                }
            }
            Gender gender = Gender.NONE;
            line = parts[0].trim();
            if (line.endsWith(" (" + FixedShowdownConverter.MALE_SYMBOL + ")")) {
                gender = Gender.MALE;
                set.gender(Gender.MALE);
                line = line.substring(0, line.length() - 4);
            }
            if (line.endsWith(" ("+ FixedShowdownConverter.FEMALE_SYMBOL + ")")) {
                gender = Gender.FEMALE;
                set.gender(Gender.FEMALE);
                line = line.substring(0, line.length() - 4);
            }
            if (line.endsWith(")") && line.contains("(")) {
                String[] nameSpecies = line.substring(0, line.length() - 1).split("\\(");
                this.setPokemon(set, nameSpecies[1], gender);
                set.nickname(nameSpecies[0].trim());
            } else {
                this.setPokemon(set, line, gender);
            }
        } else if (line.startsWith("Trait: ")) {
            line = line.substring(7).trim();
            AbilityRegistry.getAbility(line.replace(" ", "")).ifPresent(ability -> {
                set.ability(ability);
                extras.ability = ability;
            });
        } else if (line.startsWith(FixedShowdownConverter.ABILITY_TEXT + ": ")) {
            line = line.substring(9).trim();
            AbilityRegistry.getAbility(line.replace(" ", "")).ifPresent(ability -> {
                set.ability(ability);
                extras.ability = ability;
            });
        } else if (line.equals(FixedShowdownConverter.SHINY_TEXT + ": " + FixedShowdownConverter.YES)) {
            set.shiny();
        } else if (line.startsWith("Level: ")) {
            line = line.substring(7);
            set.level(Integer.parseInt(line));
        } else if (line.startsWith("Happiness: ")) {
            line = line.substring(11);
            set.friendship(Integer.parseInt(line));
        } else if (line.startsWith("Pokeball: ")) {
            line = line.substring(10);
            PokeBallRegistry.getPokeBall(line.toLowerCase(Locale.ROOT).replace(" ", "_").replace("é", "e")).getValue().ifPresent(set::caughtBall);
        } else if (line.startsWith("Growth: ")) {
            line = line.substring(8);
            set.growth(EnumGrowth.getGrowthFromString(line));
        } else if (line.startsWith("Hidden Power: ")) {
            line = line.substring(14);
            //set.setHpType(line);
        } else if (line.startsWith("Palette: ")) {
            line = line.substring(9);
            set.palette(line.toLowerCase(Locale.ROOT));
        } else if (line.startsWith("Tera Type: ")) {
            line = line.substring(11);
            //set.setTeraType(line);
        } else if (line.equals("Gigantamax: " + FixedShowdownConverter.YES)) {
            set.gigantamaxFactor(true);
        } else if (line.startsWith("EVs: ")) {
            line = line.substring(5);
            String[] evLines = line.split("/");
            set.evs(0, 0, 0, 0, 0, 0);
            for (String evLine : evLines) {
                String[] statValueStatName = evLine.trim().split(" ");
                BattleStatsType statid = TextHelper.getStat(statValueStatName[1]);
                if (statid == null) {
                    continue;
                }
                set.ev(statid, Integer.parseInt(statValueStatName[0]));
            }
        } else if (line.startsWith("IVs: ")) {
            line = line.substring(5);
            String[] ivLines = line.split("/");
            extras.ivs = new int[]{31, 31, 31, 31, 31, 31};
            for (String ivLine : ivLines) {
                String[] statValueStatName = ivLine.trim().split(" ");
                BattleStatsType statid = TextHelper.getStat(statValueStatName[1]);
                if (statid == null) {
                    continue;
                }
                extras.ivs[statid.getBattleStatIndex()] = Integer.parseInt(statValueStatName[0]);
            }
        } else if (line.startsWith("- ")) {
            line = line.substring(2);
            if(line.contains("[") && line.contains("]")) {
                line = line.substring(0, line.indexOf("[") - 1).trim();
            }
            AttackRegistry.getAttackBase(line).ifPresent(attack -> extras.moves.add(attack.ofMutable()));
        } else if (line.endsWith("Nature")) {
            line = line.replace("Nature", "").trim();
            set.nature(Nature.natureFromString(line));
        }
    }

    @Override
    public List<Pokemon> importText(String... importText) {
        List<Pokemon> imported = Lists.newArrayList();
        StringBuilder built = new StringBuilder();
        for(String s : importText) {
            if (s.isEmpty() && !built.toString().isEmpty()) {
                imported.add(this.importText(built.toString()));
                built = new StringBuilder();
            } else {
                built.append(s).append("\n");
            }
        }
        imported.add(this.importText(built.toString()));
        return imported;
    }

    @Override
    public Pokemon importText(String buffer) {
        String[] lines = buffer.split("\n");
        while (lines[0].isEmpty()) {
            lines = Arrays.copyOfRange(lines, 1, lines.length);
        }
        while (lines[lines.length - 1].isEmpty()) {
            lines = Arrays.copyOfRange(lines, 0, lines.length - 1);
        }

        PokemonBuilderExtras extras = new PokemonBuilderExtras();
        PokemonBuilder curSet = null;
        for (String line : lines) {
            line = line.trim();
            if (line.equals("") || line.equals("---") || line.startsWith("===")) {
                // Do nothing
            } else if (curSet == null) {
                curSet = PokemonBuilder.builder()
                        .level(100)
                        .nature(Nature.HARDY)
                        .shiny(false)
                        .ivs(31, 31, 31, 31, 31, 31)
                        .friendship(255)
                        .level(PixelmonServerConfig.maxLevel)
                        .caughtBall(PokeBallRegistry.POKE_BALL.getValueUnsafe())
                        .growth(EnumGrowth.Ordinary);
                this.parseExportedTeamLine(line, true, curSet, extras);
            } else {
                this.parseExportedTeamLine(line, false, curSet, extras);
            }
        }

        if(curSet == null) {
            return null;
        }

        Pokemon pokemon = curSet.build();
        for(int i = 0; i < 4; i++) {
            if(extras.moves.size() > i) {
                pokemon.getMoveset().set(i, extras.moves.get(i));
            } else {
                pokemon.getMoveset().set(i, null);
            }
        }

        if(extras.ability != null) {
            pokemon.setAbility(extras.ability);
        }

        pokemon.getIVs().fillFromArray(extras.ivs);

        return pokemon;
    }

    private static class PokemonBuilderExtras {
        private static final int[] MAX_IVS = new int[]{31,31,31,31,31,31};

        public List<Attack> moves = Lists.newArrayList();
        public Ability ability = null;
        public int[] ivs = PokemonBuilderExtras.MAX_IVS;
    }

    private static String concat(int start, int end, String divider, String... strings) {
        StringBuilder builder = new StringBuilder();
        for(int i = start; i < strings.length; i++) {
            if(i >= end) {
                break;
            }
            if(builder.length() > 0) {
                builder.append(divider);
            }
            builder.append(strings[i]);
        }
        return builder.toString();
    }
}

