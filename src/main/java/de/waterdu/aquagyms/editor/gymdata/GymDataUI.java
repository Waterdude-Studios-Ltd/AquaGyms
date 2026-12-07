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
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.Buttons;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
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
        Buttons.Gated fields = Buttons.gated(player, this);
        int i = 0;
        buttons.collect(fields.number("Level Cap", this.data.getLevelCap(), i++));
        buttons.collect(fields.number("Team Size", this.data.getTeamSize(), i++));
        buttons.collect(fields.toggle("Raise to Level Cap", this.data.isRaiseToLevelCap(), i++));
        buttons.collect(fields.toggle("Raise to Level Cap (Leaders Only)", this.data.isRaiseToLevelCapLeadersOnly(), i++));
        buttons.collect(this.supported(PokemonFeature.TEAM_PREVIEW) ? fields.toggle("Preview Teams", this.data.isPreviewTeams(), i++) : this.getUnsupportedButton("Preview Teams", i++));
        buttons.collect(this.supported(PokemonFeature.BATTLE_AI) ? fields.submenu("Battle AI", GymDataUI.orDefault(this.data.getAi()), i++) : this.getUnsupportedButton("Battle AI", i++));
        buttons.collect(this.getTeamButton(player, "Base Team", this.data.getTeam(), i++));
        buttons.collect(fields.toggle("Leaders Copy Base Team", this.data.isCopyBaseTeam(), i++));
        buttons.collect(fields.toggle("NPCs Use Player Teams", this.data.isUsePlayerTeams(), i++));
        buttons.collect(this.supported(PokemonFeature.BOSS_TIERS) ? fields.submenu("Boss Mode", GymDataUI.orDefault(this.data.getBossMode()), i++) : this.getUnsupportedButton("Boss Mode", i++));
        buttons.collect(this.getRulesButton(player, "Vs Player Battle Rules", this.data.getBattleRulesPlayer(), i++));
        buttons.collect(this.getRulesButton(player, "Vs NPC Battle Rules", this.data.getBattleRulesNPC(), i++));
        buttons.collect(fields.toggle("Enforce Typing", this.data.isEnforceTyping(), i++));
        buttons.collect(fields.number("Battle Cooldown (ms)", this.data.getCooldown(), i++));
        buttons.collect(fields.item("Badge Item", this.data.getBadge(), i++));
        buttons.collect(fields.text("Badge Name", this.data.getBadgeName(), i++));
        buttons.collect(fields.number("Display Index", this.data.getDisplayIndex(), i++));
        buttons.collect(fields.submenu("Badge Requirements", i++));
        buttons.collect(fields.submenu("Vs Player Start Commands", i++));
        buttons.collect(fields.submenu("Vs NPC Start Commands", i++));
        buttons.collect(fields.submenu("Vs Player Victory Commands", i++));
        buttons.collect(fields.submenu("Vs NPC Victory Commands", i++));
        buttons.collect(fields.submenu("Vs Player Defeat Commands", i++));
        buttons.collect(fields.submenu("Vs NPC Defeat Commands", i++));
        buttons.collect(this.getLeadersButton(player, "Player Leaders", this.data.leaders.size(), i++));
        buttons.collect(fields.toggle("Teleport Back After Battle", this.data.isTeleportBack(), i++));
        buttons.collect(fields.toggle("Meet Badge Requirements to Warp", this.data.isMeetRequirementsToWarp(), i++));
        buttons.collect(fields.text("NPC Name", this.data.getNPCName(), i++));
        buttons.collect(fields.text("NPC Greeting", this.data.getGreeting(), i++));
        buttons.collect(fields.text("NPC Victory", this.data.getWinMessage(), i++));
        buttons.collect(fields.text("NPC Defeat", this.data.getLoseMessage(), i++));
        buttons.collect(fields.text("NPC Skin (Player Name)", this.data.getSkin(), i++));
        buttons.collect(this.getUnsupportedButton("NPC Texture Index", i++));
        buttons.collect(fields.text("Rules Lore", this.data.getRuleString(), i++));
        buttons.collect(this.getUnsupportedButton("Quest Requirements", i++));
        buttons.collect(fields.submenu("Vs Player On Challenge Commands", i++));
        buttons.collect(fields.submenu("Vs NPC On Challenge Commands", i++));
        buttons.collect(fields.number("Battle Fee", this.data.getFee(), i++));
        buttons.collect(fields.number("Battle Fee (Rebattle)", this.data.getRebattleFee(), i++));
        buttons.collect(fields.submenu("Battle Mode", this.data.getFormat().name(), i++));
        buttons.collect(fields.text("Hologram", this.data.hologram, i++));
        buttons.collect(fields.number("Minimum Level Requirement", this.data.minLevel, i++));
        buttons.collect(fields.toggle("Can Rebattle After Winning", this.data.allowRebattle, i++));
        buttons.collect(fields.toggle("Give Fee to Leader", this.data.giveFeeToLeader, i++));
        buttons.collect(this.supported(PokemonFeature.BATTLE_GIMMICKS) ? fields.submenu("Battle Gimmick Mode", GymDataUI.orDefault(this.data.battleGimmick), i++) : this.getUnsupportedButton("Battle Gimmick Mode", i++));
        buttons.collect(fields.toggle("Maximize PP", this.data.maxPP, i++));

        buttons.collect(this.data.getStats().getButton(66));
        buttons.collect(Buttons.goBack(68));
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

    private Button getLeadersButton(PlayerReference player, String name, int value, int index) {
        if (!PermGates.hasPermission(player, this, index)) {
            return Buttons.noPermission(index);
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
            return Buttons.noPermission(index);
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
            return Buttons.noPermission(index);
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
