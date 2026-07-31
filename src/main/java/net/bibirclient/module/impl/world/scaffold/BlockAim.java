package net.bibirclient.module.impl.world.scaffold;

import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;

public class BlockAim {
    private Vec3 point;
    private BlockPos blockPos;
    private EnumFacing face;

    public BlockAim() {
        point = null;
        blockPos = null;
        face = null;
    }

    public BlockAim(Vec3 point, BlockPos blockPos, EnumFacing face) {
        this.point = point;
        this.blockPos = blockPos;
        this.face = face;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public EnumFacing getFace() {
        return face;
    }

    public Vec3 getPoint() {
        return point;
    }

    public void setBlockPos(BlockPos blockPos) {
        this.blockPos = blockPos;
    }

    public void setFace(EnumFacing face) {
        this.face = face;
    }

    public void setPoint(Vec3 point) {
        this.point = point;
    }
}
