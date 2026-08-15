package net.bibirclient.event.impl;

import net.bibirclient.event.Event;
import net.bibirclient.event.EventFlow;
import net.minecraft.network.Packet;

public class EventPacketProcessed extends Event {
    private Packet<?> packet;
    public EventFlow eventFlow;

    public EventPacketProcessed (Packet<?> packet) {this.packet = packet;}

    public Packet<?> getPacket() {
        return packet;
    }
    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }
    public void setEventFlow(EventFlow eventFlow) {this.eventFlow = eventFlow;}
    public boolean isInbound () {return eventFlow != null && eventFlow == EventFlow.INBOUND;}
    public boolean isOutbound () {return eventFlow != null && eventFlow == EventFlow.OUTBOUND;}
}
