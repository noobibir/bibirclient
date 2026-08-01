package net.bibirclient.module.impl.movement.flyModes;

import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.util.ChatUtil;
import net.minecraft.client.Minecraft;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;

import java.util.ArrayList;
import java.util.List;

public class PolarBoatFly extends FlyMode {
    private boolean allowFly = false;
    private List<Packet> packets = new ArrayList<>();
    private boolean delayPackets = false;
    private Entity targetBoat = null;

    public PolarBoatFly(Minecraft mc, Fly flyModule) {
        super(mc, flyModule);

        settings = new CategorySetting("fly mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("flySpeed", new FloatSetting("fly speed", 0.1f, 0.01f, 3))
                .getMap());
    }

    @Override
    public void onEnable() {
        packets = new ArrayList<>();
        delayPackets = false;
        targetBoat = null;

        if (mc.thePlayer == null || mc.thePlayer.ridingEntity == null) {
            ChatUtil.addChatMessage("you are not sitting in a boat", true);
            flyModule.setToggled(false);
            flyModule.onToggle();
            flyModule.onDisable();
            return;
        }

        targetBoat = mc.thePlayer.ridingEntity;
        for (int i = 0; i < 5; i++) {
            mc.thePlayer.sendQueue.addToSendQueue(
                    new C02PacketUseEntity(targetBoat, C02PacketUseEntity.Action.ATTACK)
            );
        }

        delayPackets = true;
    }

    @Override
    public void onDisable() {
        for (Packet p : packets) {
            p.processPacket(mc.getNetHandler());
        }
        packets = new ArrayList<>();
        targetBoat = null;
        delayPackets = false;
    }

    @Override
    public void packet(EventPacket e) {
        if (!delayPackets) return;
        Packet p = e.getPacket();
        if (p instanceof S32PacketConfirmTransaction) {
            e.cancel();
            packets.add(p);
        }
    }

    @Override
    public void tick() {
        boolean boatKilled = targetBoat.isDead || !mc.theWorld.loadedEntityList.contains(targetBoat);
        if (boatKilled) allowFly = true;
        if (!allowFly) return;

        float yaw = mc.thePlayer.rotationYaw;
        float speed = ((FloatSetting) settings.get().get("flySpeed")).getValue();

        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        boolean up = mc.gameSettings.keyBindJump.isKeyDown();
        boolean down = mc.gameSettings.keyBindSneak.isKeyDown();

        mc.thePlayer.motionX = 0;
        mc.thePlayer.motionY = 0;
        mc.thePlayer.motionZ = 0;

        if (left) {
            mc.thePlayer.motionX = Math.sin(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = Math.cos(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
        }
        if (right) {
            mc.thePlayer.motionX = Math.sin(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = Math.cos(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
        }
        if (forward) {
            mc.thePlayer.motionX = -Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = -Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (backward) {
            mc.thePlayer.motionX = Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            mc.thePlayer.motionZ = Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (up) {
            mc.thePlayer.motionY = speed;
        }
        if (down) {
            mc.thePlayer.motionY = -speed;
        }
    }
}