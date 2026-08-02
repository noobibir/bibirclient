package net.bibirclient.util;

import me.zero.alpine.listener.Subscribe;
import me.zero.alpine.listener.Subscriber;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C09PacketHeldItemChange;

public class Hotbar implements Subscriber {
    private int serverSlot = -1;
    private final Minecraft mc;

    public Hotbar() {
        BibirClient.BUS.subscribe(this);
        mc = BibirClient.MC;
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        Packet<?> p = e.getPacket();
        if (p instanceof C09PacketHeldItemChange && serverSlot != -1) {
            e.cancel();
        }
    }

    public void setSlot(int slot) {
        if (serverSlot != slot) {
            mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(slot));
        }
    }

    public void unsetSlot() {
        setSlot(mc.thePlayer.inventory.currentItem);
        serverSlot = -1;
    }

    public int getServerSlot() {
        return serverSlot;
    }
}
