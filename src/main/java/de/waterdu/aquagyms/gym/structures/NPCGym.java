package de.waterdu.aquagyms.gym.structures;

import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.atlantis.util.level.LocalPosition;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public interface NPCGym {

    LocalPosition leaderPosition();
    LocalPosition challengerPosition();
    ConfigurableLevel dimension();
    List<LocalPosition> spectatorPositions();
    String getID();
    Text name();
    Text getFacilityName();
    Text getQualifiedName();
    boolean isInUse();
    boolean hasPermanentNPCs();
    boolean hasNPCLeaders();
    boolean hasVirtualPokemon();
    ServerPlayer teleportToLeaderPos(ServerPlayer player);
    ServerPlayer teleportToChallengerPos(ServerPlayer player);
    ServerPlayer teleportToSpectatorPos(ServerPlayer player);
    boolean teleportToWarp(ServerPlayer player);
    boolean hasWarp();
    Category getCategoryObject();
    void save();
}
