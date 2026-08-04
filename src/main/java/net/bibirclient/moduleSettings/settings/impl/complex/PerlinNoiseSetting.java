package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.PerlinNoiseGen;

public class PerlinNoiseSetting extends CategorySetting {
    PerlinNoiseGen gen;
    int callCounter;

    public PerlinNoiseSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("enable", new BooleanSetting("enable", false))
                .add("adder", new FloatSetting("adder", 0.5f, 0, 6))
                .add("multiplier", new FloatSetting("multiplier", 1, 0, 5))
                .add("noiseSpeed", new FloatSetting("noise speed", 3, 0, 20))
                .getMap()
        );
        gen = new PerlinNoiseGen();
    }

    public boolean isEnabled() {
        return ((BooleanSetting) get().get("enable")).getValue();
    }

    public float getNextValue() {
        float speed = ((FloatSetting) get().get("noiseSpeed")).getValue();
        float multiplier = ((FloatSetting) get().get("multiplier")).getValue();
        float adder = ((FloatSetting) get().get("adder")).getValue();
        callCounter ++;
        return (float) gen.noise(callCounter / 20.0f * speed) * multiplier + adder;
    }
}
