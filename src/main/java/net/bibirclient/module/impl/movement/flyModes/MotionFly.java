package net.bibirclient.module.impl.movement.flyModes;

import net.minecraft.client.Minecraft;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;

public class MotionFly extends FlyMode {
    public MotionFly(Minecraft mc, Fly flyModule) {
        super(mc, flyModule);

        settings = new CategorySetting("fly mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("motion", new FloatSetting("motion", 0.1f, 0.01f, 3))
                .getMap());
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void tick() {
        float yaw = mc.thePlayer.rotationYaw;
        float motion = ((FloatSetting) settings.get().get("motion")).getValue();

        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        boolean up = mc.gameSettings.keyBindJump.isKeyDown();
        boolean down = mc.gameSettings.keyBindSneak.isKeyDown();

        if (left) {
            mc.thePlayer.motionX += Math.sin(Math.toRadians(-yaw - 90) - (float)Math.PI) * motion;
            mc.thePlayer.motionZ += Math.cos(Math.toRadians(-yaw - 90) - (float)Math.PI) * motion;
        }
        if (right) {
            mc.thePlayer.motionX += Math.sin(Math.toRadians(-yaw + 90) - (float)Math.PI) * motion;
            mc.thePlayer.motionZ += Math.cos(Math.toRadians(-yaw + 90) - (float)Math.PI) * motion;
        }
        if (forward) {
            mc.thePlayer.motionX -= Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * motion;
            mc.thePlayer.motionZ -= Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * motion;
        }
        if (backward) {
            mc.thePlayer.motionX += Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * motion;
            mc.thePlayer.motionZ += Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * motion;
        }
        if (up) {
            mc.thePlayer.motionY = motion;
        }
        if (down) {
            mc.thePlayer.motionY = motion;
        }
    }
}