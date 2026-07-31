package net.bibirclient.module.impl.movement.speedModes;

import net.bibirclient.module.impl.movement.Speed;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;
import net.minecraft.client.Minecraft;

public class LowHopSpeed extends SpeedMode {
    public LowHopSpeed(Minecraft mc, Speed speedModule) {
        super(mc, speedModule);
        settings = new CategorySetting("speed mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("motionV", new FloatSetting("vertical motion", 0.4f, 0, 2))
                .getMap());
    }

    @Override
    public void tick() {
        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();

        boolean moving = left || right || forward || backward;
        if (mc.thePlayer.onGround && moving) {
            mc.thePlayer.jump();
            mc.thePlayer.motionY = ((FloatSetting) this.settings.get().get("motionV")).getValue();
        }
    }
}
