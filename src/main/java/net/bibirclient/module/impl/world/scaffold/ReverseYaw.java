package net.bibirclient.module.impl.world.scaffold;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.event.impl.PostRotTick;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.moduleSettings.settings.impl.complex.RotationSetting;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.rotUtil.RotationManager;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;
import net.bibirclient.module.impl.world.ScaffoldModule;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import oshi.util.tuples.Pair;

import java.util.Arrays;

public class ReverseYaw extends ScaffoldMode {
    private RotationManager rotManager;
    private RotationBase rot = null;
    private BlockPos blockUnderPlayerPos;
    private BlockAim aim;
    private int blocksPlaced = 0;
    private boolean sneak = false;
    private Pair<Float, Float> prevRot;
    private int sneakTicksLeft = 0;
    private float blockYAim;

    Block[] deniedBlocks = {
            Blocks.air,
            Blocks.lava,
            Blocks.flowing_lava,
            Blocks.water,
            Blocks.flowing_lava,
            Blocks.trapdoor,
            Blocks.oak_door,
            Blocks.spruce_door,
            Blocks.acacia_door,
            Blocks.birch_door,
            Blocks.jungle_door,
            Blocks.acacia_fence_gate,
            Blocks.vine,
            Blocks.anvil,
            Blocks.beacon,
            Blocks.bed
    };

    Item[] deniedItems = {
            Items.bed,
            Items.acacia_door,
            Items.banner,
            Items.birch_door,
            Items.dark_oak_door,
            Items.iron_door,
            Items.jungle_door,
            Items.oak_door,
            Items.spruce_door,
            Items.brewing_stand,
            Items.string,
            Items.skull,
            Items.sign,
            Items.cauldron,
            Item.getItemFromBlock(Blocks.rail),
            Item.getItemFromBlock(Blocks.activator_rail),
            Item.getItemFromBlock(Blocks.beacon),
            Item.getItemFromBlock(Blocks.chest),
            Item.getItemFromBlock(Blocks.ender_chest),
            Item.getItemFromBlock(Blocks.trapped_chest),
            Item.getItemFromBlock(Blocks.tripwire_hook),
            Item.getItemFromBlock(Blocks.sand),
            Item.getItemFromBlock(Blocks.gravel),
            Item.getItemFromBlock(Blocks.anvil),
            Item.getItemFromBlock(Blocks.web)
    };

    public ReverseYaw(ScaffoldModule scaff) {
        super(scaff);
        settings = new CategorySetting("reverse yaw", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("minDist", new FloatSetting("min dist", 0.2f, 0, 0.5f))
                .add("reuseRotation", new BooleanSetting("reuse previous rotation", true))
                .add("swing", new MultiChoiceSetting("swing",
                        new String[] {"client", "server"}, new boolean[] {false, true}))
                .add("rot45", new BooleanSetting("yaw mod 45", false))
                .add("noRot", new BooleanSetting("no rotation", false))
                .add("rotation", new RotationSetting("rotations"))
                .add("randomY", new FloatRangeSetting("random y aim point", 0.5f, 0.5f, 0, 1))
                .add("swapSlotOnPlace", new BooleanSetting("swap slot on place", false))
                .add("sneak", new CategorySetting("sneak", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                        .add("enabled", new BooleanSetting("enabled", false))
                        .add("blocks", new IntRangeSetting("sneak blocks", 0, 0, 0, 10))
                        .add("ticks", new IntRangeSetting("sneak ticks", 1, 3, 0, 10))
                        .add("ground", new MultiChoiceSetting("ground type",
                                new String[] {"ground", "air"}, new boolean[] {true, false}))
                        .add("rotation", new BooleanSetting("force sneak when rotating", true))
                        .getMap()
                ))
                .getMap()
        );
    }

    @Override
    public void enable() {
        super.enable();
        rotManager = scaff.getRotManager();
        blockYAim = ((FloatRangeSetting) settings.get().get("randomY")).getRandomBetween();
    }

    @Override
    public void disable() {
        super.disable();
        if (rot != null) {
            rotManager.removeRot(rot.id);
            rot = null;
        }
        BibirClient.INSTANCE.getHotbar().unsetSlot();
    }

    private MovingObjectPosition doBlockRaycast(float yaw, float pitch) {
        Vec3 posEyes = mc.thePlayer.getPositionEyes(1);
        MovingObjectPosition ray = mc.theWorld
                .getBlockState(aim.getBlockPos())
                .getBlock()
                .collisionRayTrace(
                        mc.theWorld,
                        aim.getBlockPos(),
                        posEyes,
                        posEyes.add(MathUtil.angles2vec(yaw, pitch).mult(mc.playerController.getBlockReachDistance()))
                );
        if (ray == null || ray.typeOfHit == MovingObjectPosition.MovingObjectType.MISS || ray.hitVec == null) return null;
        return ray;
    }

    @Subscribe
    private final Listener<EventTick> onUpdate = new Listener<>((e) -> {
        if (e.getPhase() == EventPhase.PRE && !e.isCancelled()) {
            CategorySetting sneakCat = (CategorySetting) this.settings.get().get("sneak");
            boolean enabled = ((BooleanSetting) sneakCat.get().get("enabled")).getValue();
            if (enabled) {
                sneakTicksLeft--;
                if (sneakTicksLeft < 0) {
                    sneak = false;
                }

                int blocks = ((IntRangeSetting) sneakCat.get().get("blocks")).getRandomBetween();
                MultiChoiceSetting groundType = (MultiChoiceSetting) sneakCat.get().get("ground");
                if (blocksPlaced > blocks && (
                        (groundType.getValue()[0] && mc.thePlayer.onGround) ||
                        (groundType.getValue()[1] && !mc.thePlayer.onGround))
                ) {
                    sneak = true;
                    sneakTicksLeft = ((IntRangeSetting) sneakCat.get().get("ticks")).getRandomBetween();
                    blocksPlaced = 0;
                }
            } else {
                sneak = false;
            }

            boolean swapSlotOnPlace = ((BooleanSetting) settings.get().get("swapSlotOnPlace")).getValue();
            if (!swapSlotOnPlace) {
                boolean canScaffold = selectBlock();
                if (!canScaffold) {
                    BibirClient.INSTANCE.getHotbar().unsetSlot();
                    return;
                }
            }

            blockUnderPlayerPos = getBlockUnderPlayer();
            if (mc.theWorld.getBlockState(blockUnderPlayerPos).getBlock() != Blocks.air) {
                return;
            }

            float yaw = mc.thePlayer.rotationYaw + 180; //reverse yaw
            Vec3 lookDir = MathUtil.angles2vec(yaw, 0); // don't care about the pitch rn
            aim = getLookIntersection(lookDir, blockUnderPlayerPos);

            if (aim == null || aim.getBlockPos().getY() != blockUnderPlayerPos.getY()) {
                aim = Clutch.getClosestBlock(blockUnderPlayerPos, blockYAim);
            }
            if (aim == null) {
                return;
            }
            float minDist = ((FloatSetting) this.settings.get().get("minDist")).getValue();
            float dx = (float) (mc.thePlayer.posX - aim.getPoint().xCoord);
            float dz = (float) (mc.thePlayer.posZ - aim.getPoint().zCoord);
            float dist = (float) Math.sqrt(dx * dx + dz * dz);
            if (dist < minDist && aim.getBlockPos().getY() == blockUnderPlayerPos.getY()) {
                return;
            }

            boolean reuseRot = false;
            boolean allowReuseRot = ((BooleanSetting) this.settings.get().get("reuseRotation")).getValue();
            if (prevRot != null && allowReuseRot) {
                MovingObjectPosition ray = doBlockRaycast(prevRot.getA(), prevRot.getB());
                if (ray != null && ray.getBlockPos().equals(aim.getBlockPos()) && ray.sideHit == aim.getFace()) {
                    reuseRot = true;
                }
            }

            if (!reuseRot) {
                Vec3 point = aim.getPoint();
                Pair<Float, Float> rotAim = MathUtil.vec2angles(new Vec3(
                        mc.thePlayer.posX - point.xCoord,
                        mc.thePlayer.posY + mc.thePlayer.getEyeHeight() - point.yCoord,
                        mc.thePlayer.posZ - point.zCoord
                ));
                float rotyaw = rotAim.getA();
                boolean yawmod45 = ((BooleanSetting) this.settings.get().get("rot45")).getValue();
                if (yawmod45) {
                    rotyaw += 22.5f + 180;
                    rotyaw = (int) (rotyaw / 45) * 45;
                    rotyaw -= 180;
                }
                boolean noRotate = ((BooleanSetting) settings.get().get("noRot")).getValue();
                if (noRotate) {
                    if (aim != null) {
                        MovingObjectPosition ray = doBlockRaycast(rotyaw, rotAim.getB());
                        if (ray == null) return;

                        boolean[] swing = ((MultiChoiceSetting) settings.get().get("swing")).getValue();
                        if (swapSlotOnPlace) selectBlock();
                        if (mc.playerController.onPlayerRightClick(
                                mc.thePlayer,
                                mc.theWorld,
                                BibirClient.INSTANCE.getHotbar().getItem(),
                                ray.getBlockPos(),
                                ray.sideHit,
                                ray.hitVec)
                        ) {
                            if (swing[0]) {
                                ((EntityLivingBase) mc.thePlayer).swingItem();
                            }
                            if (swing[1]) {
                                mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
                            }
                            ItemStack item = BibirClient.INSTANCE.getHotbar().getItem();
                            if (item != null && item.stackSize <= 0) {
                                mc.thePlayer.inventory.setInventorySlotContents(BibirClient.INSTANCE.getHotbar().getSlot(), null);
                            }
                            blocksPlaced++;
                        }
                        if (swapSlotOnPlace) BibirClient.INSTANCE.getHotbar().unsetSlot();
                    }
                } else {
                    rotate(rotyaw, rotAim.getB());
                }
            }
        }
        else if (e.getPhase() == EventPhase.ON) {
            if (sneak && !mc.thePlayer.capabilities.isFlying) {
                mc.thePlayer.movementInput.sneak = true;
            }
        }
    });

    @Subscribe
    private final Listener<PostRotTick> onRotTick = new Listener<>((e) -> {
        if (e.getRotTicked() != this.rot || aim == null) {
            return;
        }

        CategorySetting sneakCat = (CategorySetting) this.settings.get().get("sneak");
        boolean enabled = ((BooleanSetting) sneakCat.get().get("enabled")).getValue();
        boolean forceSneakWhenRot = ((BooleanSetting) sneakCat.get().get("rotation")).getValue();
        if (forceSneakWhenRot && enabled && !rot.isFinished()) {
            sneak = true;
            sneakTicksLeft = ((IntRangeSetting) sneakCat.get().get("ticks")).getRandomBetween();
        }

        float yaw = e.getRotTicked().getCurrentYaw();
        float pitch = e.getRotTicked().getCurrentPitch();
        prevRot = new Pair<>(yaw, pitch);
        MovingObjectPosition ray = doBlockRaycast(yaw, pitch);
        if (ray == null) {
            return;
        }

        boolean swapSlotOnPlace = ((BooleanSetting) settings.get().get("swapSlotOnPlace")).getValue();
        boolean noRotate = ((BooleanSetting) settings.get().get("noRot")).getValue();
        if (!noRotate) {
            if (swapSlotOnPlace) selectBlock();
            if (mc.theWorld.getBlockState(ray.getBlockPos().offset(ray.sideHit)).getBlock() == Blocks.air) {
                if (mc.playerController.onPlayerRightClick(
                        mc.thePlayer,
                        mc.theWorld,
                        BibirClient.INSTANCE.getHotbar().getItem(),
                        ray.getBlockPos(),
                        ray.sideHit,
                        ray.hitVec)
                ) {
                    boolean[] swing = ((MultiChoiceSetting) settings.get().get("swing")).getValue();
                    if (swing[0]) {
                        ((EntityLivingBase) mc.thePlayer).swingItem();
                    }
                    if (swing[1]) {
                        mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
                    }
                    ItemStack item = BibirClient.INSTANCE.getHotbar().getItem();
                    if (item != null && item.stackSize <= 0) {
                        mc.thePlayer.inventory.setInventorySlotContents(BibirClient.INSTANCE.getHotbar().getSlot(), null);
                    }
                    blocksPlaced++;
                }
            }
            if (swapSlotOnPlace) BibirClient.INSTANCE.getHotbar().unsetSlot();
        }
    });

    private BlockPos getBlockUnderPlayer() {
        return new BlockPos(
                (int) (mc.thePlayer.posX - (mc.thePlayer.posX < 0 ? 1 : 0)),
                (int) (mc.thePlayer.posY - 1),
                (int) (mc.thePlayer.posZ - (mc.thePlayer.posZ < 0 ? 1 : 0))
        );
    }

    private boolean isAllowedBlock(Block block) {
        boolean isAllowed = true;
        for (Block deniedBlock : deniedBlocks) {
            if (deniedBlock == block) {
                isAllowed = false;
                break;
            }
        }
        return isAllowed;
    }

    private boolean canBridgeWithItem(Item item) {
        return Arrays.stream(deniedItems).noneMatch(deniedItem -> item == deniedItem);
    }

    private boolean selectBlock() {
        ItemStack heldItemStack = BibirClient.INSTANCE.getHotbar().getItem();
        if (heldItemStack != null) {
            Item heldItem = heldItemStack.getItem();
            if (heldItem instanceof ItemBlock) {
                if (canBridgeWithItem(heldItem)) {
                    return true;
                }
            }
        }

        for (int i = 0; i < 9; i++) {
            ItemStack itemInSlot = mc.thePlayer.inventory.getStackInSlot(i);

            if (itemInSlot != null) {
                Item item = itemInSlot.getItem();
                if (item instanceof ItemBlock) {
                    if (canBridgeWithItem(item)) {
                        BibirClient.INSTANCE.getHotbar().setSlot(i);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private BlockPos getBlockInCol(BlockPos blockPos) {
        Block block = mc.theWorld.getBlockState(blockPos).getBlock();
        if (!isAllowedBlock(block) || !block.isFullBlock()) {
            blockPos = blockPos.down();
            block = mc.theWorld.getBlockState(blockPos).getBlock();
            if (!isAllowedBlock(block) || !block.isFullBlock()) {
                return null;
            } else {
                return blockPos;
            }
        }
        else {
            return blockPos;
        }
    }

    private BlockAim getLookIntersection(Vec3 lookDir, BlockPos blockUnderPlayer) {
        float dx = (float) lookDir.xCoord * 3;
        float dz = (float) lookDir.zCoord * 3;
        float x = (float) mc.thePlayer.posX;
        float z = (float) mc.thePlayer.posZ;
        int blockX = blockUnderPlayer.getX();
        int blockZ = blockUnderPlayer.getZ();

        // 4 blocks around player
        MathUtil.Intersection is0 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ, blockX + 1, blockZ);
        MathUtil.Intersection is1 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ, blockX, blockZ + 1);
        MathUtil.Intersection is2 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ + 1, blockX + 1, blockZ + 1);
        MathUtil.Intersection is3 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX + 1, blockZ, blockX + 1, blockZ + 1);

        //diagonal
        MathUtil.Intersection is4 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ, blockX - 1, blockZ);
        MathUtil.Intersection is5 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ, blockX, blockZ - 1);
        MathUtil.Intersection is6 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX + 1, blockZ, blockX + 2, blockZ);
        MathUtil.Intersection is7 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX + 1, blockZ, blockX + 1, blockZ - 1);
        MathUtil.Intersection is8 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ + 1, blockX, blockZ + 2);
        MathUtil.Intersection is9 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX, blockZ + 1, blockX - 1, blockZ + 1);
        MathUtil.Intersection is10 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX + 1, blockZ + 1, blockX + 2, blockZ + 1);
        MathUtil.Intersection is11 = MathUtil.Intersection.fromLines(x, z, x + dx, z + dz, blockX + 1, blockZ + 1, blockX + 1, blockZ + 2);

        BlockPos blockPos;
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.NORTH));
        if (is0.doIntersect() && blockPos != null) {
            // z--
            return new BlockAim(new Vec3(is0.getPointX(), blockPos.getY() + blockYAim, is0.getPointY()), blockPos, EnumFacing.SOUTH);
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.WEST));
        if (is1.doIntersect() && blockPos != null) {
            // x--
            return new BlockAim(new Vec3(is1.getPointX(), blockPos.getY() + blockYAim, is1.getPointY()), blockPos, EnumFacing.EAST);
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.SOUTH));
        if (is2.doIntersect() && blockPos != null) {
            // z++
            return new BlockAim(new Vec3(is2.getPointX(), blockPos.getY() + blockYAim, is2.getPointY()), blockPos, EnumFacing.NORTH);
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.EAST));
        if (is3.doIntersect() && blockPos != null) {
            // x ++
            return new BlockAim(new Vec3(is3.getPointX(), blockPos.getY() + blockYAim, is3.getPointY()), blockPos, EnumFacing.WEST);
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.NORTH).offset(EnumFacing.WEST));
        if ((is4.doIntersect() || is5.doIntersect()) && blockPos != null) {
            // x--, z--
            if (is4.doIntersect()) {
                return new BlockAim(new Vec3(is4.getPointX(), blockPos.getY() + blockYAim, is4.getPointY()), blockPos, EnumFacing.SOUTH);
            }
            if (is5.doIntersect()) {
                return new BlockAim(new Vec3(is5.getPointX(), blockPos.getY() + blockYAim, is5.getPointY()), blockPos, EnumFacing.EAST);
            }
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.NORTH).offset(EnumFacing.EAST));
        if ((is6.doIntersect() || is7.doIntersect()) && blockPos != null) {
            // x++, z--
            if (is6.doIntersect()) {
                return new BlockAim(new Vec3(is6.getPointX(), blockPos.getY() + blockYAim, is6.getPointY()), blockPos, EnumFacing.SOUTH);
            }
            if (is7.doIntersect()) {
                return new BlockAim(new Vec3(is7.getPointX(), blockPos.getY() + blockYAim, is7.getPointY()), blockPos, EnumFacing.WEST);
            }
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.SOUTH).offset(EnumFacing.WEST));
        if ((is8.doIntersect() || is9.doIntersect()) && blockPos != null) {
            // x--, z++
            if (is8.doIntersect()) {
                return new BlockAim(new Vec3(is8.getPointX(), blockPos.getY() + blockYAim, is8.getPointY()), blockPos, EnumFacing.EAST);
            }
            if (is9.doIntersect()) {
                return new BlockAim(new Vec3(is9.getPointX(), blockPos.getY() + blockYAim, is9.getPointY()), blockPos, EnumFacing.NORTH);
            }
        }
        blockPos = getBlockInCol(blockUnderPlayerPos.offset(EnumFacing.SOUTH).offset(EnumFacing.EAST));
        if ((is10.doIntersect() || is11.doIntersect()) && blockPos != null) {
            // x++, z++
            if (is10.doIntersect()) {
                return new BlockAim(new Vec3(is10.getPointX(), blockPos.getY() + blockYAim, is10.getPointY()), blockPos, EnumFacing.NORTH);
            }
            if (is11.doIntersect()) {
                return new BlockAim(new Vec3(is11.getPointX(), blockPos.getY() + blockYAim, is11.getPointY()), blockPos, EnumFacing.WEST);
            }
        }
        return null;
    }

    private void rotate(float yaw, float pitch) {
        if (rot == null) {
            rot = ((RotationSetting) settings.get().get("rotation")).getRotation(yaw, pitch);
            rotManager.addRot(rot);
        }
        else {
            rot.setTargetYaw(yaw);
            rot.setTargetPitch(pitch);
        }
    }
}
