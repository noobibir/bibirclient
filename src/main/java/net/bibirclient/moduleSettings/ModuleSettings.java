package net.bibirclient.moduleSettings;

import net.bibirclient.moduleSettings.settings.Setting;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModuleSettings {
    private final LinkedHashMap<String, Setting> values;
    public ModuleSettings() {
        this.values = new LinkedHashMap<>();
    }

    public void addSetting(String name, Setting setting) {
        values.put(name, setting);
    }

    public Map<String, Setting> get() {
        return values;
    }
}