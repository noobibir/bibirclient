package net.bibirclient.module.impl.movement.flyModes;

import net.minecraft.client.Minecraft;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;

public abstract class FlyMode {
    public CategorySetting settings;
    protected final Minecraft mc;
    protected final Fly flyModule;

    public FlyMode(Minecraft mc, Fly flyModule) {
        this.mc = mc;
        this.flyModule = flyModule;
    }
    public void tick() {}
    public void packet(EventPacket e) {}
    public void onEnable() {}
    public void onDisable() {}

    public CategorySetting getSettings() {
        return settings;
    }
}
