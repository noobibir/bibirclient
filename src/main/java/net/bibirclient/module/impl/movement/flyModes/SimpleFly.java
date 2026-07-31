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
                .add("flySpeed", new FloatSetting("fly speed", 0.1f, 0.01f, 3))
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
        mc.thePlayer.motionX = 0;
        mc.thePlayer.motionY = 0;
        mc.thePlayer.motionZ = 0;

        float yaw = mc.thePlayer.rotationYaw;
        float speed = ((FloatSetting) settings.get().get("flySpeed")).getValue();

        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        boolean up = mc.gameSettings.keyBindJump.isKeyDown();
        boolean down = mc.gameSettings.keyBindSneak.isKeyDown();

        double oldX = mc.thePlayer.posX;
        double oldZ = mc.thePlayer.posZ;

        if (left) {
            oldX += Math.sin(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
            oldZ += Math.cos(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
        }
        if (right) {
            oldX += Math.sin(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
            oldZ += Math.cos(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
        }
        if (forward) {
            oldX -= Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            oldZ -= Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (backward) {
            oldX += Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            oldZ += Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (up) {
            playerY += speed;
        }
        if (down) {
            playerY -= speed;
        }

        mc.thePlayer.setPosition(oldX, playerY, oldZ);
    }
}