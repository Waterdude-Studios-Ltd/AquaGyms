package de.waterdu.aquagyms.editor.gymdata;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.GatedPage;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.generic.RulesFieldUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.editor.gym.BadgeRequirementUI;
import de.waterdu.aquagyms.editor.gym.LeadersUI;
import de.waterdu.aquagyms.editor.gym.RewardsUI;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.ReflectionHelper;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class GymDataUI implements GatedPage {
    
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
        return PageOptions.builder()
                .rows(6)
                .title("GymData Editor")
                .inventoryHidden(true)
                .outsideScreenClick(LastEditorUI.saveOnOutsideClick(this))
                .build();
    }

    @Override
    public void addButtons(PlayerReference player, ButtonCollector buttons) {
        Buttons.Gated fields = Buttons.gated(player, this);
        int i = 0;
        buttons.collect(fields.number("Level Cap", this.data.getLevelCap(), i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Level Cap", this, this.data, this.field("levelCap"), 1, 5, 10))));
        buttons.collect(fields.number("Team Size", this.data.getTeamSize(), i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Team Size", this, this.data, this.field("teamSize"), 1, 2, 3))));
        buttons.collect(fields.toggle("Raise to Level Cap", this.data.isRaiseToLevelCap(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.raiseToLevelCap = !this.data.raiseToLevelCap)));
        buttons.collect(fields.toggle("Raise to Level Cap (Leaders Only)", this.data.isRaiseToLevelCapLeadersOnly(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.raiseToLevelCapLeadersOnly = !this.data.raiseToLevelCapLeadersOnly)));
        buttons.collect(this.supported(PokemonFeature.TEAM_PREVIEW) ? fields.toggle("Preview Teams", this.data.isPreviewTeams(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.previewTeams = !this.data.previewTeams)) : this.getUnsupportedButton("Preview Teams", i++));
        buttons.collect(this.supported(PokemonFeature.BATTLE_AI) ? fields.submenu("Battle AI", GymDataUI.orDefault(this.data.getAi()), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.ai = GymDataUI.next(Mods.pokemon().trainerAIs(), this.data.ai, false))) : this.getUnsupportedButton("Battle AI", i++));
        buttons.collect(this.getTeamButton(player, "Base Team", this.data.getTeam(), i++).sync().onClick(click -> AtlantisUI.open(player, new TeamFieldUI("Base Team", this, this.data.team, false))));
        buttons.collect(fields.toggle("Leaders Copy Base Team", this.data.isCopyBaseTeam(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.copyBaseTeam = !this.data.copyBaseTeam)));
        buttons.collect(fields.toggle("NPCs Use Player Teams", this.data.isUsePlayerTeams(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.usePlayerTeams = !this.data.usePlayerTeams)));
        buttons.collect(this.supported(PokemonFeature.BOSS_TIERS) ? fields.submenu("Boss Mode", GymDataUI.orDefault(this.data.getBossMode()), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.bossMode = GymDataUI.next(Mods.pokemon().bossTiers(), this.data.bossMode, true))) : this.getUnsupportedButton("Boss Mode", i++));
        buttons.collect(this.getRulesButton(player, "Vs Player Battle Rules", this.data.getBattleRulesPlayer(), i++).sync().onClick(click -> AtlantisUI.open(player, new RulesFieldUI("Vs Player Battle Rules", this, this.data.battleRulesPlayer, false))));
        buttons.collect(this.getRulesButton(player, "Vs NPC Battle Rules", this.data.getBattleRulesNPC(), i++).sync().onClick(click -> AtlantisUI.open(player, new RulesFieldUI("Vs NPC Battle Rules", this, this.data.battleRulesNPC, true))));
        buttons.collect(fields.toggle("Enforce Typing", this.data.isEnforceTyping(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.enforceTyping = !this.data.enforceTyping)));
        buttons.collect(fields.number("Battle Cooldown (ms)", this.data.getCooldown(), i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Battle Cooldown", this, this.data, this.field("cooldown"), 1000, 60000, 300000))));
        buttons.collect(fields.item("Badge Item", this.data.getBadge(), i++).sync().onClick(click -> AtlantisUI.open(player, new ItemFieldUI("Badge Item", this, this.data, this.field("badge")))));
        buttons.collect(fields.text("Badge Name", this.data.getBadgeName(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("badgeName"), this)));
        buttons.collect(fields.number("Display Index", this.data.getDisplayIndex(), i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Display Index", this, this.data, this.field("displayIndex"), 1, 2, 3))));
        buttons.collect(fields.submenu("Badge Requirements", i++).sync().onClick(click -> AtlantisUI.open(player, new BadgeRequirementUI("Badge Requirements", this, this.data))));
        buttons.collect(fields.submenu("Vs Player Start Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.startCommandsPlayer))));
        buttons.collect(fields.submenu("Vs NPC Start Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.startCommandsNPC))));
        buttons.collect(fields.submenu("Vs Player Victory Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.playerWinCommandsPlayer))));
        buttons.collect(fields.submenu("Vs NPC Victory Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.playerWinCommandsNPC))));
        buttons.collect(fields.submenu("Vs Player Defeat Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.playerLoseCommandsPlayer))));
        buttons.collect(fields.submenu("Vs NPC Defeat Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.playerLoseCommandsNPC))));
        buttons.collect(this.getLeadersButton(player, "Player Leaders", this.data.leaders.size(), i++).sync().onClick(click -> AtlantisUI.open(player, new LeadersUI(this, this.data))));
        buttons.collect(fields.toggle("Teleport Back After Battle", this.data.isTeleportBack(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.teleportBack = !this.data.teleportBack)));
        buttons.collect(fields.toggle("Meet Badge Requirements to Warp", this.data.isMeetRequirementsToWarp(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.meetRequirementsToWarp = !this.data.meetRequirementsToWarp)));
        buttons.collect(fields.text("NPC Name", this.data.getNPCName(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("npcName"), this)));
        buttons.collect(fields.text("NPC Greeting", this.data.getGreeting(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("greeting"), this)));
        buttons.collect(fields.text("NPC Victory", this.data.getWinMessage(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("winMessage"), this)));
        buttons.collect(fields.text("NPC Defeat", this.data.getLoseMessage(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("loseMessage"), this)));
        buttons.collect(fields.text("NPC Skin (Player Name)", this.data.getSkin(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("skin"), this)));
        buttons.collect(this.getUnsupportedButton("NPC Texture Index", i++));
        buttons.collect(fields.text("Rules Lore", this.data.getRuleString(), i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("ruleString"), this)));
        buttons.collect(this.getUnsupportedButton("Quest Requirements", i++));
        buttons.collect(fields.submenu("Vs Player On Challenge Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.challengeCommandsPlayer))));
        buttons.collect(fields.submenu("Vs NPC On Challenge Commands", i++).sync().onClick(click -> AtlantisUI.open(player, new RewardsUI(this, this.data.challengeCommandsNPC))));
        buttons.collect(fields.number("Battle Fee", this.data.getFee(), i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Battle Fee", this, this.data, this.field("fee"), 1, 10, 100))));
        buttons.collect(fields.number("Battle Fee (Rebattle)", this.data.getRebattleFee(), i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Battle Fee (Rebattle)", this, this.data, this.field("rebattleFee"), 1, 10, 100))));
        buttons.collect(fields.submenu("Battle Mode", this.data.getFormat().name(), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.format = UBattleFormat.values()[(this.data.format.ordinal() + 1) % UBattleFormat.values().length])));
        buttons.collect(fields.text("Hologram", this.data.hologram, i++).sync().onClick(click -> AquaGyms.TEXT_LISTENER.put(player, this.data, this.field("hologram"), this)));
        buttons.collect(fields.number("Minimum Level Requirement", this.data.minLevel, i++).sync().onClick(click -> AtlantisUI.open(player, new NumericalFieldUI("Minimum Level Requirement", this, this.data, this.field("minLevel"), 1, 5, 10))));
        buttons.collect(fields.toggle("Can Rebattle After Winning", this.data.allowRebattle, i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.allowRebattle = !this.data.allowRebattle)));
        buttons.collect(fields.toggle("Give Fee to Leader", this.data.giveFeeToLeader, i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.giveFeeToLeader = !this.data.giveFeeToLeader)));
        buttons.collect(this.supported(PokemonFeature.BATTLE_GIMMICKS) ? fields.submenu("Battle Gimmick Mode", GymDataUI.orDefault(this.data.battleGimmick), i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.battleGimmick = GymDataUI.next(Mods.pokemon().battleGimmicks(), this.data.battleGimmick, true))) : this.getUnsupportedButton("Battle Gimmick Mode", i++));
        buttons.collect(fields.toggle("Maximize PP", this.data.maxPP, i++).sync().onClick(click -> this.changeAndReopen(player, () -> this.data.maxPP = !this.data.maxPP)));

        buttons.collect(this.data.getStats().getButton(66).sync().onClick(click -> this.resetStats(player, click)));
        buttons.collect(Buttons.goBack(68).sync().onClick(click -> AtlantisUI.open(player, this.parent)));
    }

    private void changeAndReopen(PlayerReference player, Runnable change) {
        change.run();
        AtlantisUI.open(player, new GymDataUI(this));
    }

    private void resetStats(PlayerReference player, Click click) {
        if (!click.style().isShift()) {
            return;
        }

        this.data.getStats().reset();
        AtlantisUI.open(player, new GymDataUI(this));
    }

    private Field field(String name) {
        return ReflectionHelper.field(this.data.getClass(), name);
    }

    private boolean supported(PokemonFeature feature) {
        return Mods.pokemon().supports(feature);
    }

    private Button.Builder getUnsupportedButton(String name, int index) {
        return Button.builder()
                .name(ChatFormatting.DARK_GRAY + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + "Not supported by this Pokémon mod")
                .item(new ItemStack(Blocks.GRAY_STAINED_GLASS_PANE))
                .index(index);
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

    private Button.Builder getLeadersButton(PlayerReference player, String name, int value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Buttons.noPermission(index);
        }
        return Button.builder()
                .name(ChatFormatting.AQUA + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value + " player leader" + (value == 1 ? "" : "s"))
                .item(new ItemStack(Items.DIAMOND))
                .index(index);
    }

    private Button.Builder getTeamButton(PlayerReference player, String name, Team value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Buttons.noPermission(index);
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getPokemon().size() + " Pokémon")
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value.isLocked() ? "Locked" : "Unlocked"))
                .item(Mods.pokemon().pokeBallItem("poke_ball"))
                .index(index);
    }

    private Button.Builder getRulesButton(PlayerReference player, String name, BattleRulesAG value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Buttons.noPermission(index);
        }
        Item item = Config.settings().getRulesButtonItem().stack().getItem();
        if (item == null) {
            item = Items.BOOK;
        }
        return Button.builder()
                .name(ChatFormatting.LIGHT_PURPLE + name)
                .loreLines(ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getLore())
                .item(new ItemStack(item))
                .index(index);
    }
}
