package net.bibirclient.event.impl;

import net.bibirclient.module.Module;

public class EventModuleToggle {
    private final boolean enabled;
    private final Module module;
    public EventModuleToggle(boolean enabled, Module module) {
        this.enabled = enabled;
        this.module = module;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Module getModule() {
        return module;
    }
}
