package net.bibirclient.module.impl.player;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.event.EventPriority;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;

@ModuleInfo(
        name="Freeze",
        category= Category.Exploit,
        description=""
)
public class Freeze extends Module {
    public Freeze() {}

    @Subscribe(priority = EventPriority.HIGHEST)
    public void onUpdate(EventTick e) {
        if (e.getPhase() != EventPhase.PRE) return;
        e.cancel();
    }
}
