package net.bibirclient.event.impl;

import net.bibirclient.event.Event;

public class EventWindowResize extends Event {
    private final int newWidth;
    private final int newHeight;
    public EventWindowResize(int newWidth, int newHeight) {
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    public int getNewHeight() {
        return newHeight;
    }

    public int getNewWidth() {
        return newWidth;
    }
}
