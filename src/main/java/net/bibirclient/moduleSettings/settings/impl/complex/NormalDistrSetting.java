package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.MapBuilder;

import java.util.Random;

public class NormalDistrSetting extends CategorySetting {

    Random random;

    public NormalDistrSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("enable", new BooleanSetting("enable", false))
                .add("mean", new FloatSetting("mean", 1, 0, 2))
                .add("stdev", new FloatSetting("deviation", 1, 0, 2))
                .getMap()
        );
        random = new Random();
    }


    public boolean isEnabled() {
        return ((BooleanSetting) get().get("enable")).getValue();
    }

    public float getNextValue() {
        float mean = ((FloatSetting) get().get("mean")).getValue();
        float stdev = ((FloatSetting) get().get("stdev")).getValue();
        return (float) random.nextGaussian() * stdev + mean;
    }
}
