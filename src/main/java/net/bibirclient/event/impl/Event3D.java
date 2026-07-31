package net.bibirclient.event.impl;

import me.zero.alpine.event.EventPhase;
import net.bibirclient.event.Event;

public class Event3D extends Event {
    private final float partialTicks;
    private final EventPhase phase;

    public Event3D(float partialTicks, EventPhase phase) {
        this.partialTicks = partialTicks;
        this.phase = phase;
    }

    public EventPhase getPhase() {
        return phase;
    }

    public float getPartialTicks() {
        return partialTicks;
    }
}