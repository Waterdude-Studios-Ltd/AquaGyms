package de.waterdu.aquagyms.gym.structures;

import de.waterdu.aquagyms.gym.structures.data.Category;
import de.waterdu.aquagyms.helper.Position;
import de.waterdu.atlantis.util.level.ConfigurableLevel;
import de.waterdu.atlantis.util.text.Text;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public interface NPCGym {

    Position getLeaderPosition();
    Position getChallengerPosition();
    ConfigurableLevel getDimension();
    List<Position> getSpectatorPositions();
    String getID();
    Text getName();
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
