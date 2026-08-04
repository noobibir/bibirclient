package net.bibirclient.module.impl.movement;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;

@ModuleInfo(
        name="Spider",
        category= Category.Movement,
        description=""
)
public class Spider extends Module {
    @Override
    public void onDisable() {
        super.onDisable();
        mc.timer.timerSpeed = 1;
    }

    @Subscribe
    public void onUpdate(EventTick e) {
        if (e.isCancelled()) return;
        if (e.getPhase() != EventPhase.PRE) return;
        if (!mc.thePlayer.isCollidedHorizontally) {
            mc.timer.timerSpeed = 1;
            return;
        }
        mc.timer.timerSpeed = 0.4f;
        mc.thePlayer.motionY = 0.42;
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        if (e.isCancelled()) return;
        Packet<?> p = e.getPacket();
        if (p instanceof C03PacketPlayer) {
            ((C03PacketPlayer) p).setOnGround(true);
        }
        e.setPacket(p);
    }
}
