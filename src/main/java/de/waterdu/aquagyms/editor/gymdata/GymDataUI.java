package de.waterdu.aquagyms.editor.gymdata;

import com.pixelmonmod.pixelmon.api.pokemon.boss.BossTierRegistry;
import com.pixelmonmod.pixelmon.api.registries.PixelmonItems;
import com.pixelmonmod.pixelmon.enums.EnumOldGenMode;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.generic.ItemFieldUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.editor.generic.NumericalFieldUI;
import de.waterdu.aquagyms.editor.generic.RulesFieldUI;
import de.waterdu.aquagyms.editor.generic.TeamFieldUI;
import de.waterdu.aquagyms.editor.gym.BadgeRequirementUI;
import de.waterdu.aquagyms.editor.gym.LeadersUI;
import de.waterdu.aquagyms.editor.gym.QuestRequirementUI;
import de.waterdu.aquagyms.editor.gym.RewardsUI;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.gym.structures.rules.BattleRulesAG;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.GuiHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.ui.api.Button;
import de.waterdu.atlantis.ui.api.ClickState;
import de.waterdu.atlantis.ui.api.Page;
import de.waterdu.atlantis.ui.api.PageOptions;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.item.ParsedItemStack;
import lombok.SneakyThrows;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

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
    public PageOptions getPageOptions(PlayerReference player) {
        return PageOptions.builder().setRows(6).setTitle("GymData Editor").setInventoryHidden(true).build();
    }

    @SneakyThrows
    @Override
    public void addButtons(PlayerReference player, Set<Button> buttons) {
        int i = 0;
        buttons.add(this.getNumberButton(player, "Level Cap", this.data.getLevelCap(), i++));
        buttons.add(this.getNumberButton(player, "Team Size", this.data.getTeamSize(), i++));
        buttons.add(this.getBooleanButton(player, "Raise to Level Cap", this.data.isRaiseToLevelCap(), i++));
        buttons.add(this.getBooleanButton(player, "Raise to Level Cap (Leaders Only)", this.data.isRaiseToLevelCapLeadersOnly(), i++));
        buttons.add(this.getBooleanButton(player, "Preview Teams", this.data.isPreviewTeams(), i++));
        buttons.add(this.getSpecialButton(player, "Battle AI", this.data.getAi().name(), i++));
        buttons.add(this.getTeamButton(player, "Base Team", this.data.getTeam(), i++));
        buttons.add(this.getBooleanButton(player, "Leaders Copy Base Team", this.data.isCopyBaseTeam(), i++));
        buttons.add(this.getBooleanButton(player, "NPCs Use Player Teams", this.data.isUsePlayerTeams(), i++));
        buttons.add(this.getSpecialButton(player, "Boss Mode", this.data.getBossMode(), i++));
        buttons.add(this.getRulesButton(player, "Vs Player Battle Rules", this.data.getBattleRulesPlayer(), i++));
        buttons.add(this.getRulesButton(player, "Vs NPC Battle Rules", this.data.getBattleRulesNPC(), i++));
        buttons.add(this.getBooleanButton(player, "Enforce Typing", this.data.isEnforceTyping(), i++));
        buttons.add(this.getNumberButton(player, "Battle Cooldown (ms)", this.data.getCooldown(), i++));
        buttons.add(this.getItemButton(player, "Badge Item", this.data.getBadge(), i++));
        buttons.add(this.getStringButton(player, "Badge Name", this.data.getBadgeName(), i++));
        buttons.add(this.getNumberButton(player, "Display Index", this.data.getDisplayIndex(), i++));
        buttons.add(this.getSpecialButton(player, "Badge Requirements", i++));
        buttons.add(this.getSpecialButton(player, "Vs Player Start Commands", i++));
        buttons.add(this.getSpecialButton(player, "Vs NPC Start Commands", i++));
        buttons.add(this.getSpecialButton(player, "Vs Player Victory Commands", i++));
        buttons.add(this.getSpecialButton(player, "Vs NPC Victory Commands", i++));
        buttons.add(this.getSpecialButton(player, "Vs Player Defeat Commands", i++));
        buttons.add(this.getSpecialButton(player, "Vs NPC Defeat Commands", i++));
        buttons.add(this.getLeadersButton(player, "Player Leaders", this.data.leaders.size(), i++));
        buttons.add(this.getBooleanButton(player, "Teleport Back After Battle", this.data.isTeleportBack(), i++));
        buttons.add(this.getBooleanButton(player, "Meet Badge Requirements to Warp", this.data.isMeetRequirementsToWarp(), i++));
        buttons.add(this.getStringButton(player, "NPC Name", this.data.getNPCName(), i++));
        buttons.add(this.getStringButton(player, "NPC Greeting", this.data.getGreeting(), i++));
        buttons.add(this.getStringButton(player, "NPC Victory", this.data.getWinMessage(), i++));
        buttons.add(this.getStringButton(player, "NPC Defeat", this.data.getLoseMessage(), i++));
        buttons.add(this.getStringButton(player, "NPC Texture", this.data.getTexture(), i++));
        buttons.add(this.getNumberButton(player, "NPC Texture Index", this.data.getTextureIndex(), i++));
        buttons.add(this.getStringButton(player, "Rules Lore", this.data.getRuleString(), i++));
        buttons.add(this.getSpecialButton(player, "Quest Requirements", i++));
        buttons.add(this.getSpecialButton(player, "Vs Player On Challenge Commands", i++));
        buttons.add(this.getSpecialButton(player, "Vs NPC On Challenge Commands", i++));
        buttons.add(this.getNumberButton(player, "Battle Fee", this.data.getFee(), i++));
        buttons.add(this.getNumberButton(player, "Battle Fee (Rebattle)", this.data.getRebattleFee(), i++));
        buttons.add(this.getSpecialButton(player, "Battle Mode", this.data.getBattleType().name(), i++));
        buttons.add(this.getStringButton(player, "Hologram", this.data.hologram, i++));
        buttons.add(this.getNumberButton(player, "Minimum Level Requirement", this.data.minLevel, i++));
        buttons.add(this.getBooleanButton(player, "Can Rebattle After Winning", this.data.allowRebattle, i++));
        buttons.add(this.getBooleanButton(player, "Give Fee to Leader", this.data.giveFeeToLeader, i++));
        buttons.add(this.getSpecialButton(player, "Battle Gimmick Mode", this.data.battleGimmick.name(), i++));
        buttons.add(this.getBooleanButton(player, "Maximize PP", this.data.maxPP, i++));

        buttons.add(this.data.getStats().getButton(66));
        buttons.add(Button.of(ChatFormatting.BLUE + "Go Back", null, new ItemStack(Blocks.BLUE_STAINED_GLASS_PANE), 68).build());
    }

    private Button getNumberButton(PlayerReference player, String name, int value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.YELLOW + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value,
                new ItemStack(Blocks.YELLOW_STAINED_GLASS_PANE), index).build();
    }

    private Button getSpecialButton(PlayerReference player, String name, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, null,
                new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE), index).build();
    }

    private Button getSpecialButton(PlayerReference player, String name, String value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value,
                new ItemStack(Blocks.MAGENTA_STAINED_GLASS_PANE), index).build();
    }

    private Button getLeadersButton(PlayerReference player, String name, int value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.AQUA + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value + " player leader" + (value == 1 ? "" : "s"),
                new ItemStack(Items.DIAMOND), index).build();
    }

    private Button getTeamButton(PlayerReference player, String name, Team value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getPokemon().size() + " Pokémon\n" +
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value.isLocked() ? "Locked" : "Unlocked"),
                new ItemStack(PixelmonItems.poke_ball), index).build();
    }

    private Button getRulesButton(PlayerReference player, String name, BattleRulesAG value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        Item item = Config.settings().getRulesButtonItem().stack().getItem();
        if(item == null) {
            item = Items.BOOK;
        }
        return Button.of(
                ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getLore(),
                new ItemStack(item), index).build();
    }

    private Button getCategoryButton(PlayerReference player, String name, Category value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        if(value != null) {
            return Button.of(
                    ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.getName(),
                    value.generateDisplayItem(), index).build();
        } else {
            return Button.of(
                    ChatFormatting.LIGHT_PURPLE + name, ChatFormatting.RESET + "" + ChatFormatting.DARK_RED + "No Category",
                    new ItemStack(Blocks.BARRIER), index).build();
        }
    }

    private Button getStringButton(PlayerReference player, String name, Object value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.DARK_PURPLE + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value,
                new ItemStack(Blocks.PURPLE_STAINED_GLASS_PANE), index).build();
    }

    private Button getColourButton(PlayerReference player, String name, ChatFormatting color, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                color + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + color.getFriendlyName(),
                new ItemStack(GuiHelper.getWoolForMetadata(color.getMetadata())), index).build();
    }

    private Button getLocationButton(PlayerReference player, String name, Position value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.DARK_AQUA + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value == null ? "Not Set" : value.toString()),
                new ItemStack(Blocks.CYAN_STAINED_GLASS_PANE), index).build();
    }

    private Button getItemButton(PlayerReference player, String name, ParsedItemStack value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        Item selected = value.stack().getItem();
        if(selected == null) {
            selected = Item.BY_BLOCK.get(Blocks.BARRIER);
        }
        return Button.of(
                ChatFormatting.AQUA + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + value.originalString(),
                new ItemStack(selected), index).build();
    }

    private Button getBooleanButton(PlayerReference player, String name, boolean value, int index) {
        if(!PermGates.hasPermission(player, this, index)) {
            return Button.builder().setIndex(index).setItem(Blocks.BARRIER).setName(Config.format("configNoPerms")).build();
        }
        return Button.of(
                ChatFormatting.GOLD + name,
                ChatFormatting.RESET + "" + ChatFormatting.GRAY + (value ? "Yes" : "No"),
                new ItemStack(Blocks.ORANGE_STAINED_GLASS_PANE), index).build();
    }

    @SneakyThrows
    @Override
    public void onButtonClick(PlayerReference player, int index, ClickState clickState) {
        if(!PermGates.hasPermission(player, this, index)) {
            return;
        }
        if(index == -999) {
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
                this.data.previewTeams = !this.data.previewTeams;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 5:
                this.data.ai = this.data.ai.getNextMode();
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
                if(this.data.bossMode == null) {
                    this.data.bossMode = BossTierRegistry.getRandomBossTier().getID();
                } else {
                    int bossModeIndex = BossTierRegistry.getBossTiers().indexOf(BossTierRegistry.getBossTierUnsafe(this.data.bossMode));
                    if(++bossModeIndex >= BossTierRegistry.getBossTiers().size()) {
                        bossModeIndex = 0;
                    }
                    this.data.bossMode = BossTierRegistry.getBossTiers().get(bossModeIndex).getID();
                }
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
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("texture"), this);
                break;
            case 32:
                AtlantisUI.open(player, new NumericalFieldUI("NPC Texture Index", this, this.data,
                        clazz.getDeclaredField("textureIndex"), 1, 2, 3));
                break;
            case 33:
                AquaGyms.TEXT_LISTENER.put(player, this.data, clazz.getDeclaredField("ruleString"), this);
                break;
            case 34:
                AtlantisUI.open(player, new QuestRequirementUI("Quest Requirements", this, this.data));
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
                this.data.battleType = this.data.battleType.next();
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
                this.data.battleGimmick = this.data.battleGimmick == EnumOldGenMode.Both ?
                        EnumOldGenMode.World : EnumOldGenMode.values()[this.data.battleGimmick.ordinal() + 1];
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 45:
                this.data.maxPP = !this.data.maxPP;
                AtlantisUI.open(player, new GymDataUI(this));
                break;
            case 66:
                if(clickState.getStyle() == ClickState.ClickStyle.SHIFT) {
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
