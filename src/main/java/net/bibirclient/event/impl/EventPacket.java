package net.bibirclient.event.impl;


import lombok.Getter;
import lombok.Setter;
import net.bibirclient.event.EventFlow;
import net.minecraft.network.Packet;
import net.bibirclient.event.Event;

@Getter
@Setter
public class EventPacket extends Event {
    private Packet<?> packet;
    public EventFlow eventFlow;

    public EventPacket (Packet<?> packet) {this.packet = packet;}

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
