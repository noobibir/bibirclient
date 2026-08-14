package net.bibirclient.event.impl;

import me.zero.alpine.event.EventPhase;
import net.bibirclient.event.Event;

public class EventGlobalTick extends Event {
    private final EventPhase eventPhase;

    public EventGlobalTick (EventPhase eventPhase) {
        this.eventPhase = eventPhase;
    }

    public EventPhase getPhase() {
        return eventPhase;
    }
}
