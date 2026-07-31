package net.bibirclient.event.impl;

import net.minecraft.client.gui.ScaledResolution;
import net.bibirclient.event.Event;

public class Event2D extends Event {
    private final float partialTicks;
    private final ScaledResolution sr;

    public Event2D(float partialTicks, ScaledResolution sr) {
        this.partialTicks = partialTicks;
        this.sr = sr;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    public ScaledResolution getSr() {
        return sr;
    }
}