package de.waterdu.aquagyms.file;

import com.google.common.collect.Lists;
import com.pixelmonmod.pixelmon.api.pokemon.Pokemon;
import com.pixelmonmod.pixelmon.api.storage.PlayerPartyStorage;
import com.pixelmonmod.pixelmon.api.storage.StorageProxy;
import com.pixelmonmod.pixelmon.quests.exceptions.InvalidQuestArgsException;
import de.waterdu.aquagyms.AquaGyms;
import de.waterdu.aquagyms.api.AddBadgeEvent;
import de.waterdu.aquagyms.api.AddLeaderEvent;
import de.waterdu.aquagyms.api.OpenCloseGymEvent;
import de.waterdu.aquagyms.api.RemoveBadgeEvent;
import de.waterdu.aquagyms.api.RemoveLeaderEvent;
import de.waterdu.aquagyms.api.quests.BecomeLeaderObjective;
import de.waterdu.aquagyms.api.quests.HasBadgesObjective;
import de.waterdu.aquagyms.gym.EliteFour;
import de.waterdu.aquagyms.gym.Gym;
import de.waterdu.aquagyms.gym.rewards.Badge;
import de.waterdu.aquagyms.gym.structures.NPCGym;
import de.waterdu.aquagyms.gym.structures.data.Difficulty;
import de.waterdu.aquagyms.gym.structures.data.GymData;
import de.waterdu.aquagyms.gym.structures.data.GymDataChampion;
import de.waterdu.aquagyms.gym.structures.data.GymDataE4;
import de.waterdu.aquagyms.gym.structures.pokemon.Team;
import de.waterdu.aquagyms.helper.ChatFormatting;
import de.waterdu.aquagyms.helper.Config;
import de.waterdu.aquagyms.helper.Gyms;
import de.waterdu.aquagyms.helper.LevelHelper;
import de.waterdu.aquagyms.helper.PlayerHelper;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.aquagyms.helper.TextHelper;
import de.waterdu.atlantis.file.DatabaseEncoders;
import de.waterdu.atlantis.file.DatabaseSerializable;
import de.waterdu.atlantis.file.auto.AtlantisConfig;
import de.waterdu.atlantis.file.datatypes.PlayerData;
import de.waterdu.atlantis.util.entity.PermissionUtils;
import de.waterdu.atlantis.util.level.LazyLevel;
import de.waterdu.atlantis.util.text.MessageUtils;
import de.waterdu.atlantis.util.text.Text;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.minecraft.Util;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AtlantisConfig(modID = AquaGyms.MODID, path = "players", storageProviderClass = Settings.class, storageProviderMethod = "getPlayerStorage")
public class Player implements PlayerData {

    @DatabaseSerializable(type = DatabaseEncoders.Defaults.INT, encoder = DatabaseEncoders.Defaults.INT, autoIncrement = true, primaryKey = true)
    private transient int id;

    @DatabaseSerializable(type = "VARCHAR(36)", encoder = DatabaseEncoders.Defaults.UUID, uniqueKey = true)
    private UUID uuid;
    @DatabaseSerializable(type = "VARCHAR(30)", encoder = DatabaseEncoders.Defaults.STRING, uniqueKey = true)
    private String name;

    @DatabaseSerializable
    private Set<UUID> leaderOf = new HashSet<>();
    @DatabaseSerializable
    private Set<UUID> eliteFourOf = new HashSet<>();
    @DatabaseSerializable(type = "VARCHAR(36)", encoder = DatabaseEncoders.Defaults.UUID)
    private UUID champion = Util.NIL_UUID;
    @DatabaseSerializable(type = DatabaseEncoders.Defaults.BIGINT, encoder = DatabaseEncoders.Defaults.LONG)
    private long championSince = -1;

    @DatabaseSerializable
    private List<String> badgeStrings = Lists.newArrayList();

    @DatabaseSerializable(type = "VARCHAR(36)", encoder = DatabaseEncoders.Defaults.UUID)
    private UUID lastFought = Util.NIL_UUID;

    @DatabaseSerializable(type = "VARCHAR(36)", encoder = DatabaseEncoders.Defaults.UUID)
    private UUID activeE4Challenge = Util.NIL_UUID;
    @DatabaseSerializable(type = DatabaseEncoders.Defaults.INTEGER, encoder = DatabaseEncoders.Defaults.INTEGER)
    private int activeE4Position = 0;
    @DatabaseSerializable(type = "VARCHAR(36)", encoder = DatabaseEncoders.Defaults.UUID)
    private UUID activeE4Difficulty = Util.NIL_UUID;

    @DatabaseSerializable
    private Position lastLocation = new Position();
    @DatabaseSerializable(type = "VARCHAR(100)", encoder = DatabaseEncoders.Defaults.STRING)
    private String lastDimension = "minecraft:overworld";

    @DatabaseSerializable
    private Set<UUID> closed = new HashSet<>();

    private transient List<Badge> badges = Lists.newArrayList();

    public Player(ServerPlayer player) {
        this.uuid = player.getUUID();
        this.name = player.getName().getString();
    }

    public void onLogin(ServerPlayer player) {
        if(!this.name.isEmpty()) {
            AquaGyms.CONFIG.getFor(Player.class, this.name).whenComplete((doubleUUID, err) -> {
                UUID toRemove = null;
                if(doubleUUID != null && !this.getUUID().equals(doubleUUID.getUUID())) {
                    for(GymData gd : Gyms.getEverything()) {
                        boolean modified = false;
                        for(de.waterdu.aquagyms.gym.structures.data.Player leader : gd.getLeaders()) {
                            if(leader.getUuid().equals(doubleUUID.getUUID()) || leader.getName().equalsIgnoreCase(doubleUUID.getName())) {
                                leader.setUuid(this.uuid);
                                this.leaderOf.add(gd.getUUID());
                                modified = true;
                            }
                        }
                        if(modified) {
                            gd.getParent().save();
                        }
                    }
                    toRemove = doubleUUID.getUUID();
                }
                if(toRemove != null) {
                    AquaGyms.CONFIG.remove(Player.class, toRemove);
                }
            });
        }

        this.setNameAndUpdate(player.getName().getString());

        List<GymData> leaderOf = this.getLeaderOf();
        for(GymData gd : leaderOf) {
            gd.getLeaderPlayerObject(this).onLogin(this);
        }

        if(!leaderOf.isEmpty()) {
            Text message;
            if(leaderOf.size() == 1) {
                message = Config.format("leaderJoin", player.getName(), leaderOf.get(0).getGym().getQualifiedName());
            } else {
                message = Config.format("leaderJoinMultiple", player.getName());
            }
            if(!message.isEmpty()) {
                MessageUtils.sendToAll(message);
            }
        }

        for(GymData gd : this.getEliteFourOf()) {
            gd.getLeaderPlayerObject(this).onLogin(this);
        }

        if(this.isChampion()) {
            GymData champ = this.getChampion();
            if(champ == null || champ.getLeaderPlayerObject(this) == null) {
                this.setChampion(null, false);
            } else {
                champ.getLeaderPlayerObject(this).onLogin(this);
            }
        }

        PlayerHelper.clearTempTeam(player);

        this.save();
    }

    public void onLogout(ServerPlayer player) {
        this.setNameAndUpdate(player.getName().getString());
        this.save();
    }

    public void parseBadges() {
        this.badges.clear();
        for(Iterator<String> iterator = this.badgeStrings.iterator(); iterator.hasNext();) {
            String badgeString = iterator.next();
            Badge b = new Badge(badgeString);
            if(!b.deserialize()) {
                iterator.remove();
            } else {
                this.badges.add(b);
            }
        }
    }

    public List<GymData> getLeaderOfAll() {
        List<GymData> data = new ArrayList<>(this.getLeaderOf());
        data.addAll(this.getEliteFourOf());
        if(this.isChampion()) {
            GymData d = Gyms.getData(this.champion);
            if(d != null) {
                data.add(d);
            }
        }
        return data;
    }

    public List<GymData> getLeaderOf() {
        List<GymData> data = Lists.newArrayList();
        for(UUID uuid : this.leaderOf) {
            GymData d = Gyms.getData(uuid);
            if(d != null && d.isLeader(this)) {
                data.add(d);
            }
        }
        return data;
    }

    public boolean isLeader() {
        return !this.leaderOf.isEmpty();
    }

    public List<GymData> getEliteFourOf() {
        List<GymData> data = Lists.newArrayList();
        for(UUID uuid : this.eliteFourOf) {
            GymData d = Gyms.getData(uuid);
            if(d != null && d.isLeader(this)) {
                data.add(d);
            }
        }
        return data;
    }

    public boolean isEliteFour() {
        return !this.eliteFourOf.isEmpty();
    }

    public boolean isChampion() {
        return this.champion != null;
    }

    public boolean hasRole() {
        return this.isLeader() || this.isEliteFour() || this.isChampion() || PermissionUtils.hasPermission(this.getPlayerEntity(), "aquagyms.admin");
    }

    public boolean hasRoleNotAdmin() {
        return this.isLeader() || this.isEliteFour() || this.isChampion();
    }

    public List<Badge> getBadges() {
        this.parseBadges();
        return this.badges;
    }

    public boolean isLeaderOf(GymData data) {
        return this.leaderOf.contains(data.getUUID());
    }

    public boolean isOpen(GymData data) {
        return !this.closed.contains(data.getUUID()) && PlayerHelper.isPlayerOnline(this.uuid);
    }

    public void setOpen(GymData data, boolean open, boolean messages) {
        ServerPlayer player = this.getPlayerEntity();
        if(player == null) {
            return;
        }
        if(this.isOpen(data) == open) {
            return;
        }
        if(this.isLeader()) {
            if(this.closed.contains(data.getUUID())) {
                this.closed.remove(data.getUUID());
            } else {
                this.closed.add(data.getUUID());
            }
            if(Config.settings().isAnnounceGymOpenClose() && messages) {
                if(this.isOpen(data)) {
                    MessageUtils.sendToAll(Config.neutral("openGyms",
                            player.getName(), data.getVenueName(), data.getParent().getQualifiedName(), data.getDifficulty().getFormattedName()));
                } else {
                    MessageUtils.sendToAll(Config.neutral("closeGyms",
                            player.getName(), data.getVenueName(), data.getParent().getQualifiedName(), data.getDifficulty().getFormattedName()));
                }
            }
            AquaGyms.EVENT_BUS.post(new OpenCloseGymEvent(player, this));
        }
    }

    public void toggleOpen(GymData data, boolean messages) {
        this.setOpen(data, !this.isOpen(data), messages);
    }

    public void setLastFought(GymData data) {
        this.lastFought = data.getUUID();
        this.save();
    }

    public GymData getLastFought() {
        return Gyms.getData(this.lastFought);
    }

    public void addLeadership(GymData data) {
        this.addLeadership(data, true);
    }

    public void addLeadership(GymData data, boolean messages) {
        if(!this.leaderOf.contains(data.getUUID())) {
            if (messages) {
                this.send(Config.neutral("promotedLeader1", data.getParent().getName()));
                this.send(Config.neutral("promotedLeader2"));
            }
            this.leaderOf.add(data.getUUID());

            ServerPlayer player = this.getPlayerEntity();
            if(player != null) {
                PlayerPartyStorage pps = StorageProxy.getParty(player);
                try {
                    pps.getQuestData().receive(BecomeLeaderObjective.IDENTIFIER, data.getUUID());
                } catch (InvalidQuestArgsException ignored) {}
            }

            this.save();
            AquaGyms.EVENT_BUS.post(new AddLeaderEvent(this, data));
        }
    }

    public void removeLeadership(GymData data) {
        if(this.leaderOf.removeIf(gym -> gym.equals(data.getUUID()))) {
            this.send(Config.neutral("demotedGymMessage", data.getParent().getName()));
            this.save();
            AquaGyms.EVENT_BUS.post(new RemoveLeaderEvent(this, data));
        }
    }

    public boolean isEliteFourOf(GymData data) {
        return this.eliteFourOf.contains(data.getUUID());
    }

    public void addEliteFour(GymData data) {
        this.addEliteFour(data, true);
    }

    public void addEliteFour(GymData data, boolean messages) {
        if(messages) {
            this.send(Config.neutral("promotedE4Leader", data.getParent().getName()));
            this.send(Config.neutral("promotedLeader2"));
        }
        this.eliteFourOf.add(data.getUUID());
        this.save();
        AquaGyms.EVENT_BUS.post(new AddLeaderEvent(this, data));
    }

    public void removeEliteFour(GymData data) {
        if(this.eliteFourOf.removeIf(gym -> gym.equals(data.getUUID()))) {
            this.send(Config.neutral("demotedE4Message", data.getParent().getName()));
            this.save();
            AquaGyms.EVENT_BUS.post(new RemoveLeaderEvent(this, data));
        }
    }

    public void setChampion(GymData champion) {
        this.setChampion(champion, true);
    }

    public void setChampion(GymData champion, boolean messages) {
        GymData data = Gyms.getData(this.champion);
        if (champion != null) {
            if (this.champion != null) {
                if(data != null) {
                    data.removeLeader(this);
                    if(messages) {
                        this.send(Config.neutral("demotedChampMessage", data.getParent().getName()));
                    }
                }
            }
            champion.setTeam(new Team(StorageProxy.getParty(this.getPlayerEntity()).getAll(), champion.getTeam().isLocked()));
            if(messages) {
                this.send(Config.neutral("promotedChampLeader", champion.getParent().getName()));
                this.send(Config.neutral("promotedLeader2"));
            }
        } else {
            if (this.champion != null) {
                if(messages) {
                    this.send(Config.neutral("demotedChampMessage", data.getParent().getName()));
                }
            }
        }
        this.champion = champion != null ? champion.getUUID() : null;
        this.championSince = champion != null ? System.currentTimeMillis() : -1;
        this.save();
        if(this.champion != null) {
            AquaGyms.EVENT_BUS.post(new AddLeaderEvent(this, champion));
        } else {
            AquaGyms.EVENT_BUS.post(new RemoveLeaderEvent(this, champion));
        }
    }

    public GymData getChampion() {
        return Gyms.getData(this.champion);
    }

    public boolean hasBadge(GymData data, boolean strict) {
        if(!strict && data.canRebattle()) {
            return false;
        }
        for(Iterator<String> iterator = this.badgeStrings.iterator(); iterator.hasNext();) {
            String badgeString = iterator.next();
            Badge badge = new Badge(badgeString);
            if(!badge.deserialize()) {
                iterator.remove();
                this.save();
                continue;
            }

            if(badge.getGymData() != null) {
                if (badge.getGymData().equals(data)) {
                    return true;
                }
            } else {
                iterator.remove();
                this.save();
            }
        }
        return false;
    }

    public boolean removeBadge(GymData data) {
        if(!AquaGyms.EVENT_BUS.post(new RemoveBadgeEvent(this, data))) {
            boolean result = this.badgeStrings.removeIf(badgeString -> {
                Badge badge = new Badge(badgeString);
                badge.deserialize();
                return badge.equals(data);
            });
            this.parseBadges();
            if (result) {
                this.send(Config.negative("badgeRemoved", data.getBadgeName(), data.getParent().getQualifiedName()));
                this.save();
            }
            return result;
        }
        return false;
    }

    public boolean addBadge(GymData data, String grantor) {
        if(this.hasBadge(data, true)) {
            this.send(Config.neutral("badgeAddedDuplicate", data.getBadgeName(), data.getParent().getQualifiedName()));
            return false;
        }
        AddBadgeEvent event = new AddBadgeEvent(this.getPlayerEntity(), this, data, grantor);
        if(!AquaGyms.EVENT_BUS.post(event)) {
            this.send(Config.neutral("badgeAdded", data.getBadgeName(), data.getParent().getQualifiedName()));
            ServerPlayer player = this.getPlayerEntity();
            PlayerPartyStorage pps = null;
            String team = "?";
            if(player != null) {
                pps = StorageProxy.getParty(player);
                StringBuilder builder = new StringBuilder();
                for(Pokemon pokemon : pps.getAll()) {
                    if(builder.length() != 0) {
                        builder.append(ChatFormatting.RESET).append(ChatFormatting.GRAY).append(" - ");
                    }
                    if(pokemon != null && !pokemon.isEgg()) {
                        builder.append(ChatFormatting.WHITE).append(pokemon.getSpecies().getLocalizedName());
                    }
                }
                team = builder.toString();
            }
            Badge badge = new Badge(data, event.getGrantor(), team);
            this.badges.add(badge);
            this.badgeStrings.add(badge.serialize());

            if(player != null) {
                try {
                    pps.getQuestData().receive(HasBadgesObjective.IDENTIFIER, this);
                } catch (InvalidQuestArgsException ignored) {}
            }

            this.save();
            return true;
        }
        return false;
    }

    public Badge getBadge(int index) {
        String badgeString = this.badgeStrings.get(index);
        Badge badge = new Badge(badgeString);
        badge.deserialize();
        return badge;
    }

    public boolean hasActiveE4Challenge() {
        return this.activeE4Challenge != null && !this.activeE4Challenge.equals(Util.NIL_UUID);
    }

    public EliteFour getActiveE4Challenge() {
        return AquaGyms.CONFIG.getFor(EliteFour.class, this.activeE4Challenge).getNow(null);
    }

    public void setActiveE4Challenge(EliteFour eliteFour, Difficulty difficulty) {
        this.send(Config.neutral("e4ChallengeBegin", eliteFour.getQualifiedName()));
        this.send(Config.neutral(eliteFour.hasPermanentNPCs() ? "e4ChallengeBeginB2" : "e4ChallengeBeginB1"));
        this.activeE4Challenge = eliteFour.getUUID();
        this.activeE4Position = 0;
        this.activeE4Difficulty = difficulty.getUuid();
        this.save();
    }

    public boolean onWinE4Battle(String grantor) {
        boolean addedBadge;
        GymData data = this.getCurrentE4Stage();
        if(this.activeE4Position == 4) {
            this.activeE4Challenge = Util.NIL_UUID;
            this.activeE4Position = 0;
            this.activeE4Difficulty = Util.NIL_UUID;
            addedBadge = this.addBadge(data, grantor);
            data.addLeader(this);
            //this.setChampion(data);
        } else {
            addedBadge = this.addBadge(data, grantor);
            this.activeE4Position++;
            if(this.activeE4Position == 4) {
                if(this.getCurrentE4Stage().getLeaders().isEmpty()) {
                    this.onWinE4Battle(grantor);
                }
            } else {
                this.send(Config.neutral(data.getParent().hasPermanentNPCs() ? "e4ChallengeContinueB2" : "e4ChallengeContinueB1"));
            }
        }
        this.save();
        return addedBadge;
    }

    public void onLoseE4Battle() {
        EliteFour eliteFour = this.getActiveE4Challenge();
        if(this.activeE4Position == 0) {
            this.onForfeitE4Battle();
        } else {
            for (int i = 1; i <= this.activeE4Position; i++) {
                int ordinal = this.activeE4Position - i;
                GymDataE4 lowerData = (GymDataE4) eliteFour.getData(this.activeE4Difficulty, ordinal);
                if (eliteFour.getCheckpoints().contains(ordinal) && (this.activeE4Position != 4 ||
                        !Config.settings().isTakeE4BadgesOnLoseToChampionOverride())) {
                    this.activeE4Position = ordinal + 1;
                    this.send(Config.neutral("e4ChallengeCheckpoint", TextHelper.getCounter(this.activeE4Position + 1)));
                    break;
                } else {
                    if(Config.settings().isTakeE4BadgesOnLose() ||
                            (this.activeE4Position == 4 && Config.settings().isTakeE4BadgesOnLoseToChampionOverride())) {
                        this.removeBadge(lowerData.getData());
                    }
                    if (ordinal == 0) {
                        this.onForfeitE4Battle();
                    }
                }
            }
        }
        this.save();
    }

    public void onForfeitE4Battle() {
        this.send(Config.negative("e4ChallengeDefeat", this.getActiveE4Challenge().getQualifiedName()));
        this.activeE4Challenge = Util.NIL_UUID;
        this.activeE4Position = 0;
        this.activeE4Difficulty = Util.NIL_UUID;
        this.save();
    }

    public int getCurrentE4StageValue() {
        return this.activeE4Position;
    }

    public GymData getCurrentE4Stage() {
        if(this.activeE4Challenge == null || this.activeE4Challenge.equals(Util.NIL_UUID)) {
            return null;
        }
        NPCGym gym = this.getActiveE4Challenge().getData(this.activeE4Difficulty, this.activeE4Position);
        if(gym == null || gym instanceof Gym) {
            this.activeE4Challenge = Util.NIL_UUID;
            return null;
        }
        if(gym instanceof GymDataE4) {
            return ((GymDataE4) gym).getData();
        }
        return ((GymDataChampion) gym).getData();
    }

    public void setLastLocation() {
        this.getReference().entity().ifPresent(player -> {
            this.lastLocation = new Position(player.blockPosition(), player.getYRot(), player.getXRot());
            this.lastDimension = player.serverLevel().dimension().location().toString();
            this.save();
        });
    }

    public void teleportToLastLocation(GymData data) {
        if(data.isTeleportBack()) {
            PlayerHelper.teleport(this.getPlayerEntity(), LevelHelper.getWorldOrOverworld(LazyLevel.of(this.lastDimension)), this.lastLocation);
        }
    }

    public void send(String message) {
        ServerPlayer player = this.getPlayerEntity();
        if(player != null) {
            MessageUtils.send(message, player);
        }
    }

    public void send(Text message) {
        ServerPlayer player = this.getPlayerEntity();
        if(player != null) {
            MessageUtils.send(message, player);
        }
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public UUID getUUID() {
        return this.uuid;
    }

    @Override
    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    @Override
    public String getUniqueName() {
        return this.uuid.toString();
    }

    @Override
    public int hashCode() {
        return this.defaultHashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return this.defaultEquals(obj);
    }

    @Override
    public String toString() {
        return this.defaultToString();
    }
}
