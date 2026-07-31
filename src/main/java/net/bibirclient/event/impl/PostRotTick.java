package net.bibirclient.event.impl;

import net.bibirclient.event.Event;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;

public class PostRotTick extends Event {
    private final RotationBase rotTicked;

    public PostRotTick(RotationBase rotTicked) {
        this.rotTicked = rotTicked;
    }

    public RotationBase getRotTicked() {
        return rotTicked;
    }
}
