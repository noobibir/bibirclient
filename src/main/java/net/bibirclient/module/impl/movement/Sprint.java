package net.bibirclient.module.impl.movement;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.minecraft.network.play.client.C02PacketUseEntity;

@ModuleInfo(
        name = "Sprint",
        description = "automatically sprints",
        category = Category.Movement
)
public class Sprint extends Module {
    boolean noSprintNextTick = false;

    public Sprint() {
        settings.addSetting("keepSprint", new BooleanSetting("keep sprint on hit", false));
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;

        if (mc.thePlayer.moveForward <= 0) return;
        if (mc.thePlayer.isCollidedHorizontally) return;
        if (noSprintNextTick) {
            noSprintNextTick = false;
            return;
        }

        mc.thePlayer.setSprinting(true);
    }

    @Subscribe
    public void onPacket (EventPacket e) {
        if (e.isCancelled()) return;
        if (e.getPacket() instanceof C02PacketUseEntity) {
            C02PacketUseEntity packet = (C02PacketUseEntity) e.getPacket();
            if (packet.getAction() == C02PacketUseEntity.Action.ATTACK) {
                boolean keepSprint = ((BooleanSetting) settings.get().get("keepSprint")).getValue();
                if (!keepSprint) {
                    noSprintNextTick = true;
                }
            }
        }
    }
}
