package net.bibirclient.module.impl.world.scaffold;

import net.bibirclient.BibirClient;
import net.bibirclient.util.ChatUtil;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class Clutch {
    private static Vec3 getClosestBlockPoint(Vec3 posFrom, BlockPos block, float aimY) {
        return new Vec3(
                MathHelper.clamp_double(posFrom.xCoord, block.getX(), block.getX() + 1),
                block.getY() + aimY,
                MathHelper.clamp_double(posFrom.zCoord, block.getZ(), block.getZ() + 1)
        );
    }

    public static BlockAim getClosestBlock(BlockPos from, float aimY) {
        Minecraft mc = BibirClient.INSTANCE.getMC();
        BlockAim closest = new BlockAim();
        double closestDistance = 100;
        Vec3 posEyes = mc.thePlayer.getPositionEyes(1);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int y = -2; y <= 0; y++) {
                    BlockPos checkPos = from.add(x, y, z);
                    Block block = mc.theWorld.getBlockState(checkPos).getBlock();
                    Vec3 closestPoint = getClosestBlockPoint(posEyes, checkPos, aimY);
                    double distance = posEyes.distanceTo(closestPoint);
                    if (distance < closestDistance && block != Blocks.air) {
                        closestDistance = distance;
                        closest.setBlockPos(checkPos);
                        closest.setPoint(closestPoint);
                    }
                }
            }
        }
        if (closestDistance > 99) return null;
        return closest;
    }
}
