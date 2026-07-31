package net.bibirclient.event.impl;

import lombok.Getter;
import net.bibirclient.event.Event;

@Getter
public class EventKey extends Event {
    private final int key;

    public EventKey(int key) {this.key = key;}

    public int getKey() {
        return key;
    }
}
