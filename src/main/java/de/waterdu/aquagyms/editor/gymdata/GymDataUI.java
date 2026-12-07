package de.waterdu.aquagyms.editor.gymdata;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.generic.RulesFieldUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.editor.gym.BadgeRequirementUI;
import de.waterdu.aquagyms.editor.gym.LeadersUI;
import de.waterdu.aquagyms.editor.gym.RewardsUI;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.mod.proxy.delegate.PokemonFeature;
import de.waterdu.atlantis.mod.wrapper.pokemon.battle.UBattleFormat;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ButtonCollector;
import de.waterdu.atlantis.ui.api.Click;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ConfigurableItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class GymDataUI implements Page {
    
    private final Page parent;
    private final GymData data;

    public GymDataUI(Page parent, GymData data) {
        this.parent = parent;
        this.data = data;
    }

    public GymDataUI(GymDataUI copy) {
        this.parent = copy.parent;
        this.data = copy.data;
    }

    public GymData getData() {
        return this.data;
    }

    @Override
    public PageOptions options(PlayerReference player) {
        return PageOptions.builder().rows(6).title("GymData Editor").inventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        int i = 0;
        buttons.collect(this.getNumberButton(player, "Level Cap", this.data.getLevelCap(), i++));
        buttons.collect(this.getNumberButton(player, "Team Size", this.data.getTeamSize(), i++));
        buttons.collect(this.getBooleanButton(player, "Raise to Level Cap", this.data.isRaiseToLevelCap(), i++));
        buttons.collect(this.getBooleanButton(player, "Raise to Level Cap (Leaders Only)", this.data.isRaiseToLevelCapLeadersOnly(), i++));
        buttons.collect(this.supported(PokemonFeature.TEAM_PREVIEW) ? this.getBooleanButton(player, "Preview Teams", this.data.isPreviewTeams(), i++) : this.getUnsupportedButton("Preview Teams", i++));
        buttons.collect(this.supported(PokemonFeature.BATTLE_AI) ? this.getSpecialButton(player, "Battle AI", GymDataUI.orDefault(this.data.getAi()), i++) : this.getUnsupportedButton("Battle AI", i++));
        buttons.collect(this.getTeamButton(player, "Base Team", this.data.getTeam(), i++));
        buttons.collect(this.getBooleanButton(player, "Leaders Copy Base Team", this.data.isCopyBaseTeam(), i++));
        buttons.collect(this.getBooleanButton(player, "NPCs Use Player Teams", this.data.isUsePlayerTeams(), i++));
        buttons.collect(this.supported(PokemonFeature.BOSS_TIERS) ? this.getSpecialButton(player, "Boss Mode", GymDataUI.orDefault(this.data.getBossMode()), i++) : this.getUnsupportedButton("Boss Mode", i++));
        buttons.collect(this.getRulesButton(player, "Vs Player Battle Rules", this.data.getBattleRulesPlayer(), i++));
        buttons.collect(this.getRulesButton(player, "Vs NPC Battle Rules", this.data.getBattleRulesNPC(), i++));
        buttons.collect(this.getBooleanButton(player, "Enforce Typing", this.data.isEnforceTyping(), i++));
        buttons.collect(this.getNumberButton(player, "Battle Cooldown (ms)", this.data.getCooldown(), i++));
        buttons.collect(this.getItemButton(player, "Badge Item", this.data.getBadge(), i++));
        buttons.collect(this.getStringButton(player, "Badge Name", this.data.getBadgeName(), i++));
        buttons.collect(this.getNumberButton(player, "Display Index", this.data.getDisplayIndex(), i++));
        buttons.collect(this.getSpecialButton(player, "Badge Requirements", i++));
        buttons.collect(this.getSpecialButton(player, "Vs Player Start Commands", i++));
        buttons.collect(this.getSpecialButton(player, "Vs NPC Start Commands", i++));
        buttons.collect(this.getSpecialButton(player, "Vs Player Victory Commands", i++));
        buttons.collect(this.getSpecialButton(player, "Vs NPC Victory Commands", i++));
        buttons.collect(this.getSpecialButton(player, "Vs Player Defeat Commands", i++));
        buttons.collect(this.getSpecialButton(player, "Vs NPC Defeat Commands", i++));
        buttons.collect(this.getLeadersButton(player, "Player Leaders", this.data.leaders.size(), i++));
        buttons.collect(this.getBooleanButton(player, "Teleport Back After Battle", this.data.isTeleportBack(), i++));
        buttons.collect(this.getBooleanButton(player, "Meet Badge Requirements to Warp", this.data.isMeetRequirementsToWarp(), i++));
        buttons.collect(this.getStringButton(player, "NPC Name", this.data.getNPCName(), i++));
        buttons.collect(this.getStringButton(player, "NPC Greeting", this.data.getGreeting(), i++));
        buttons.collect(this.getStringButton(player, "NPC Victory", this.data.getWinMessage(), i++));
        buttons.collect(this.getStringButton(player, "NPC Defeat", this.data.getLoseMessage(), i++));
        buttons.collect(this.getStringButton(player, "NPC Skin (Player Name)", this.data.getSkin(), i++));
        buttons.collect(this.getUnsupportedButton("NPC Texture Index", i++));
        buttons.collect(this.getStringButton(player, "Rules Lore", this.data.getRuleString(), i++));
        buttons.collect(this.getUnsupportedButton("Quest Requirements", i++));
        buttons.collect(this.getSpecialButton(player, "Vs Player On Challenge Commands", i++));
        buttons.collect(this.getSpecialButton(player, "Vs NPC On Challenge Commands", i++));
        buttons.collect(this.getNumberButton(player, "Battle Fee", this.data.getFee(), i++));
        buttons.collect(this.getNumberButton(player, "Battle Fee (Rebattle)", this.data.getRebattleFee(), i++));
        buttons.collect(this.getSpecialButton(player, "Battle Mode", this.data.getFormat().name(), i++));
        buttons.collect(this.getStringButton(player, "Hologram", this.data.hologram, i++));
        buttons.collect(this.getNumberButton(player, "Minimum Level Requirement", this.data.minLevel, i++));
        buttons.collect(this.getBooleanButton(player, "Can Rebattle After Winning", this.data.allowRebattle, i++));
        buttons.collect(this.getBooleanButton(player, "Give Fee to Leader", this.data.giveFeeToLeader, i++));
        buttons.collect(this.supported(PokemonFeature.BATTLE_GIMMICKS) ? this.getSpecialButton(player, "Battle Gimmick Mode", GymDataUI.orDefault(this.data.battleGimmick), i++) : this.getUnsupportedButton("Battle Gimmick Mode", i++));
        buttons.collect(this.getBooleanButton(player, "Maximize PP", this.data.maxPP, i++));

        buttons.collect(this.data.getStats().getButton(66));
        buttons.collect(Button.builder()
                .name(ChatFormatting.BLUE + "Go Back")
                .item(new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE))
                .index(68)
                .build()
        );
    }

    private Button getNumberButton(PlayerReference player, String name, int value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.YELLOW + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getSpecialButton(PlayerReference player, String name, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private boolean supported(PokemonFeature feature) {
        return Mods.pokemon().supports(feature);
    }

    private Button getUnsupportedButton(String name, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_GRAY + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Not supported by this Pokémon mod")
                .item(new ItemStack(Blocks.GRAY_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private static String orDefault(String value) {
        return value == null || value.isBlank() ? "Default" : value;
    }

    /**
     * Cycles to the option after the current one, passing through the mod's default (empty) when {@code allowDefault}.
     */
    private static String next(List<String> options, String current, boolean allowDefault) {
        var cycle = new ArrayList<String>();
        if (allowDefault) {
            cycle.add("");
        }
        cycle.addAll(options);
        if (cycle.isEmpty()) {
            return "";
        }
        var index = cycle.indexOf(current == null ? "" : current);
        return cycle.get((index + 1) % cycle.size());
    }

    private Button getSpecialButton(PlayerReference player, String name, String value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getLeadersButton(PlayerReference player, String name, int value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value + " player leader" + (value == 1 ? "" : "s"))
                .item(new ItemStack(Items.DIAMOND))
                .index(index)
                .build();
    }

    private Button getTeamButton(PlayerReference player, String name, Team value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getPokemon().size() + " Pokémon")
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value.isLocked() ? "Locked" : "Unlocked"))
                .item(Mods.pokemon().pokeBallItem("poke_ball"))
                .index(index)
                .build();
    }

    private Button getRulesButton(PlayerReference player, String name, BattleRulesAG value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        Item item = Config.settings().getRulesButtonItem().stack().getItem();
        if (item == null) {
            item = Items.BOOK;
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getLore())
                .item(new ItemStack(item))
                .index(index)
                .build();
    }

    private Button getCategoryButton(PlayerReference player, String name, Category value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        if (value != null) {
            return Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getName())
                    .item(value.generateDisplayItem())
                    .index(index)
                    .build();
        } else {
            return Button.builder()
                    .name(ChatFormatting.LIGHT_PURPLE + name)
                    .lore(ChatFormatting.RESET + "" + ChatFormatting.DARK_RED + "No Category")
                    .item(new ItemStack(Blocks.BARRIER))
                    .index(index)
                    .build();
        }
    }

    private Button getStringButton(PlayerReference player, String name, Object value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.DARK_PURPLE + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value)
                .item(new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getColourButton(PlayerReference player, String name, ChatFormatting color, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(color + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + color.getFriendlyName())
                .item(new ItemStack(GuiHelper.getWoolForMetadata(color.getMetadata())))
                .index(index)
                .build();
    }

    private Button getLocationButton(PlayerReference player, String name, Position value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.DARK_AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()))
                .item(new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    private Button getItemButton(PlayerReference player, String name, ConfigurableItemStack value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        Item selected = value.stack().getItem();
        if (selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }
        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString())
                .item(new ItemStack(selected))
                .index(index)
                .build();
    }

    private Button getBooleanButton(PlayerReference player, String name, boolean value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Button.builder().index(index).item(Blocks.BARRIER).name(Config.format("configNoPerms")).build();
        }
        return Button.builder()
                .name(ChatFormatting.GOLD + name)
                .lore(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"))
                .item(new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE))
                .index(index)
                .build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, Click click) {
        if (!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if (index == -999) {
            LastEditorUI.saveLastUI(player, this);
            return;
        }
        Class<?> clazz = this.data.getClass();
        switch (index) {
            case 0:
                AtlantisUI.open(player, new NumericalFieldUI("Level Cap", this, this.data, clazz.getDeclaredField("levelCap"), 1, 5, 10));
                break;
            case 1:
                AtlantisUI.open(player, new NumericalFieldUI("Team Size", this, this.data, clazz.getDeclaredField("teamSize"), 1, 2, 3));
                break;
            case 2:
                this.data.raiseToLevelCap = !this.data.raiseToLevelCap;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 3:
                this.data.raiseToLevelCapLeadersOnly = !this.data.raiseToLevelCapLeadersOnly;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 4:
                if (!this.supported(PokemonFeature.TEAM_PREVIEW)) {
                    break;
                }
                this.data.previewTeams = !this.data.previewTeams;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 5:
                if (!this.supported(PokemonFeature.BATTLE_AI)) {
                    break;
                }
                this.data.ai = GymDataUI.next(Mods.pokemon().trainerAIs(), this.data.ai, false);
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 6:
                AtlantisUI.open(player, new TeamFieldUI("Base Team", this, this.data.team, false));
                break;
            case 7:
                this.data.copyBaseTeam = !this.data.copyBaseTeam;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 8:
                this.data.usePlayerTeams = !this.data.usePlayerTeams;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 9:
                if (!this.supported(PokemonFeature.BOSS_TIERS)) {
                    break;
                }
                this.data.bossMode = GymDataUI.next(Mods.pokemon().bossTiers(), this.data.bossMode, true);
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 10:
                AtlantisUI.open(player, new RulesFieldUI("Vs Player Battle Rules", this, this.data.battleRulesPlayer, false));
                break;
            case 11:
                AtlantisUI.open(player, new RulesFieldUI("Vs NPC Battle Rules", this, this.data.battleRulesNPC, true));
                break;
            case 12:
                this.data.enforceTyping = !this.data.enforceTyping;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 13:
                AtlantisUI.open(player, new NumericalFieldUI("Battle Cooldown", this, this.data,
                        clazz.getDeclaredField("cooldown"), 1000, 60000, 300000));
                break;
            case 14:
                AtlantisUI.open(player, new ItemFieldUI("Badge Item", this, this.data, clazz.getDeclaredField("badge")));
                break;
            case 15:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("badgeName"), this);
                break;
            case 16:
                AtlantisUI.open(player, new NumericalFieldUI("Display Index", this, this.data,
                        clazz.getDeclaredField("displayIndex"), 1, 2, 3));
                break;
            case 17:
                AtlantisUI.open(player, new BadgeRequirementUI("Badge Requirements", this, this.data));
                break;
            case 18:
                AtlantisUI.open(player, new RewardsUI(this, this.data.startCommandsPlayer));
                break;
            case 19:
                AtlantisUI.open(player, new RewardsUI(this, this.data.startCommandsNPC));
                break;
            case 20:
                AtlantisUI.open(player, new RewardsUI(this, this.data.playerWinCommandsPlayer));
                break;
            case 21:
                AtlantisUI.open(player, new RewardsUI(this, this.data.playerWinCommandsNPC));
                break;
            case 22:
                AtlantisUI.open(player, new RewardsUI(this, this.data.playerLoseCommandsPlayer));
                break;
            case 23:
                AtlantisUI.open(player, new RewardsUI(this, this.data.playerLoseCommandsNPC));
                break;
            case 24:
                AtlantisUI.open(player, new LeadersUI(this, this.data));
                break;
            case 25:
                this.data.teleportBack = !this.data.teleportBack;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 26:
                this.data.meetRequirementsToWarp = !this.data.meetRequirementsToWarp;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 27:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("npcName"), this);
                break;
            case 28:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("greeting"), this);
                break;
            case 29:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("winMessage"), this);
                break;
            case 30:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("loseMessage"), this);
                break;
            case 31:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("skin"), this);
                break;
            case 32:
                break;
            case 33:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("ruleString"), this);
                break;
            case 34:
                break;
            case 35:
                AtlantisUI.open(player, new RewardsUI(this, this.data.challengeCommandsPlayer));
                break;
            case 36:
                AtlantisUI.open(player, new RewardsUI(this, this.data.challengeCommandsNPC));
                break;
            case 37:
                AtlantisUI.open(player, new NumericalFieldUI("Battle Fee", this, this.data,
                        clazz.getDeclaredField("fee"), 1, 10, 100));
                break;
            case 38:
                AtlantisUI.open(player, new NumericalFieldUI("Battle Fee (Rebattle)", this, this.data,
                        clazz.getDeclaredField("rebattleFee"), 1, 10, 100));
                break;
            case 39:
                this.data.format = UBattleFormat.values()[(this.data.format.ordinal() + 1) % UBattleFormat.values().length];
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 40:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("hologram"), this);
                break;
            case 41:
                AtlantisUI.open(player, new NumericalFieldUI("Minimum Level Requirement", this, this.data,
                        clazz.getDeclaredField("minLevel"), 1, 5, 10));
                break;
            case 42:
                this.data.allowRebattle = !this.data.allowRebattle;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 43:
                this.data.giveFeeToLeader = !this.data.giveFeeToLeader;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 44:
                if (!this.supported(PokemonFeature.BATTLE_GIMMICKS)) {
                    break;
                }
                this.data.battleGimmick = GymDataUI.next(Mods.pokemon().battleGimmicks(), this.data.battleGimmick, true);
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 45:
                this.data.maxPP = !this.data.maxPP;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 66:
                if (click.style().isShift()) {
                    this.data.getStats().reset();
                    AtlantisUI.open(player, new GymDataUI(this));
                }
                break;
            case 68:
                AtlantisUI.open(player, this.parent);
                break;
        }
    }
}
