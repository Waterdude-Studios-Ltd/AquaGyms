package de.waterdu.aquagyms.helper;

import com.google.common.collect.Lists;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.properties.UElementalType;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.item.PokemonItems;
import de.waterdu.atlantis.util.java.RandomUtils;
import de.waterdu.atlantis.util.text.Text;
import de.waterdu.atlantis.util.text.TextUtils;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Locale;

public enum TypeHelper {

    Normal("<white>", "Normal"),
    Fire("<red>", "Fire"),
    Water("<dark_aqua>", "Water"),
    Electric("<yellow>", "Electric"),
    Grass("<dark_green>", "Grass"),
    Ice("<aqua>", "Ice"),
    Fighting("<dark_red>", "Fighting"),
    Poison("<dark_purple>", "Poison"),
    Ground("<gold>", "Ground"),
    Flying("<aqua>", "Flying"),
    Psychic("<light_purple>", "Psychic"),
    Bug("<green>", "Bug"),
    Rock("<gold>", "Rock"),
    Ghost("<dark_purple>", "Ghost"),
    Dragon("<blue>", "Dragon"),
    Dark("<dark_gray>", "Dark"),
    Steel("<gray>", "Steel"),
    Fairy("<light_purple>", "Fairy"),
    ;

    private final String colour;
    private final Text name;

    TypeHelper(String colour, String name) {
        this.colour = colour;
        this.name = Text.of(colour + name);
    }

    public Text getName() {
        switch (this) {
            case Ice:
                return Config.format("ice").prepend("<aqua>");
            case Fire:
                return Config.format("fire").prepend("<red>");
            case Water:
                return Config.format("water").prepend("<dark_aqua>");
            case Psychic:
                return Config.format("psychic").prepend("<light_purple>");
            case Fighting:
                return Config.format("fighting").prepend("<dark_red>");
            case Normal:
                return Config.format("normal").prepend("<white>");
            case Ground:
                return Config.format("ground").prepend("<gold>");
            case Flying:
                return Config.format("flying").prepend("<aqua>");
            case Grass:
                return Config.format("grass").prepend("<dark_green>");
            case Bug:
                return Config.format("bug").prepend("<green>");
            case Dark:
                return Config.format("dark").prepend("<dark_gray>");
            case Rock:
                return Config.format("rock").prepend("<gold>");
            case Fairy:
                return Config.format("fairy").prepend("<light_purple>");
            case Ghost:
                return Config.format("ghost").prepend("<dark_purple>");
            case Steel:
                return Config.format("steel").prepend("<gray>");
            case Dragon:
                return Config.format("dragon").prepend("<blue>");
            case Poison:
                return Config.format("poison").prepend("<dark_purple>");
            case Electric:
                return Config.format("electric").prepend("<yellow>");
        }
        return this.name;
    }

    public Item getItem() {
        return ConfigurableItemStack.of(PokemonItems.namespace() + ":" + this.name().toLowerCase(Locale.ROOT) + "_gem").stack().getItem();
    }

    public Item getZCrystal() {
        if (!PokemonItems.isPixelmon()) {
            return this.getItem();
        }
        var name = switch (this) {
            case Fire -> "firium";
            case Grass -> "grassium";
            case Normal -> "normalium";
            case Fighting -> "fightinium";
            case Flying -> "flyinium";
            case Ground -> "groundium";
            case Psychic -> "psychium";
            case Electric -> "electrium";
            case Water -> "waterium";
            case Ice -> "icium";
            case Bug -> "buginium";
            case Dark -> "darkinium";
            case Rock -> "rockium";
            case Fairy -> "fairium";
            case Ghost -> "ghostium";
            case Steel -> "steelium";
            case Dragon -> "dragonium";
            case Poison -> "poisonium";
        };
        return ConfigurableItemStack.of(Mods.PIXELMON.modId() + ":" + name + "_z").stack().getItem();
    }

    public String getColour() {
        return this.colour;
    }

    public static TypeHelper getRandomElement() {
        return TypeHelper.values()[RandomUtils.getRandom().nextInt(TypeHelper.values().length)];
    }

    public static TypeHelper getElementForType(String type) {
        for (var helper : TypeHelper.values()) {
            if (helper.name().equalsIgnoreCase(type)) {
                return helper;
            }
        }
        return TypeHelper.Normal;
    }

    public static TypeHelper getElementForType(UElementalType<?> type) {
        return TypeHelper.getElementForType(type.name());
    }

    public static Text getName(UElementalType<?> type) {
        return TypeHelper.getElementForType(type).getName();
    }

    public static ArrayList<String> getListOfTypeNames() {
        ArrayList<String> names = Lists.newArrayList();
        for (TypeHelper th : TypeHelper.values()) {
            names.add(TextUtils.plain(th.name.get()));
        }
        return names;
    }
}
