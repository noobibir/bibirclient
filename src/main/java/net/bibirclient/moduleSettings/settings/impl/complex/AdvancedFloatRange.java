package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatRangeSetting;
import net.bibirclient.util.ChatUtil;
import net.bibirclient.util.MapBuilder;

import java.util.Random;

public class AdvancedFloatRange extends CategorySetting {
    private final Random rnd;
    public AdvancedFloatRange(String name,
                              float value1, float value2,
                              float minValue, float maxValue) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("range", new FloatRangeSetting("range", value1, value2, minValue, maxValue))
                .add("noise", new PerlinNoiseSetting("perlin noise"))
                .add("noise2", new PerlinNoiseSetting("perlin noise added"))
                .add("gaussian", new NormalDistrSetting("normal distribution"))
                .getMap()
        );
        rnd = new Random();
    }

    public float getValue1() {
        return ((FloatRangeSetting) get().get("range")).getValue1();
    }
    public float getValue2() {
        return ((FloatRangeSetting) get().get("range")).getValue2();
    }
    public float getMinValue() {
        return ((FloatRangeSetting) get().get("range")).getMinValue();
    }
    public float getMaxValue() {
        return ((FloatRangeSetting) get().get("range")).getMaxValue();
    }

    public float getRandomBetween() {
        FloatRangeSetting range = (FloatRangeSetting) get().get("range");
        PerlinNoiseSetting noise = (PerlinNoiseSetting) get().get("noise");
        PerlinNoiseSetting noise2 = (PerlinNoiseSetting) get().get("noise2");
        NormalDistrSetting gaussian = (NormalDistrSetting) get().get("gaussian");

        boolean noiseEnabled = noise.isEnabled();
        float noiseValue = noise.getNextValue();
        boolean noise2Enabled = noise2.isEnabled();
        float noise2Value = noise2.getNextValue();
        boolean gaussianEnabled = gaussian.isEnabled();
        float gaussianValue = gaussian.getNextValue();

        float randomValue;
        if (noiseEnabled && gaussianEnabled) {
            randomValue = noiseValue * gaussianValue;
        }
        else if (gaussianEnabled) {
            randomValue = gaussianValue;
        }
        else if (noiseEnabled) {
            randomValue = noiseValue;
        }
        else {
            randomValue = rnd.nextFloat();
        }

        float value = range.getValue1() + randomValue * (range.getValue2() - range.getValue1());
        if (noise2Enabled) {
            value += noise2Value;
        }

        return value;
    }
}
