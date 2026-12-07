package de.waterdu.aquagyms.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.context.CommandContext;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.editor.PermGates;
import de.waterdu.aquagyms.editor.StartUI;
import de.waterdu.aquagyms.editor.generic.LastEditorUI;
import de.waterdu.aquagyms.exceptions.PokemonImportException;
import de.waterdu.aquagyms.file.Decorations;
import de.waterdu.aquagyms.file.Messages;
import de.waterdu.aquagyms.file.Player;
import de.waterdu.aquagyms.file.Settings;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.GymBattles;
import de.waterdu.aquagyms.gym.queue.Challenge;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.ui.leaders.BadgeManagerUI;
import de.waterdu.aquagyms.ui.leaders.GymManagerUI;
import de.waterdu.aquagyms.ui.leaders.QueueUI;
import de.waterdu.aquagyms.ui.leaders.ViewTeamOtherUI;
import de.waterdu.aquagyms.ui.players.BadgesUI;
import de.waterdu.aquagyms.ui.players.CategoriesUI;
import de.waterdu.aquagyms.ui.players.GymOrE4UI;
import de.waterdu.aquagyms.ui.players.InQueueUI;
import de.waterdu.aquagyms.ui.players.elitefour.EliteFourUI;
import de.waterdu.aquagyms.ui.players.elitefour.EliteFoursUI;
import de.waterdu.aquagyms.ui.players.gym.GymsUI;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.permission.DynamicPermissions;
import de.waterdu.atlantis.permission.PermissionDefault;
import de.waterdu.atlantis.permission.Permissions;
import de.waterdu.atlantis.ui.api.AtlantisUI;
import de.waterdu.atlantis.util.entity.PlayerReference;
import de.waterdu.atlantis.util.server.ArgumentCommand;
import de.waterdu.atlantis.util.server.ServerUtils;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Command extends ArgumentCommand {

    private static final List<String> ADMIN_SUBCOMMANDS = List.of("reload", "clauses", "editor", "import", "badges", "listforms",
            "givegymbadge", "give", "takegymbadge", "take", "removecooldowns", "removeallleaderships", "sete4position",
            "addgymleader", "removegymleader", "addtogymteam", "setgymteam", "adde4leader", "removee4leader");

    /**
     * Gives the admin nodes of the subcommands to the permission manifest.
     */
    @DynamicPermissions(PermissionDefault.GAMEMASTER)
    static List<String> adminNodes() {
        return ADMIN_SUBCOMMANDS.stream().map(subcommand -> "aquagyms.admin." + subcommand).toList();
    }

    /**
     * Checks the admin node of the subcommand in the first argument. An argument that is not an admin subcommand uses
     * {@code aquagyms.admin}, so that typed text never becomes a node.
     */
    private static boolean isAdmin(CommandSourceStack sender, String... args) {
        String subcommand = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "";
        String node = ADMIN_SUBCOMMANDS.contains(subcommand) ? "aquagyms.admin." + subcommand : "aquagyms.admin";
        return Permissions.check(sender, node, PermissionDefault.GAMEMASTER);
    }

    /**
     * Commands are first built before configs load, so this falls back to the defaults until they have.
     */
    private static Settings settings() {
        return AquaGyms.CONFIG.orElse(Settings.class, new Settings());
    }

    @Override
    public String name() {
        return Command.settings().command;
    }

    @Override
    public void execute(CommandContext<CommandSourceStack> context, String... args) {
        CommandSourceStack sender = context.getSource();
        MinecraftServer server = ServerUtils.server();
        
        Settings config = Config.settings();
        
        Text noPerms = Config.negative("noPermission");
        Text invalid = Config.negative("invalidArgs");
        Text notPlayer = Config.negative("notAPlayer");
        Text noRole = Config.negative("notALeader");
        
        boolean isAdmin = Command.isAdmin(sender, args);
        boolean isPlayer = sender.getEntity() instanceof ServerPlayer;
        ServerPlayer player = isPlayer ? (ServerPlayer)sender.getEntity() : null;
        Player gp = isPlayer ? AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null) : null;

        if (args.length == 1) {
            if (this.match(args[0], "reload")) {
                if (isAdmin) {
                    AquaGyms.CONFIG.load(Settings.class);
                    AquaGyms.CONFIG.load(Messages.class);
                    AquaGyms.CONFIG.load(Decorations.class);
                    AquaGyms.CONFIG.load(Gym.class);
                    AquaGyms.CONFIG.load(EliteFour.class);
                    AquaGyms.CONFIG.load(PermGates.class);
                    this.send(sender, Config.positive("reloadFiles"));
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "clauses")) {
                if (isAdmin) {
                    StringBuilder builder = new StringBuilder();
                    boolean first = true;
                    for (var clause : Mods.pokemon().battleClauses()) {
                        if (!first) {
                            builder.append(", ");
                        }
                        builder.append(clause.id());
                        first = false;
                    }
                    this.send(sender, Config.neutral("clausesList", builder.toString()));
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "editor") && isPlayer) {
                if (isAdmin) {
                    if (!LastEditorUI.openLastUI(player)) {
                        AtlantisUI.open(player, new StartUI());
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "import")) {
                if (isAdmin) {
                    for (GymData data : Gyms.getEverything()) {
                        data.getTeam().parsePokepaste(true);
                        for (de.waterdu.aquagyms.gym.structures.data.Player p : data.getLeaders()) {
                            p.getTeam().parsePokepaste(true);
                        }
                    }
                    this.send(sender, Config.positive("importPastes"));
                    AquaGyms.CONFIG.save(Gym.class);
                    AquaGyms.CONFIG.save(EliteFour.class);
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "about")) {
                this.send(sender, Config.format("prefixNeutral").append(AquaGyms.version()));
                this.send(sender, ChatFormatting.AQUA + "By Waterdude - https://www.discord.gg/Ff3bEwb");
                this.send(sender, Config.format("aboutHelp").prepend(ChatFormatting.AQUA));
            } else if (this.match(args[0], "?") || this.match(args[0], "help")) {
                this.send(sender, Text.of(Config.format("prefixNeutral").get() + ChatFormatting.GRAY +
                        "Please refer to the " + ChatFormatting.AQUA + "Aqua" + ChatFormatting.DARK_AQUA + "Gyms " + ChatFormatting.GRAY +
                        "wiki, which can be found at https://gitlab.com/atlantis-development/aquagyms/-/wikis/ !").compile()
                        .setStyle(Style.EMPTY
                                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://gitlab.com/atlantis-development/aquagyms/-/wikis/"))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.of(ChatFormatting.AQUA + "Click to visit!").compile()))
                        )
                );
            } else if (this.match(args[0], "badges")) {
                if (isPlayer) {
                    AtlantisUI.open(player, new BadgesUI(PlayerReference.get(player)));
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "manage")) {
                if (isPlayer) {
                    if (gp.hasRoleNotAdmin()) {
                        AtlantisUI.open(player, new GymManagerUI());
                    } else {
                        this.send(sender, noRole);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "challenge") || this.match(args[0], "chal")) {
                if (isPlayer) {
                    if (gp.hasRoleNotAdmin()) {
                        try {
                            Gyms.acceptChallenge(player, gp);
                        } catch (PokemonImportException e) {
                            e.printStackTrace();
                        }
                    } else {
                        this.send(sender, noRole);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "queue")) {
                if (isPlayer) {
                    if (gp.hasRoleNotAdmin()) {
                        AtlantisUI.open(player, new QueueUI(PlayerReference.get(player)));
                    } else {
                        this.send(sender, noRole);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "disqualify")) {
                if (isPlayer) {
                    if (gp.hasRoleNotAdmin()) {
                        var battle = Mods.pokemon().battle(player);
                        var gymBattle = GymBattles.of(player.getUUID());
                        if (battle == null) {
                            this.send(sender, Config.negative("notInBattle"));
                        } else if (gymBattle.isPresent() && !gymBattle.get().npc() && gymBattle.get().leader().equals(player.getUUID())) {
                            var challenger = gymBattle.get().challengerPlayer().orElse(null);
                            var participant = challenger == null ? null : battle.participant(challenger);
                            if (participant != null) {
                                if (config.isChallengerLoseOnDisqualify() && !config.isStalemateOnDisqualify()) {
                                    battle.forfeit(participant);
                                } else {
                                    battle.end();
                                }
                                this.send(challenger.createCommandSourceStack(), Config.neutral("disqualified", player.getName()));
                                this.send(sender, Config.positive("disqualify", challenger.getName()));
                            } else {
                                this.send(sender, Config.negative("invalidBattle"));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidBattle"));
                        }
                    } else {
                        this.send(sender, noRole);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            }
            else {
                this.send(sender, invalid);
            }
        } else if (args.length == 2) {
            if (this.match(args[0], "badges")) {
                if (isPlayer) {
                    boolean leaderAccess = false;
                    if (Config.settings().isBadgesLeaders()) {
                        leaderAccess = Gyms.getLeaderFor(gp) != null;
                    }
                    if (isAdmin || leaderAccess) {
                        ServerPlayer target = server.getPlayerList().getPlayerByName(args[1]);
                        if (target != null) {
                            AtlantisUI.open(player, new BadgesUI(PlayerReference.get(target)));
                        } else {
                            this.send(sender, Config.negative("notOnline", args[1]));
                        }
                    } else {
                        this.send(sender, noPerms);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "listforms")) {
                if (isAdmin) {
                    if (Mods.pokemon().hasSpecies(args[1])) {
                        StringBuilder builder = new StringBuilder();
                        for (var form : Mods.pokemon().species(args[1]).forms()) {
                            if (builder.length() > 0) {
                                builder.append(", ");
                            }
                            builder.append(form.name().replace("-", ""));
                        }
                        this.send(sender, Config.neutral("formList", args[1], builder.toString()));
                    } else {
                        this.send(sender, Config.negative("invalidSpecies", args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "givegymbadge") || this.match(args[0], "give")) {
                if (isPlayer) {
                    if (isAdmin || (config.leadersHaveGiveGymBadge && gp.hasRole())) {
                        ServerPlayer target = server.getPlayerList().getPlayerByName(args[1]);
                        if (target != null) {
                            AtlantisUI.open(player, new BadgeManagerUI(target, BadgeManagerUI.Mode.GIVE));
                        } else {
                            this.send(sender, Config.negative("notOnline", args[1]));
                        }
                    } else {
                        this.send(sender, noRole);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "takegymbadge") || this.match(args[0], "take")) {
                if (isPlayer) {
                    if (isAdmin || (config.leadersHaveTakeGymBadge && gp.hasRole())) {
                        ServerPlayer target = server.getPlayerList().getPlayerByName(args[1]);
                        if (target != null) {
                            AtlantisUI.open(player, new BadgeManagerUI(target, BadgeManagerUI.Mode.TAKE));
                        } else {
                            this.send(sender, Config.negative("notOnline", args[1]));
                        }
                    } else {
                        this.send(sender, noRole);
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "removecooldowns")) {
                boolean leaderAccess = false;
                if (isPlayer && Config.settings().isRemoveCooldownLeaders()) {
                    leaderAccess = Gyms.getLeaderFor(gp) != null;
                }
                if (isAdmin || leaderAccess) {
                    ServerPlayer target = server.getPlayerList().getPlayerByName(args[1]);
                    if (target != null) {
                        for (Gym gym : AquaGyms.CONFIG.all(Gym.class)) {
                            for (GymData data : gym.getGymData()) {
                                data.getLastFought().removeIf(lastFought -> lastFought.getPlayer().equals(target.getUUID()));
                            }
                        }
                        for (EliteFour e4 : AquaGyms.CONFIG.all(EliteFour.class)) {
                            for (GymDataE4 gde4 : e4.getEliteFourData()) {
                                gde4.getData().getLastFought().removeIf(lastFought -> lastFought.getPlayer().equals(target.getUUID()));
                            }
                            for (GymDataChampion gdc : e4.getChampionData()) {
                                gdc.getData().getLastFought().removeIf(lastFought -> lastFought.getPlayer().equals(target.getUUID()));
                            }
                        }
                        this.send(sender, Config.positive("removeCooldowns", args[1]));
                    } else {
                        this.send(sender, Config.negative("notOnline", args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "removeallleaderships")) {
                if (isAdmin) {
                    Config.player(args[1]).whenComplete((target, err) -> {
                        if (target != null) {
                            List<GymData> datas = target.getLeaderOfAll();
                            for (GymData data : datas) {
                                data.removeLeader(target);
                            }
                            this.send(sender, Config.positive("removeAll", args[1]));
                        } else {
                            this.send(sender, Config.negative("notOnline", args[1]));
                        }
                    });
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "sete4position")) {
                if (isAdmin && isPlayer) {
                    if (gp.hasActiveE4Challenge()) {
                        if (NumberUtils.isParsable(args[1])) {
                            gp.setActiveE4Position(Mth.clamp(Integer.parseInt(args[1]), 0, 3));
                            this.send(sender, Config.neutral("setE4Pos", gp.getActiveE4Position()));
                        } else {
                            this.send(sender, Config.negative("invalidValue"));
                        }
                    } else {
                        this.send(sender, Config.negative("notChallengingE4"));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            }
            else {
                this.send(sender, invalid);
            }
        } else if (args.length == 3) {
            if (this.match(args[0], "takegymbadge") || this.match(args[0], "take")) {
                if (isAdmin) {
                    Player target = PlayerHelper.getPlayer(args[1]).getNow(null);
                    if (target != null) {
                        GymData badge = Gyms.getData(args[2]);
                        if (target.removeBadge(badge)) {
                            this.send(sender, Config.positive("takeGymBadge", badge.getBadgeName(), args[1]));
                        } else {
                            this.send(sender, Config.negative("takeGymBadgeMissing", badge.getBadgeName(), args[1]));
                        }
                    } else {
                        this.send(sender, Config.negative("notOnline", args[1]));
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            }
            else {
                this.send(sender, invalid);
            }
        } else if (args.length == 4) {
            if (this.match(args[0], "givegymbadge") || this.match(args[0], "give")) {
                if (isAdmin) {
                    Player target = PlayerHelper.getPlayer(args[1]).getNow(null);
                    if (target != null) {
                        GymData badge = Gyms.getData(args[2]);
                        if (target.addBadge(badge, args[3])) {
                            this.send(sender, Config.positive("giveGymBadge", badge.getBadgeName(), args[1]));
                        } else {
                            this.send(sender, Config.negative("giveGymBadgeMissing", badge.getBadgeName(), args[1]));
                        }
                    } else {
                        this.send(sender, Config.negative("notOnline", args[1]));
                    }
                } else {
                    this.send(sender, notPlayer);
                }
            } else if (this.match(args[0], "addgymleader")) {
                if (isAdmin) {
                    Gym gym = Gyms.getGym(args[1]);
                    Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                    Player target = PlayerHelper.getPlayer(args[3]).getNow(null);
                    if (gym != null) {
                        if (difficulty != null) {
                            if (target != null) {
                                if (gym.getData(difficulty).addLeader(target)) {
                                    this.send(sender, Config.positive("addGymLeader", target.getName(), gym.getName()));
                                    AquaGyms.CONFIG.save(gym);
                                } else {
                                    this.send(sender, Config.negative("alreadyGymLeader", target.getName(), gym.getName()));
                                }
                            } else {
                                this.send(sender, Config.negative("notOnline", args[3]));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidDifficulty", args[2]));
                        }
                    } else {
                        this.send(sender, Config.negative("gymDoesntExist", args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "removegymleader")) {
                if (isAdmin) {
                    Gym gym = Gyms.getGym(args[1]);
                    Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                    if (gym != null) {
                        if (difficulty != null) {
                            Player target = PlayerHelper.getPlayer(args[3]).getNow(null);
                            if (target != null) {
                                if (gym.getData(difficulty).removeLeader(target)) {
                                    this.send(sender, Config.positive("removeGymLeader", args[3], gym.getName()));
                                    AquaGyms.CONFIG.save(gym);
                                } else {
                                    this.send(sender, Config.negative("notGymLeader", args[3], gym.getName()));
                                }
                            } else {
                                this.send(sender, Config.negative("notOnline", args[3]));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidDifficulty", args[2]));
                        }
                    } else {
                        this.send(sender, Config.negative("gymDoesntExist", args[1]));
                    }
                }
            } else if (this.match(args[0], "viewteam")) {
                if (Permissions.check(sender, "aquagyms.admin.viewteams", PermissionDefault.GAMEMASTER)) {
                    if (isPlayer) {
                        Gym gym = Gyms.getGym(args[1]);
                        Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                        if (gym != null) {
                            if (difficulty != null) {
                                GymData data = gym.getData(difficulty);
                                de.waterdu.aquagyms.gym.structures.data.Player leader = data.getLeaderPlayerObject(args[3]);
                                if (leader != null) {
                                    AtlantisUI.open(player, new ViewTeamOtherUI(leader.getTeam(), leader, data));
                                } else if (this.match(args[3], "npc") && data.getParent().hasNPCLeaders()) {
                                    AtlantisUI.open(player, new ViewTeamOtherUI(data.getTeam(), null, data));
                                } else {
                                    this.send(sender, Config.negative("notGymLeader", args[1], args[3]));
                                }
                            } else {
                                this.send(sender, Config.negative("invalidDifficulty", args[2]));
                            }
                        } else {
                            this.send(sender, Config.negative("gymDoesntExist", args[1]));
                        }
                    } else {
                        this.send(sender, notPlayer);
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "viewrewards")) {
                Gym gym = Gyms.getGym(args[1]);
                Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                if (gym != null) {
                    if (difficulty != null) {
                        GymData data = gym.getData(difficulty);
                        if (this.match(args[3], "npc")) {
                            this.send(sender, Config.format("prefixNeutral").get() + gym.getQualifiedName() +
                                    ChatFormatting.GRAY + " - " + difficulty.getFormattedName() + ChatFormatting.GRAY + " " + 
                                    Config.format("npcRewards"));
                            for (RewardCommand rc : data.getPlayerWinCommandsNPC()) {
                                this.send(sender, rc.getDescriptor().prepend(ChatFormatting.GRAY));
                            }
                        } else if (this.match(args[3], "player")) {
                            this.send(sender, Config.format("prefixNeutral").get() + gym.getQualifiedName() +
                                    ChatFormatting.GRAY + " - " + difficulty.getFormattedName() + ChatFormatting.GRAY + " " + 
                                    Config.format("playerRewards"));
                            for (RewardCommand rc : data.getPlayerWinCommandsPlayer()) {
                                this.send(sender, rc.getDescriptor().prepend(ChatFormatting.GRAY));
                            }
                        }
                    } else {
                        this.send(sender, Config.negative("invalidDifficulty", args[2]));
                    }
                } else {
                    this.send(sender, Config.negative("gymDoesntExist", args[1]));
                }
            } else if (this.match(args[0], "addtogymteam") || this.match(args[0], "setgymteam")) {
                if (isAdmin) {
                    Gym gym = Gyms.getGym(args[1]);
                    if (gym != null) {
                        Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                        if (difficulty != null) {
                            GymData data = gym.getData(difficulty);
                            if (data != null) {
                                if (args[3].matches("https:\\/\\/.+\\/raw")) {
                                    Team team = data.getTeam();
                                    team.setPokepaste(args[3]);
                                    team.parsePokepaste(this.match(args[0], "setgymteam"));
                                    team.setLocked(data.getTeam().isLocked());
                                    data.setTeam(team);
                                    AquaGyms.CONFIG.save(gym);
                                    this.send(sender, Config.positive("setTeam", data.getVenueName()));
                                } else {
                                    this.send(sender, Config.negative("invalidUrl", args[3]));
                                }
                            } else {
                                this.send(sender, Config.negative("invalidDifficulty2", args[2]));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidDifficulty", args[2]));
                        }
                    } else {
                        this.send(sender, Config.negative("gymDoesntExist",  args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            }
            else {
                this.send(sender, invalid);
            }
        } else if (args.length == 5) {
            if (this.match(args[0], "adde4leader")) {
                if (isAdmin) {
                    EliteFour e4 = Gyms.getEliteFour(args[1]);
                    int stage = -1;
                    if (this.match(args[2], "1")) {
                        stage = 0;
                    } else if (this.match(args[2], "2")) {
                        stage = 1;
                    } else if (this.match(args[2], "3")) {
                        stage = 2;
                    } else if (this.match(args[2], "4")) {
                        stage = 3;
                    } else if (this.match(args[2], "C")) {
                        stage = 4;
                    }
                    Difficulty difficulty = Config.settings().getE4Difficulty(args[3]);
                    Player target = PlayerHelper.getPlayer(args[4]).getNow(null);
                    if (e4 != null) {
                        if (stage != -1) {
                            if (difficulty != null) {
                                if (target != null) {
                                    if (stage == 4 ? e4.getDataChampion(difficulty).getData().addLeader(target) : e4.getDataEliteFour(difficulty, stage).getData().addLeader(target)) {
                                        if (stage == 4) {
                                            this.send(sender, Config.positive("addE4LeaderChampion", target.getName(), e4.getName()));
                                        } else {
                                            this.send(sender, Config.positive("addE4Leader", target.getName(), args[2], e4.getName()));
                                        }
                                        AquaGyms.CONFIG.save(e4);
                                    } else {
                                        this.send(sender, Config.negative("alreadyE4Leader", target.getName(), e4.getName()));
                                    }
                                } else {
                                    this.send(sender, Config.negative("notOnline", args[4]));
                                }
                            } else {
                                this.send(sender, Config.negative("invalidDifficulty", args[3]));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidStage", args[2]));
                        }
                    } else {
                        this.send(sender, Config.negative("e4DoesntExist", args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "removee4leader")) {
                if (isAdmin) {
                    EliteFour e4 = Gyms.getEliteFour(args[1]);
                    int stage = -1;
                    if (this.match(args[2], "1")) {
                        stage = 0;
                    } else if (this.match(args[2], "2")) {
                        stage = 1;
                    } else if (this.match(args[2], "3")) {
                        stage = 2;
                    } else if (this.match(args[2], "4")) {
                        stage = 3;
                    } else if (this.match(args[2], "C")) {
                        stage = 4;
                    }
                    Difficulty difficulty = Config.settings().getE4Difficulty(args[3]);
                    if (e4 != null) {
                        if (stage != -1) {
                            if (difficulty != null) {
                                Player target = PlayerHelper.getPlayer(args[4]).getNow(null);
                                if (target != null) {
                                    if (stage == 4 ? e4.getDataChampion(difficulty).getData().removeLeader(target) :
                                            e4.getDataEliteFour(difficulty, stage).getData().removeLeader(target)) {
                                        if (stage == 4) {
                                            this.send(sender, Config.positive("removeE4LeaderChampion", args[4], e4.getName()));
                                        } else {
                                            this.send(sender, Config.positive("removeE4Leader", args[4], args[2], e4.getName()));
                                        }
                                        AquaGyms.CONFIG.save(e4);
                                    } else {
                                        this.send(sender, Config.negative("notE4Leader", args[4], e4.getName()));
                                    }
                                } else {
                                    this.send(sender, Config.negative("notOnline", args[4]));
                                }
                            } else {
                                this.send(sender, Config.negative("invalidDifficulty", args[3]));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidStage", args[2]));
                        }
                    } else {
                        this.send(sender, Config.negative("e4DoesntExist", args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "viewteam")) {
                if (Permissions.check(sender, "aquagyms.admin.viewteams", PermissionDefault.GAMEMASTER)) {
                    if (isPlayer) {
                        EliteFour e4 = Gyms.getEliteFour(args[1]);
                        int stage = -1;
                        if (this.match(args[2], "1")) {
                            stage = 0;
                        } else if (this.match(args[2], "2")) {
                            stage = 1;
                        } else if (this.match(args[2], "3")) {
                            stage = 2;
                        } else if (this.match(args[2], "4")) {
                            stage = 3;
                        } else if (this.match(args[2], "C")) {
                            stage = 4;
                        }
                        Difficulty difficulty = Config.settings().getE4Difficulty(args[3]);
                        if (e4 != null) {
                            if (stage != -1) {
                                if (difficulty != null) {
                                    GymData data = e4.getInternalData(difficulty, stage);
                                    de.waterdu.aquagyms.gym.structures.data.Player leader = data.getLeaderPlayerObject(args[4]);
                                    if (leader != null) {
                                        AtlantisUI.open(player, new ViewTeamOtherUI(leader.getTeam(), leader, data));
                                    } else if (this.match(args[4], "npc") && data.getParent().hasNPCLeaders()) {
                                        AtlantisUI.open(player, new ViewTeamOtherUI(data.getTeam(), null, data));
                                    } else {
                                        this.send(sender, Config.negative("notE4Leader", args[4], args[1]));
                                    }
                                } else {
                                    this.send(sender, Config.negative("invalidDifficulty", args[3]));
                                }
                            } else {
                                this.send(sender, Config.negative("invalidStage", args[2]));
                            }
                        } else {
                            this.send(sender, Config.negative("e4DoesntExist", args[1]));
                        }
                    } else {
                        this.send(sender, notPlayer);
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else if (this.match(args[0], "viewrewards")) {
                EliteFour e4 = Gyms.getEliteFour(args[1]);
                int stage = -1;
                if (this.match(args[2], "1")) {
                    stage = 0;
                } else if (this.match(args[2], "2")) {
                    stage = 1;
                } else if (this.match(args[2], "3")) {
                    stage = 2;
                } else if (this.match(args[2], "4")) {
                    stage = 3;
                } else if (this.match(args[2], "C")) {
                    stage = 4;
                }
                Difficulty difficulty = Config.settings().getE4Difficulty(args[3]);
                if (e4 != null) {
                    if (stage != -1) {
                        if (difficulty != null) {
                            GymData data = e4.getInternalData(difficulty, stage);
                            if (this.match(args[4], "npc")) {
                                this.send(sender, Config.format("prefixNeutral").get() + e4.getQualifiedName() +
                                        ChatFormatting.GRAY + " (" + args[2].toUpperCase() + ") - " +
                                        difficulty.getFormattedName() + ChatFormatting.GRAY + " " + Config.format("npcRewards"));
                                for (RewardCommand rc : data.getPlayerWinCommandsNPC()) {
                                    this.send(sender, rc.getDescriptor().prepend(ChatFormatting.GRAY));
                                }
                            } else if (this.match(args[4], "player")) {
                                this.send(sender, Config.format("prefixNeutral").get() + e4.getQualifiedName() +
                                        ChatFormatting.GRAY + " - " + difficulty.getFormattedName() +
                                        ChatFormatting.GRAY + " " + Config.format("playerRewards"));
                                for (RewardCommand rc : data.getPlayerWinCommandsPlayer()) {
                                    this.send(sender, rc.getDescriptor().prepend(ChatFormatting.GRAY));
                                }
                            }
                        } else {
                            this.send(sender, Config.negative("invalidDifficulty", args[3]));
                        }
                    } else {
                        this.send(sender, Config.negative("invalidStage", args[2]));
                    }
                } else {
                    this.send(sender, Config.negative("e4DoesntExist", args[1]));
                }
            }
            else {
                this.send(sender, invalid);
            }
        }
        else if (args.length == 6) {
            if (this.match(args[0], "addtogymteam") || this.match(args[0], "setgymteam")) {
                if (isAdmin) {
                    Gym gym = Gyms.getGym(args[1]);
                    if (gym != null) {
                        Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                        if (difficulty != null) {
                            GymData data = gym.getData(difficulty);
                            if (data != null) {
                                de.waterdu.aquagyms.gym.structures.data.Player p = data.getLeaderPlayerObject(args[3]);
                                if (p != null) {
                                    boolean locked = args[4].equalsIgnoreCase("true");
                                    if (args[5].matches("https:\\/\\/.+\\/raw")) {
                                        Team team = data.getTeam();
                                        team.setPokepaste(args[5]);
                                        team.parsePokepaste(this.match(args[0], "setgymteam"));
                                        team.setLocked(locked);
                                        p.setTeam(team);
                                        data.getTeam().setLocked(true);
                                        AquaGyms.CONFIG.save(gym);
                                        this.send(sender, Config.positive("setTeamSpecific", args[3]));
                                    } else {
                                        this.send(sender, Config.negative("invalidUrl", args[5]));
                                    }
                                } else {
                                    this.send(sender, Config.negative("notGymLeader", args[4], data.getParent().getName()));
                                }
                            } else {
                                this.send(sender, Config.negative("invalidDifficulty2", args[2]));
                            }
                        } else {
                            this.send(sender, Config.negative("invalidDifficulty", args[2]));
                        }
                    } else {
                        this.send(sender, Config.negative("gymDoesntExist",  args[1]));
                    }
                } else {
                    this.send(sender, noPerms);
                }
            } else {
                this.send(sender, invalid);
            }
        }
        else if (args.length == 0) {
            if (isPlayer) {
                GymData activeQueue = AquaGyms.QUEUE.getActiveQueue(player);
                Challenge activeChallenge = AquaGyms.QUEUE.getActiveChallenge(player);
                if (activeQueue != null || activeChallenge != null) {
                    AtlantisUI.open(player, new InQueueUI(activeQueue, activeChallenge));
                } else if (gp.hasActiveE4Challenge()) {
                    AtlantisUI.open(player, new EliteFourUI(player));
                } else {
                    if (AquaGyms.CONFIG.all(Gym.class).size() == 0 || Config.settings().isSkipToEliteFours()) {
                        Category category = Config.settings().getOnlyCategory(true);
                        if (category != null) {
                            AtlantisUI.open(player, new EliteFoursUI(category, PlayerReference.get(player)));
                        } else {
                            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.E4));
                        }
                    } else if (AquaGyms.CONFIG.all(EliteFour.class).size() == 0 || Config.settings().isSkipToGyms()) {
                        Category category = Config.settings().getOnlyCategory(false);
                        if (category != null) {
                            AtlantisUI.open(player, new GymsUI(category, PlayerReference.get(player)));
                        } else {
                            AtlantisUI.open(player, new CategoriesUI(CategoriesUI.Mode.GYM));
                        }
                    } else {
                        AtlantisUI.open(player, new GymOrE4UI());
                    }
                }
            } else {
                this.send(sender, notPlayer);
            }
        } else {
            this.send(sender, invalid);
        }
    }

    @Override
    public List<String> suggestions(CommandContext<CommandSourceStack> context, String... args) {
        CommandSourceStack sender = context.getSource();
        MinecraftServer server = ServerUtils.server();

        boolean isAdmin = Command.isAdmin(sender, args);
        boolean isPlayer = sender.getEntity() instanceof ServerPlayer;
        ServerPlayer player = isPlayer ? (ServerPlayer)sender.getEntity() : null;
        Player gp = isPlayer ? AquaGyms.CONFIG.get(Player.class, player.getUUID()).getNow(null) : null;

        List<String> possibleArgs = Lists.newArrayList();
        switch (args.length) {
            case 1:
                if (isAdmin) {
                    possibleArgs.add("reload");
                    possibleArgs.add("clauses");
                    possibleArgs.add("editor");
                    possibleArgs.add("removee4leader");
                    possibleArgs.add("adde4leader");
                    possibleArgs.add("removegymleader");
                    possibleArgs.add("addgymleader");
                    possibleArgs.add("import");
                    possibleArgs.add("removecooldowns");
                    possibleArgs.add("convert");
                    possibleArgs.add("setgymteam");
                    possibleArgs.add("addtogymteam");
                    possibleArgs.add("removeallleaderships");
                    possibleArgs.add("sete4position");
                    possibleArgs.add("listforms");
                }
                possibleArgs.add("badges");
                possibleArgs.add("about");
                if (isPlayer) {
                    possibleArgs.add("viewteam");
                    possibleArgs.add("viewrewards");
                    if (gp.hasRole()) {
                        possibleArgs.add("manage");
                        possibleArgs.add("challenge");
                        possibleArgs.add("chal");
                        possibleArgs.add("givegymbadge");
                        possibleArgs.add("takegymbadge");
                        possibleArgs.add("give");
                        possibleArgs.add("take");
                        possibleArgs.add("queue");
                        possibleArgs.add("disqualify");
                    }
                }
                break;
            case 2:
                if (isAdmin) {
                    if (this.match(args[0], "removegymleader") || this.match(args[0], "addgymleader") ||
                            this.match(args[0], "addtogymteam") || this.match(args[0], "setgymteam")) {
                        Gyms.getListOfGymNames().forEach(text -> possibleArgs.add(text.get()));
                    } else if (this.match(args[0], "removee4leader") || this.match(args[0], "adde4leader")) {
                        Gyms.getListOfE4Names().forEach(text -> possibleArgs.add(text.get()));
                    } else if (this.match(args[0], "removecooldowns") || this.match(args[0], "badges") ||
                            this.match(args[0], "removeallleaderships")) {
                        possibleArgs.addAll(Lists.newArrayList(server.getPlayerNames()));
                    } else if (this.match(args[0], "sete4position")) {
                        possibleArgs.add("0");
                        possibleArgs.add("1");
                        possibleArgs.add("2");
                        possibleArgs.add("3");
                    } else if (this.match(args[0], "listforms")) {
                        for (var species : Mods.pokemon().allSpecies()) {
                            possibleArgs.add(species.name());
                        }
                    }
                }
                if (isPlayer) {
                    if (this.match(args[0], "viewteam") || this.match(args[0], "viewrewards")) {
                        Gyms.getListOfGymNames().forEach(text -> possibleArgs.add(text.get()));
                        Gyms.getListOfE4Names().forEach(text -> possibleArgs.add(text.get()));
                    }
                    if (gp.hasRole()) {
                        if (this.match(args[0], "givegymbadge") || this.match(args[0], "takegymbadge") ||
                                this.match(args[0], "give") || this.match(args[0], "take")) {
                            possibleArgs.addAll(Lists.newArrayList(server.getPlayerNames()));
                        }
                    }
                }
                break;
            case 3:
                if (isAdmin) {
                    if (this.match(args[0], "addgymleader") || this.match(args[0], "removegymleader") ||
                            this.match(args[0], "addtogymteam") || this.match(args[0], "setgymteam")) {
                        Config.settings().getListOfDifficultyNames().forEach(text -> possibleArgs.add(text.get()));
                    } else if (this.match(args[0], "adde4leader") || this.match(args[0], "removee4leader")) {
                        possibleArgs.add("1");
                        possibleArgs.add("2");
                        possibleArgs.add("3");
                        possibleArgs.add("4");
                        possibleArgs.add("C");
                    }
                }
                if (isPlayer) {
                    if (this.match(args[0], "viewteam") || this.match(args[0], "viewrewards")) {
                        Gym gym = Gyms.getGym(args[1]);
                        if (gym != null) {
                            Config.settings().getListOfDifficultyNames().forEach(text -> possibleArgs.add(text.get()));
                        } else {
                            EliteFour e4 = Gyms.getEliteFour(args[1]);
                            if (e4 != null) {
                                possibleArgs.add("1");
                                possibleArgs.add("2");
                                possibleArgs.add("3");
                                possibleArgs.add("4");
                                possibleArgs.add("C");
                            }
                        }
                    }
                }
                break;
            case 4:
                if (isAdmin) {
                    if (this.match(args[0], "addgymleader") || this.match(args[0], "removegymleader") ||
                            this.match(args[0], "addtogymteam") || this.match(args[0], "setgymteam")) {
                        possibleArgs.addAll(Lists.newArrayList(server.getPlayerNames()));
                    } else if (this.match(args[0], "adde4leader") || this.match(args[0], "removee4leader")) {
                        Config.settings().getListOfE4DifficultyNames().forEach(text -> possibleArgs.add(text.get()));
                    }
                }
                if (isPlayer) {
                    if (this.match(args[0], "viewteam")) {
                        Gym gym = Gyms.getGym(args[1]);
                        if (gym != null) {
                            Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                            if (difficulty != null) {
                                if (gym.hasNPCLeaders()) {
                                    possibleArgs.add("npc");
                                }
                                possibleArgs.addAll(gym.getData(difficulty).getStringListOfLeaderNames());
                            }
                        } else {
                            EliteFour e4 = Gyms.getEliteFour(args[1]);
                            if (e4 != null) {
                                Config.settings().getListOfE4DifficultyNames().forEach(text -> possibleArgs.add(text.get()));
                            }
                        }
                    }
                    if (this.match(args[0], "viewrewards")) {
                        Gym gym = Gyms.getGym(args[1]);
                        if (gym != null) {
                            Difficulty difficulty = Config.settings().getGymDifficulty(args[2]);
                            if (difficulty != null) {
                                possibleArgs.add("player");
                                possibleArgs.add("npc");
                            }
                        } else {
                            EliteFour e4 = Gyms.getEliteFour(args[1]);
                            if (e4 != null) {
                                Config.settings().getListOfE4DifficultyNames().forEach(text -> possibleArgs.add(text.get()));
                            }
                        }
                    }
                }
                break;
            case 5:
                if (isAdmin) {
                    if (this.match(args[0], "adde4leader") || this.match(args[0], "removee4leader")) {
                        possibleArgs.addAll(Lists.newArrayList(server.getPlayerNames()));
                    } else if (this.match(args[0], "addtogymteam") || this.match(args[0], "setgymteam")) {
                        possibleArgs.add("true");
                        possibleArgs.add("false");
                    }
                }
                if (isPlayer) {
                    if (this.match(args[0], "viewteam")) {
                        EliteFour e4 = Gyms.getEliteFour(args[1]);
                        if (e4 != null) {
                            Difficulty difficulty = Config.settings().getE4Difficulty(args[3]);
                            if (difficulty != null) {
                                int ordinal = -1;
                                if (this.match(args[2], "1")) {
                                    ordinal = 0;
                                }
                                if (this.match(args[2], "2")) {
                                    ordinal = 1;
                                }
                                if (this.match(args[2], "3")) {
                                    ordinal = 2;
                                }
                                if (this.match(args[2], "4")) {
                                    ordinal = 3;
                                }
                                if (this.match(args[2], "C")) {
                                    ordinal = 4;
                                }
                                if (ordinal != -1) {
                                    if (e4.hasNPCLeaders()) {
                                        possibleArgs.add("npc");
                                    }
                                    possibleArgs.addAll(e4.getInternalData(difficulty, ordinal).getStringListOfLeaderNames());
                                }
                            }
                        }
                    }
                    if (this.match(args[0], "viewrewards")) {
                        EliteFour e4 = Gyms.getEliteFour(args[1]);
                        if (e4 != null) {
                            Difficulty difficulty = Config.settings().getE4Difficulty(args[3]);
                            if (difficulty != null) {
                                int ordinal = -1;
                                if (this.match(args[2], "1")) {
                                    ordinal = 0;
                                }
                                if (this.match(args[2], "2")) {
                                    ordinal = 1;
                                }
                                if (this.match(args[2], "3")) {
                                    ordinal = 2;
                                }
                                if (this.match(args[2], "4")) {
                                    ordinal = 3;
                                }
                                if (this.match(args[2], "C")) {
                                    ordinal = 4;
                                }
                                if (ordinal != -1) {
                                    possibleArgs.add("npc");
                                    possibleArgs.add("player");
                                }
                            }
                        }
                    }
                }
                break;
        }
        return possibleArgs;
    }

    @Override
    public List<String> aliases() {
        String value = Command.settings().aliases;
        String[] values = value.split(",");
        return new ArrayList<>(Lists.newArrayList(values));
    }
}
