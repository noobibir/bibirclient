package net.bibirclient.module.impl.world.scaffold;

import me.zero.alpine.listener.Subscriber;
import net.bibirclient.BibirClient;
import net.bibirclient.module.impl.world.ScaffoldModule;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.minecraft.client.Minecraft;

public abstract class ScaffoldMode implements Subscriber {
    protected final ScaffoldModule scaff;
    public CategorySetting settings;
    protected Minecraft mc;

    public ScaffoldMode(ScaffoldModule scaff) {
        this.scaff = scaff;
    }

    public void enable() {
        this.mc = BibirClient.INSTANCE.getMC();
        BibirClient.BUS.subscribe(this);
    }
    public void disable() {
        BibirClient.BUS.unsubscribe(this);
    }
}
