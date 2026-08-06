package net.bibirclient.module.impl.combat;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.event.EventPriority;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.minecraft.entity.Entity;

@ModuleInfo(
        name="TickBase",
        category= Category.Combat,
        description=""
)
public class TickBase extends Module {
    int skippedTicks = 0;
    int maxSkippedTicks = 0;
    int pauseTicks = 0;
    int maxPauseTicks = 0;
    int cooldown = 0;
    boolean skipTicks = false;
    boolean pause = false;
    KillAura killAura;
    Entity target;

    public TickBase() {
        settings.addSetting("cooldown", new IntRangeSetting("cooldown", 50, 70, 0, 100));
        settings.addSetting("ticks", new IntRangeSetting("ticks", 2, 3, 0, 20));
        settings.addSetting("range", new FloatRangeSetting("range to start", 3, 3.5f, 0, 10));
        settings.addSetting("pause", new IntSetting("pause", 1, 0, 5));
        settings.addSetting("smart", new BooleanSetting("smart", true));
    }

    @Override
    public void onEnable() {
        super.onEnable();
        killAura = (KillAura) BibirClient.INSTANCE.getModuleManager().getModule(KillAura.class);
    }

    private void start() {
        skipTicks = true;
        maxSkippedTicks = get("ticks", IntRangeSetting.class).getRandomBetween();
        skippedTicks = 0;
    }

    private void stop() {
        skipTicks = false;
        for (int i = 0; i < skippedTicks; i++) {
            mc.thePlayer.onUpdate();
        }
    }

    private boolean isInRange() {
        if (target == null) {
            return false;
        }
        float distance = target.getDistanceToEntity(mc.thePlayer);
        float maxDist = get("range", FloatRangeSetting.class).getMaxValue();
        float minDist = get("range", FloatRangeSetting.class).getMinValue();
        return distance <= maxDist && distance >= minDist;
    }

    private boolean isGettingCloser() {
        double dx1 = target.posX - this.mc.thePlayer.posX;
        double dy1 = target.posY - this.mc.thePlayer.posY;
        double dz1 = target.posZ - this.mc.thePlayer.posZ;
        double d1 = Math.sqrt(dx1 * dx1 + dy1 * dy1 + dz1 * dz1);
        double dx2 = target.posX - this.mc.thePlayer.prevPosX;
        double dy2 = target.posY - this.mc.thePlayer.prevPosY;
        double dz2 = target.posZ - this.mc.thePlayer.prevPosZ;
        double d2 = Math.sqrt(dx2 * dx2 + dy2 * dy2 + dz2 * dz2);
        return d1 < d2;
    }

    @Subscribe(priority = EventPriority.HIGHEST)
    public void onUpdate (EventTick e) {
        if (e.getPhase() != EventPhase.PRE) {
            return;
        }
        target = killAura.getTarget();
        if (cooldown > 0) {
            cooldown--;
        }
        else {
            boolean smart = get("smart", BooleanSetting.class).getValue();
            if (isInRange() && !skipTicks && !pause && (isGettingCloser() || !smart)) {
                start();
            }
        }
        if (skipTicks) {
            e.cancel();
            skippedTicks++;
            if (skippedTicks >= maxSkippedTicks) {
                cooldown = get("cooldown", IntRangeSetting.class).getRandomBetween()
                        + get("pause", IntSetting.class).getValue();
                stop();
                pause = true;
                pauseTicks = 0;
                maxPauseTicks = get("pause", IntSetting.class).getValue();
            }
        }
        if (pause) {
            e.cancel();
            pauseTicks++;
            if (pauseTicks >= maxPauseTicks) {
                pause = false;
            }
        }
    }
}
