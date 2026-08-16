package net.bibirclient.module.impl.combat;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventPacketProcessed;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C0BPacketEntityAction;

@ModuleInfo(
        name="MoreKB",
        category = Category.Combat,
        description = ""
)
public class MoreKB extends Module {
    private int stopTicks = -1;
    private int restartTicks = -1;
    private int packetTicks = -1;

    public MoreKB() {
        settings.addSetting("mode", new ChoiceSetting("mode", new String[] {"legit", "packet"}, "legit"));

        settings.addSetting("stopTicks", new IntRangeSetting("stop ticks", 1, 2, 0, 5));
        settings.addSetting("restartTicks", new IntRangeSetting("restart ticks", 1, 1, 1, 5));
        settings.addSetting("hurtTime", new IntRangeSetting("hurt time", 0, 10, 0, 10));
        settings.addSetting("onlyKA", new BooleanSetting("only killaura target", false));

        settings.addSetting("packetTicks", new IntSetting("ticks until packet", 1, 0, 5));
    }

    private void updateSettings() {
        boolean legit = get("mode", ChoiceSetting.class).getValue().equals("legit");
        settings.get().get("stopTicks").isVisible = legit;
        settings.get().get("restartTicks").isVisible = legit;
        settings.get().get("hurtTime").isVisible = legit;
        settings.get().get("onlyKA").isVisible = legit;
        settings.get().get("packetTicks").isVisible = !legit;
    }

    private boolean isHurtTimeInRange(int ht) {
        int min = get("hurtTime", IntRangeSetting.class).getValue1();
        int max = get("hurtTime", IntRangeSetting.class).getValue2();
        return ht >= min && ht <= max;
    }

    private void stopSprint() {
        mc.thePlayer.setSprinting(false);
        mc.thePlayer.serverSprintState = false;
        mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
    }

    private void startSprint() {
        mc.thePlayer.setSprinting(true);
        mc.thePlayer.serverSprintState = true;
        mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
    }

    private void onAttack(Entity e) {
        String mode = get("mode", ChoiceSetting.class).getValue();
        if (mode.equals("legit")) {
            if (get("onlyKA", BooleanSetting.class).getValue()) {
                KillAura killAura = (KillAura) BibirClient.INSTANCE.getModuleManager().getModule(KillAura.class);
                if (!killAura.isToggled()) return;
                if (e != killAura.getTarget()) return;
            }
            if (!(e instanceof EntityLivingBase)) return;
            EntityLivingBase entity = (EntityLivingBase) e;
            if (!isHurtTimeInRange(entity.hurtTime)) return;

            if (stopTicks != -999) return;
            if (restartTicks != -999) {
                if (restartTicks == 0) {
                    restartTicks = 1;
                }
                return;
            }

            stopTicks = get("stopTicks", IntRangeSetting.class).getRandomBetween();
            restartTicks = get("restartTicks", IntRangeSetting.class).getRandomBetween() + stopTicks;
        }
        if (mode.equals("packet")) {
            if (packetTicks != -999) return;
            packetTicks = get("packetTicks", IntSetting.class).getValue();
        }
    }

    @Subscribe
    public void onTick(EventTick e) {
        if (e.isCancelled() || e.getPhase() != EventPhase.PRE) return;
        if (stopTicks == 0) {
            stopSprint();
            stopTicks = -999;
        }
        if (stopTicks > 0) {
            stopTicks --;
        }
        if (restartTicks == 0) {
            startSprint();
            restartTicks = -999;
        }
        if (restartTicks > 0) {
            restartTicks --;
        }

        if (packetTicks > 0) {
            packetTicks --;
            if (packetTicks == 0) {
                mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
                mc.thePlayer.sendQueue.addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
                packetTicks = -999;
            }
        }
    }

    @Subscribe
    public void onPacketProc(EventPacketProcessed e) {
        Packet<?> packet = e.getPacket();
        if (packet instanceof C02PacketUseEntity && e.isOutbound()) {
            C02PacketUseEntity packet1 = (C02PacketUseEntity) packet;
            if (packet1.getAction() == C02PacketUseEntity.Action.ATTACK) {
                onAttack(packet1.getEntityFromWorld(mc.theWorld));
            }
        }
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updateSettings();
    }
}
