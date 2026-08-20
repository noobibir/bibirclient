package net.bibirclient.module.impl.movement.flyModes;

import net.minecraft.client.Minecraft;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;

public class SimpleFly extends FlyMode {
    private double playerY;

    public SimpleFly(Minecraft mc, Fly flyModule) {
        super(mc, flyModule);

        settings = new CategorySetting("fly mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("flySpeed", new FloatSetting("fly speed", 0.1f, 0.01f, 10))
                .getMap());
    }

    @Override
    public void onEnable() {
        if (mc.thePlayer == null) return;
        playerY = mc.thePlayer.posY;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void tick() {
        float yaw = mc.thePlayer.rotationYaw;
        float speed = ((FloatSetting) settings.get().get("flySpeed")).getValue();

        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        boolean up = mc.gameSettings.keyBindJump.isKeyDown();
        boolean down = mc.gameSettings.keyBindSneak.isKeyDown();

        mc.thePlayer.motionX = 0;
        mc.thePlayer.motionY = 0;
        mc.thePlayer.motionZ = 0;

        if (left) {
            mc.thePlayer.motionX = Math.sin(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = Math.cos(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
        }
        if (right) {
            mc.thePlayer.motionX = Math.sin(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = Math.cos(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
        }
        if (forward) {
            mc.thePlayer.motionX = -Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = -Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (backward) {
            mc.thePlayer.motionX = Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (up) {
            mc.thePlayer.motionY = speed;
        }
        if (down) {
            mc.thePlayer.motionY = -speed;
        }
    }
}