package net.bibirclient.util;

import me.zero.alpine.listener.Subscribe;
import me.zero.alpine.listener.Subscriber;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S2FPacketSetSlot;

public class Hotbar implements Subscriber {
    private int serverSlot = -1;
    private final Minecraft mc;

    public Hotbar() {
        BibirClient.BUS.subscribe(this);
        mc = BibirClient.MC;
    }

    public void setSlot(int slot) {
        serverSlot = slot;
    }

    public void unsetSlot() {
        serverSlot = -1;
    }

    public int getSlot() {
        if (serverSlot == -1) {
            return mc.thePlayer.inventory.currentItem;
        } else {
            return serverSlot;
        }
    }

    public ItemStack getItem() {
        if (serverSlot == -1) {
            return mc.thePlayer.inventory.mainInventory[mc.thePlayer.inventory.currentItem];
        } else {
            return mc.thePlayer.inventory.getStackInSlot(serverSlot);
        }
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        if (e.getPacket() instanceof S09PacketHeldItemChange) {
            serverSlot = -1;
        }
    }
}
