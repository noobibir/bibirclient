package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.MathUtil;

public class ColorSetting extends CategorySetting {
    public ColorSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("r", new IntSetting("color red", 255, 0, 255))
                .add("g", new IntSetting("color green", 255, 0, 255))
                .add("b", new IntSetting("color blue", 255, 0, 255))
                .add("a", new IntSetting("color alpha", 255, 0, 255))
                .getMap()
        );
    }

    public ColorSetting(String name, int color) {
        this(name);
        ((IntSetting) get().get("r")).setValue(color >> 16 & 255);
        ((IntSetting) get().get("g")).setValue(color >> 8 & 255);
        ((IntSetting) get().get("b")).setValue(color & 255);
        ((IntSetting) get().get("a")).setValue(color >> 24 & 255);
    }

    public int getColor() {
        return MathUtil.RGBA2Int(
                ((IntSetting) get().get("r")).getValue(),
                ((IntSetting) get().get("g")).getValue(),
                ((IntSetting) get().get("b")).getValue(),
                ((IntSetting) get().get("a")).getValue()
        );
    }

    public int getR() {
        return ((IntSetting) get().get("r")).getValue();
    }

    public int getG() {
        return ((IntSetting) get().get("g")).getValue();
    }

    public int getB() {
        return ((IntSetting) get().get("b")).getValue();
    }

    public int getA() {
        return ((IntSetting) get().get("a")).getValue();
    }
}
