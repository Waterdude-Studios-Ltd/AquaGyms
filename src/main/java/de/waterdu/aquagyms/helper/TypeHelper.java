package de.waterdu.aquagyms.helper;

import com.google.common.collect.Lists;
import de.waterdu.atlantis.mod.wrapper.pokemon.pokemon.properties.UElementalType;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Locale;

public enum TypeHelper {

    Normal(ChatFormatting.WHITE + "Normal"),
    Fire(ChatFormatting.RED + "Fire"),
    Water(ChatFormatting.DARK_AQUA + "Water"),
    Electric(ChatFormatting.YELLOW + "Electric"),
    Grass(ChatFormatting.DARK_GREEN + "Grass"),
    Ice(ChatFormatting.AQUA + "Ice"),
    Fighting(ChatFormatting.DARK_RED + "Fighting"),
    Poison(ChatFormatting.DARK_PURPLE + "Poison"),
    Ground(ChatFormatting.GOLD + "Ground"),
    Flying(ChatFormatting.AQUA + "Flying"),
    Psychic(ChatFormatting.LIGHT_PURPLE + "Psychic"),
    Bug(ChatFormatting.GREEN + "Bug"),
    Rock(ChatFormatting.GOLD + "Rock"),
    Ghost(ChatFormatting.DARK_PURPLE + "Ghost"),
    Dragon(ChatFormatting.BLUE + "Dragon"),
    Dark(ChatFormatting.DARK_GRAY + "Dark"),
    Steel(ChatFormatting.GRAY + "Steel"),
    Fairy(ChatFormatting.LIGHT_PURPLE + "Fairy"),
    ;

    private final Text name;

    TypeHelper(String name) {
        this.name = Text.of(name);
    }

    public Text getName() {
        switch (this) {
            case Ice:
                return Config.format("ice").prepend(ChatFormatting.AQUA);
            case Fire:
                return Config.format("fire").prepend(ChatFormatting.RED);
            case Water:
                return Config.format("water").prepend(ChatFormatting.DARK_AQUA);
            case Psychic:
                return Config.format("psychic").prepend(ChatFormatting.LIGHT_PURPLE);
            case Fighting:
                return Config.format("fighting").prepend(ChatFormatting.DARK_RED);
            case Normal:
                return Config.format("normal").prepend(ChatFormatting.WHITE);
            case Ground:
                return Config.format("ground").prepend(ChatFormatting.GOLD);
            case Flying:
                return Config.format("flying").prepend(ChatFormatting.AQUA);
            case Grass:
                return Config.format("grass").prepend(ChatFormatting.DARK_GREEN);
            case Bug:
                return Config.format("bug").prepend(ChatFormatting.GREEN);
            case Dark:
                return Config.format("dark").prepend(ChatFormatting.DARK_GRAY);
            case Rock:
                return Config.format("rock").prepend(ChatFormatting.GOLD);
            case Fairy:
                return Config.format("fairy").prepend(ChatFormatting.LIGHT_PURPLE);
            case Ghost:
                return Config.format("ghost").prepend(ChatFormatting.DARK_PURPLE);
            case Steel:
                return Config.format("steel").prepend(ChatFormatting.GRAY);
            case Dragon:
                return Config.format("dragon").prepend(ChatFormatting.BLUE);
            case Poison:
                return Config.format("poison").prepend(ChatFormatting.DARK_PURPLE);
            case Electric:
                return Config.format("electric").prepend(ChatFormatting.YELLOW);
        }
        return this.name;
    }

    public Item getItem() {
        return ConfigurableItemStack.of(ModItems.namespace() + ":" + this.name().toLowerCase(Locale.ROOT) + "_gem").stack().getItem();
    }

    public Item getZCrystal() {
        if (!ModItems.isPixelmon()) {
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
        return ConfigurableItemStack.of(ModItems.PIXELMON + ":" + name + "_z").stack().getItem();
    }

    public String getChatFormattingCode() {
        return this.name.get().substring(0, 2);
    }

    public static TypeHelper getRandomElement() {
        return TypeHelper.values()[RandomHelper.nextInt(TypeHelper.values().length)];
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
            names.add(ChatFormatting.getTextWithoutFormattingCodes(th.name.get()));
        }
        return names;
    }
}
