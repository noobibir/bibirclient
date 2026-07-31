package net.bibirclient.module.impl.visual;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventWorldLoad;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.minecraft.util.ResourceLocation;
import net.optifine.player.CapeUtils;

@ModuleInfo(
        name="Cape",
        description="",
        category= Category.Visual
)
public class Cape extends Module {
    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.thePlayer != null) {
            mc.thePlayer.setLocationOfCape(new ResourceLocation("bibirclient/cape.png"));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.thePlayer != null) {
            CapeUtils.reloadCape(mc.thePlayer);
        }
    }

    @Subscribe
    private final Listener<EventWorldLoad> worldLoadListener = new Listener<>(e -> {
        if (mc.thePlayer != null) {
            mc.thePlayer.setLocationOfCape(new ResourceLocation("bibirclient/cape.png"));
        }
    });
}
