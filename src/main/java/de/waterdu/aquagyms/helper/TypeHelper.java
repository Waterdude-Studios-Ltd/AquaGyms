package de.waterdu.aquagyms.helper;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Element;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.world.item.Item;

import java.util.ArrayList;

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
        switch (this) {
            case Fire:
                return PixelmonItems.fire_gem;
            case Grass:
                return PixelmonItems.grass_gem;
            case Normal:
                return PixelmonItems.normal_gem;
            case Fighting:
                return PixelmonItems.fighting_gem;
            case Flying:
                return PixelmonItems.flying_gem;
            case Ground:
                return PixelmonItems.ground_gem;
            case Psychic:
                return PixelmonItems.psychic_gem;
            case Electric:
                return PixelmonItems.electric_gem;
            case Water:
                return PixelmonItems.water_gem;
            case Ice:
                return PixelmonItems.ice_gem;
            case Bug:
                return PixelmonItems.bug_gem;
            case Dark:
                return PixelmonItems.dark_gem;
            case Rock:
                return PixelmonItems.rock_gem;
            case Fairy:
                return PixelmonItems.fairy_gem;
            case Ghost:
                return PixelmonItems.ghost_gem;
            case Steel:
                return PixelmonItems.steel_gem;
            case Dragon:
                return PixelmonItems.dragon_gem;
            case Poison:
                return PixelmonItems.poison_gem;
        }
        return PixelmonItems.normal_gem;
    }

    public Item getZCrystal() {
        switch (this) {
            case Fire:
                return PixelmonItems.firium_z;
            case Grass:
                return PixelmonItems.grassium_z;
            case Normal:
                return PixelmonItems.normalium_z;
            case Fighting:
                return PixelmonItems.fightinium_z;
            case Flying:
                return PixelmonItems.flyinium_z;
            case Ground:
                return PixelmonItems.groundium_z;
            case Psychic:
                return PixelmonItems.psychium_z;
            case Electric:
                return PixelmonItems.electrium_z;
            case Water:
                return PixelmonItems.waterium_z;
            case Ice:
                return PixelmonItems.icium_z;
            case Bug:
                return PixelmonItems.buginium_z;
            case Dark:
                return PixelmonItems.darkinium_z;
            case Rock:
                return PixelmonItems.rockium_z;
            case Fairy:
                return PixelmonItems.fairium_z;
            case Ghost:
                return PixelmonItems.ghostium_z;
            case Steel:
                return PixelmonItems.steelium_z;
            case Dragon:
                return PixelmonItems.dragonium_z;
            case Poison:
                return PixelmonItems.poisonium_z;
        }
        return PixelmonItems.normal_gem;
    }

    public String getChatFormattingCode() {
        return this.name.get().substring(0, 2);
    }

    public static TypeHelper getRandomElement() {
        return TypeHelper.values()[RandomHelper.nextInt(TypeHelper.values().length)];
    }

    public static TypeHelper getElementForType(String type) {
        return TypeHelper.getElementForType(Element.valueOf(type));
    }

    public static TypeHelper getElementForType(Element type) {
        switch (type) {
            case POISON:
                return TypeHelper.Poison;
            case DRAGON:
                return TypeHelper.Dragon;
            case STEEL:
                return TypeHelper.Steel;
            case GHOST:
                return TypeHelper.Ghost;
            case FAIRY:
                return TypeHelper.Fairy;
            case ROCK:
                return TypeHelper.Rock;
            case DARK:
                return TypeHelper.Dark;
            case BUG:
                return TypeHelper.Bug;
            case FIRE:
                return TypeHelper.Fire;
            case ICE:
                return TypeHelper.Ice;
            case GRASS:
                return TypeHelper.Grass;
            case WATER:
                return TypeHelper.Water;
            case FLYING:
                return TypeHelper.Flying;
            case GROUND:
                return TypeHelper.Ground;
            case NORMAL:
                return TypeHelper.Normal;
            case ELECTRIC:
                return TypeHelper.Electric;
            case PSYCHIC:
                return TypeHelper.Psychic;
            case FIGHTING:
                return TypeHelper.Fighting;
        }
        return TypeHelper.Normal;
    }

    public static Text getName(Element type) {
        return TypeHelper.getElementForType(type).getName();
    }

    public static ArrayList<String> getListOfTypeNames() {
        ArrayList<String> names = Lists.newArrayList();
        for(TypeHelper th : TypeHelper.values()) {
            names.add(ChatFormatting.getTextWithoutFormattingCodes(th.name.get()));
        }
        return names;
    }
}
