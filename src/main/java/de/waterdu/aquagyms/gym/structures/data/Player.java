package de.waterdu.aquagyms.gym.structures.data;

import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.gym.rewards.RewardCommand;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.CommandExecutor;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.atlantis.file.AtlantisData;
import de.waterdu.atlantis.file.DatabaseEncoders;
import de.waterdu.atlantis.file.DatabaseSerializable;
import de.waterdu.atlantis.mod.Mods;
import de.waterdu.atlantis.util.server.ServerUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

public class Player {

    @DatabaseSerializable(type = DatabaseEncoders.Defaults.INT, encoder = DatabaseEncoders.Defaults.INT, autoIncrement = true, primaryKey = true)
    private transient int id;

    @DatabaseSerializable(type = "VARCHAR(36)", encoder = DatabaseEncoders.Defaults.UUID, uniqueKey = true)
    private UUID uuid;
    @DatabaseSerializable(type = "VARCHAR(30)", encoder = DatabaseEncoders.Defaults.STRING, uniqueKey = true)
    private String name;
    @DatabaseSerializable
    private Team team;
    @DatabaseSerializable(type = DatabaseEncoders.Defaults.BIGINT, encoder = DatabaseEncoders.Defaults.LONG)
    private long lastLogin;
    @DatabaseSerializable
    private Set<RewardCommand> prizesToGive = new HashSet<>();
    @DatabaseSerializable(type = "VARCHAR(500)", encoder = DatabaseEncoders.Defaults.STRING)
    private String parentID;

    @DatabaseSerializable(type = "bool", encoder = "bool")
    private boolean showStats = true;

    @DatabaseSerializable(type = DatabaseEncoders.Defaults.INT, encoder = DatabaseEncoders.Defaults.INT)
    private int wins = 0;
    @DatabaseSerializable(type = DatabaseEncoders.Defaults.INT, encoder = DatabaseEncoders.Defaults.INT)
    private int losses = 0;
    @DatabaseSerializable(type = DatabaseEncoders.Defaults.INT, encoder = DatabaseEncoders.Defaults.INT)
    private int draws = 0;

    private transient GymData parent = null;

    public Player() {}

    public Player(de.waterdu.aquagyms.file.Player player, GymData data) {
        this.uuid = player.getUUID();
        this.name = player.getName();
        this.team = new Team();
        this.parentID = data.getID();
        this.onLogin(player);
    }

    public boolean showStats() {
        return this.showStats && Config.settings().isShowLeaderStats();
    }

    public GymData getParent() {
        if (this.parent == null) {
            this.parent = Gyms.getData(this.parentID);
        }
        return this.parent;
    }

    public void resetStats() {
        this.wins = 0;
        this.losses = 0;
    }

    public int getMatchCount() {
        return this.wins + this.losses + this.draws;
    }

    public double getWinPercentage() {
        return (double)this.wins / (double)this.getMatchCount();
    }

    public void onWin() {
        this.wins++;
    }

    public void onLose() {
        this.losses++;
    }

    public void onDraw() {
        this.draws++;
    }

    public void onLogin(de.waterdu.aquagyms.file.Player player) {
        this.name = player.getName();
        this.lastLogin = System.currentTimeMillis();
        for (var iterator = this.prizesToGive.iterator(); iterator.hasNext();) {
            var rcw = iterator.next();
            CommandExecutor.run(rcw, false, player, null, null);
            iterator.remove();
        }
    }

    public boolean isOnline() {
        return ServerUtils.player(this.uuid).isPresent();
    }

    public ItemStack getSkull() {
       return AtlantisData.headItem(this.uuid);
    }

    public ServerPlayer getPlayer() {
        var player = ServerUtils.player(this.uuid).orElse(null);
        if (player != null) {
            this.name = player.getName().getString();
        }
        return player;
    }

    public de.waterdu.aquagyms.file.Player getPlayerData() {
        return AquaGyms.CONFIG.get(de.waterdu.aquagyms.file.Player.class, this.uuid).getNow(null);
    }

    public boolean isInBattle() {
        var player = this.getPlayer();
        return player != null && Mods.pokemon().isInBattle(player);
    }

    @SuppressWarnings("cast")
    public boolean equals(Object o) {
        if (o instanceof Player) {
            var compare = (Player)o;
            return this.uuid.equals(compare.uuid);
        } else if (o instanceof ServerPlayer) {
            var compare = (ServerPlayer)o;
            if (this.uuid.equals(compare.getUUID())) {
                this.name = compare.getName().getString();
                return true;
            }
        } else if (o instanceof UUID) {
            var compare = (UUID)o;
            return this.uuid.equals(compare);
        } else if (o instanceof String) {
            var compare = (String)o;
            return this.name.equalsIgnoreCase(compare);
        } else if (o instanceof de.waterdu.aquagyms.file.Player) {
            var compare = (de.waterdu.aquagyms.file.Player)o;
            return this.uuid.equals(compare.getUUID());
        }
        return false;
    }

    public Team getTeam() {
        if (this.getParent().isCopyBaseTeam()) {
            if (this.team == null || this.team.pokemon.isEmpty()) {
                return new Team(this.getParent().team(), this.getParent().team());
            } else {
                return this.team;
            }
        }
        return this.team;
    } 

    public void setTeam(Team team) {
        this.team = team;
    }

    public UUID uuid() {
        return this.uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String name() {
        return this.name;
    }

    public long lastLogin() {
        return this.lastLogin;
    }

    public Set<RewardCommand> prizesToGive() {
        return this.prizesToGive;
    }

    public int wins() {
        return this.wins;
    }

    public int losses() {
        return this.losses;
    }

    public int draws() {
        return this.draws;
    }
}
