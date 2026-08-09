package net.bibirclient.module.impl.combat;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.event.EventPriority;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.impl.player.Phase;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntRangeSetting;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

import java.util.Random;

@ModuleInfo(
        name="Velocity",
        category= Category.Combat,
        description=""
)
public class Velocity extends Module {
    private int ticksUntilJump = -1;
    private final Random random;

    public Velocity () {
        settings.addSetting("mode", new ChoiceSetting("mode",
                new String[] {"simple", "cancel", "jump"}, "jump"));
        settings.addSetting("simple-h", new FloatSetting("horizontal factor", 0, -1, 1));
        settings.addSetting("simple-v", new FloatSetting("vertical factor", 0, -1, 1));

        settings.addSetting("jump-chance", new FloatSetting("chance", 1, 0, 1));
        settings.addSetting("jump-ticks", new IntRangeSetting("delay", 2, 2, 0, 5));

        updateSettings();
        random = new Random();
    }

    private void updateSettings() {
        String mode = get("mode", ChoiceSetting.class).getValue();
        boolean simple = mode.equals("simple");
        boolean jump = mode.equals("jump");
        settings.get().get("simple-h").isVisible = simple;
        settings.get().get("simple-v").isVisible = simple;
        settings.get().get("jump-chance").isVisible = jump;
        settings.get().get("jump-ticks").isVisible = jump;
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updateSettings();
    }

    private void handleVelocityPacket(EventPacket event) {
        String mode = get("mode", ChoiceSetting.class).getValue();
        switch (mode) {
            case "jump":
                if (BibirClient.INSTANCE.getModuleManager().getModule(Phase.class).isToggled()) return;
                if (random.nextFloat() <= get("jump-chance", FloatSetting.class).getValue()) {
                    ticksUntilJump = get("jump-ticks", IntRangeSetting.class).getRandomBetween();
                }
                break;
            case "cancel":
                event.cancel();
                break;
            case "simple":
                S12PacketEntityVelocity p = (S12PacketEntityVelocity) event.getPacket();
                float factorH = get("simple-h", FloatSetting.class).getValue();
                float factorV = get("simple-v", FloatSetting.class).getValue();
                p.setMotionX((int) (p.getMotionX() * factorH));
                p.setMotionY((int) (p.getMotionY() * factorV));
                p.setMotionZ((int) (p.getMotionZ() * factorH));
                break;
        }
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (e.getPhase() == EventPhase.POST && !e.isCancelled()) {
            if (ticksUntilJump > 0) {
                ticksUntilJump--;
            }
            if (ticksUntilJump == 0) {
                if (mc.thePlayer.onGround &&
                        !mc.thePlayer.isOnLadder() &&
                        !mc.thePlayer.isInWater() &&
                        !mc.thePlayer.isRiding() &&
                        !mc.thePlayer.isInLava()
                ) {
                    mc.thePlayer.jump();
                }
                ticksUntilJump = -1;
            }
        }
    }

    @Subscribe(priority= EventPriority.LOWEST)
    public void onPacket (EventPacket e) {
        if (e.isCancelled()) return;
        Packet<?> p = e.getPacket();
        if (p instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity p1 = (S12PacketEntityVelocity) p;
            if (p1.getEntityID() == mc.thePlayer.getEntityId()) {
                handleVelocityPacket(e);
            }
        }
    }
}
