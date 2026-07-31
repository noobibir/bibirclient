package net.bibirclient.event.impl;

import me.zero.alpine.event.EventPhase;
import net.bibirclient.event.Event;

public class EventWorldLoad extends Event {
    private EventPhase phase;

    public EventWorldLoad(EventPhase phase) {
        this.phase = phase;
    }

    public EventPhase getPhase() {
        return phase;
    }
}
