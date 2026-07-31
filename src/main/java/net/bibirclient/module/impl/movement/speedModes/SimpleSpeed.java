package net.bibirclient.module.impl.movement.speedModes;

import net.bibirclient.module.impl.movement.Speed;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;
import net.minecraft.client.Minecraft;

public class SimpleSpeed extends SpeedMode {
    public SimpleSpeed(Minecraft mc, Speed speedModule) {
        super(mc, speedModule);
        settings = new CategorySetting("speed mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("motionH", new FloatSetting("horizontal motion", 0.5f, 0, 1))
                .add("motionV", new FloatSetting("vertical motion", 0.42f, 0, 1))
                .getMap());
    }

    @Override
    public void tick() {
        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        float yaw = mc.thePlayer.rotationYaw;

        float speed = ((FloatSetting) this.settings.get().get("motionH")).getValue();

        mc.thePlayer.motionX = 0;
        mc.thePlayer.motionZ = 0;
        if (left) {
            mc.thePlayer.motionX += Math.sin(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ += Math.cos(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
        }
        if (right) {
            mc.thePlayer.motionX += Math.sin(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ += Math.cos(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
        }
        if (forward) {
            mc.thePlayer.motionX -= Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ -= Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (backward) {
            mc.thePlayer.motionX += Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ += Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (mc.thePlayer.onGround) {
            mc.thePlayer.motionY = ((FloatSetting) this.settings.get().get("motionV")).getValue();
        }
    }
}
