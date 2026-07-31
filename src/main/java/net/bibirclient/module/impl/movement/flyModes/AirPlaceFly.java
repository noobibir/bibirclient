package net.bibirclient.module.impl.movement.flyModes;

import net.bibirclient.BibirClient;
import net.bibirclient.moduleSettings.settings.impl.complex.RotationSetting;
import net.bibirclient.util.rotUtil.RotationManager;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;
import net.minecraft.client.Minecraft;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.util.MapBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;

public class AirPlaceFly extends FlyMode {
    private double startHeight;
    private RotationBase rot;

    public AirPlaceFly(Minecraft mc, Fly flyModule) {
        super(mc, flyModule);

        settings = new CategorySetting("fly mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("rotations", new RotationSetting("rotations")).getMap());
    }

    @Override
    public void onEnable() {
        startHeight = mc.thePlayer.posY;
        RotationManager rotManager = BibirClient.INSTANCE.getRotationManager();
        rot = ((RotationSetting) settings.get().get("rotations")).getRotation(mc.thePlayer.rotationYaw, 90);
        rotManager.addRot(rot);
    }

    @Override
    public void onDisable() {
        RotationManager rotManager = BibirClient.INSTANCE.getRotationManager();
        if (rot != null) {
            rotManager.removeRot(rot.id);
        }
    }

    @Override
    public void tick() {
        RotationManager rotManager = BibirClient.INSTANCE.getRotationManager();
        RotationBase curRot = rotManager.getCurrentRot();

        if (curRot == null) {
            return;
        }

        if (curRot.id == rot.id) {
            curRot.setTargetYaw(mc.thePlayer.rotationYaw);
        }

        if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
        }

        if (mc.thePlayer.motionY < 0 && mc.thePlayer.posY < startHeight + 0.5) {
            BlockPos bp = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 1, mc.thePlayer.posZ);
            Vec3 hitvec = new Vec3(mc.thePlayer.posX, bp.getY() + 1, mc.thePlayer.posZ);
            ItemStack curItem = mc.thePlayer.inventory.getCurrentItem();
            mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, curItem, bp, EnumFacing.UP, hitvec);
        }
    }
}