package net.bibirclient.module.impl.movement.speedModes;

import net.bibirclient.module.impl.movement.Speed;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;
import net.minecraft.client.Minecraft;

public class IntaveSpeed extends SpeedMode {
    private int airTicks = 0;
    public IntaveSpeed(Minecraft mc, Speed speedModule) {
        super(mc, speedModule);
        settings = new CategorySetting("speed mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("timer", new BooleanSetting("timer", false))
                .getMap());
    }

    @Override
    public void tick() {
        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        boolean moving = left || right || forward || backward;

        if (!mc.thePlayer.onGround) {
            airTicks ++;
        }
        else {
            if (moving) {
                mc.thePlayer.jump();
            }
            airTicks = 0;
        }

        if (airTicks == 1) {
            mc.thePlayer.motionX *= 1.04;
            mc.thePlayer.motionZ *= 1.04;
        }

        if (airTicks == 2 || airTicks == 3 || airTicks == 4) {
            mc.thePlayer.motionX *= 1.02;
            mc.thePlayer.motionZ *= 1.02;
        }

        boolean timer = ((BooleanSetting) settings.get().get("timer")).getValue();
        if (timer) {
            mc.timer.timerSpeed = 1.002f;
        }
    }

    @Override
    public void onDisable() {
        mc.timer.timerSpeed = 1f;
    }
}
