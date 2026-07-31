package net.bibirclient.module.impl.movement.speedModes;

import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.module.impl.movement.Speed;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.minecraft.client.Minecraft;

public abstract class SpeedMode {
    public CategorySetting settings;
    protected final Minecraft mc;
    protected final Speed speedModule;

    public SpeedMode(Minecraft mc, Speed speedModule) {
        this.mc = mc;
        this.speedModule = speedModule;
    }
    public void tick() {}
    public void packet(EventPacket e) {}
    public void onEnable() {}
    public void onDisable() {}

    public CategorySetting getSettings() {
        return settings;
    }
}
