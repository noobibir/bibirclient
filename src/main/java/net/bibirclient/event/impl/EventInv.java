package net.bibirclient.event.impl;

public class EventInv {
    private final boolean opened;
    private final boolean chest;
    public EventInv(boolean opened, boolean chest) {
        this.opened = opened;
        this.chest = chest;
    }

    public boolean isChest() {
        return chest;
    }
    public boolean isOpened() {
        return opened;
    }
}
