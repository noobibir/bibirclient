package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.clickerUtil.Clicker;

public class ClickerSetting extends CategorySetting {
    public ClickerSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("cps", new FloatRangeSetting("cps", 10, 15, 0, 50))
                .add("noise", new PerlinNoiseSetting("perlin noise"))
                .add("noise2", new PerlinNoiseSetting("perlin noise added"))
                .add("gaussian", new NormalDistrSetting("normal distribution"))
                .add("doubleClick", new CategorySetting("double clicking",
                        new MapBuilder.LinkedHashMapBuilder<String ,Setting>()
                                .add("enable", new BooleanSetting("enable", false))
                                .add("doubleChance", new IntSetting("double click chance", 50, 0, 100))
                                .getMap()
                ))
                .add("debug", new BooleanSetting("debug", false))
                .getMap()
        );
    }

    public Clicker getClicker() {
        return new Clicker(this);
    }
}
