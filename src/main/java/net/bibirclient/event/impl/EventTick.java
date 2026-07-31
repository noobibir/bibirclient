package net.bibirclient.event.impl;

import me.zero.alpine.event.EventPhase;
import net.bibirclient.event.Event;

public class EventTick extends Event {
    private final EventPhase phase;
    public EventTick(EventPhase phase) {
        this.phase = phase;
    }

    public EventPhase getPhase() {
        return phase;
    }
}
