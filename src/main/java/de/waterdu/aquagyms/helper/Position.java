package de.waterdu.aquagyms.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.text.DecimalFormat;

public class Position {

    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;

    public Position() {
        this.x = -100;
        this.y = -100;
        this.z = -100;
        this.yaw = 0F;
        this.pitch = 0F;
    }

    public Position(BlockPos pos, float yaw, float pitch) {
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Position(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Position(ServerPlayer player, boolean snapToGrid) {
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
        this.yaw = player.getYRot();
        this.pitch = player.getXRot();
        if (snapToGrid) {
            this.x = (int)this.x + 0.5;
            this.y = (int)this.y + 0.5;
            this.z = (int)this.z + 0.5;
            this.yaw = (Math.round((double)this.yaw/90F));
            this.pitch = (Math.round((double)this.pitch/90F));
        }
    }

    public Position(Position pos) {
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;
        this.pitch = pos.pitch;
        this.yaw = pos.yaw;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public boolean equals(Position pos) {
        return pos.getX() == this.x && pos.getY() == this.y && pos.getZ() == this.z;
    }

    public BlockPos getBlockPos() {
        return new BlockPos((int) this.x, (int) this.y, (int) this.z);
    }

    public Position add(double x, double y, double z) {
        return new Position(this.x + x, this.y + y, this.z + z, this.yaw, this.pitch);
    }

    private static final DecimalFormat df = new DecimalFormat("#.##");

    public String toString() {
        return "X: " + (int)this.x + " Y: " + (int)this.y + " Z: " + (int)this.z + " Yaw: " + Position.df.format(this.yaw) + " Pitch: " + Position.df.format(this.pitch);
    }

    public void deserialize(String str) {
        String[] split = str.split(" ");
        this.x = Double.parseDouble(split[1]);
        this.y = Double.parseDouble(split[3]);
        this.z = Double.parseDouble(split[5]);
        this.yaw = Float.parseFloat(split[7]);
        this.pitch = Float.parseFloat(split[9]);
    }
}
