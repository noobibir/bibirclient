package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.MathUtil;

import java.awt.geom.Arc2D;

public class ColorSetting extends CategorySetting {
    private final long startMillis;

    public ColorSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("rainbow", new BooleanSetting("rainbow", false))
                .add("r", new IntSetting("color red", 255, 0, 255))
                .add("g", new IntSetting("color green", 255, 0, 255))
                .add("b", new IntSetting("color blue", 255, 0, 255))
                .add("a", new IntSetting("color alpha", 255, 0, 255))
                .add("hue", new FloatSetting("hue speed", 5, 0.1f, 30))
                .add("saturation", new FloatSetting("saturation", 1, 0, 1))
                .add("value", new FloatSetting("value", 1, 0, 1))
                .getMap()
        );
        startMillis = System.currentTimeMillis();
        updateSettings();
    }

    public ColorSetting(String name, int color) {
        this(name);
        ((IntSetting) get().get("r")).setValue(color >> 16 & 255);
        ((IntSetting) get().get("g")).setValue(color >> 8 & 255);
        ((IntSetting) get().get("b")).setValue(color & 255);
        ((IntSetting) get().get("a")).setValue(color >> 24 & 255);
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updateSettings();
    }

    private void updateSettings() {
        boolean rainbow = ((BooleanSetting) get().get("rainbow")).getValue();
        get().get("r").isVisible = !rainbow;
        get().get("g").isVisible = !rainbow;
        get().get("b").isVisible = !rainbow;
        get().get("hue").isVisible = rainbow;
        get().get("saturation").isVisible = rainbow;
        get().get("value").isVisible = rainbow;
    }

    public int getColor() {
        boolean rainbow = ((BooleanSetting) get().get("rainbow")).getValue();
        int r, g, b, a;

        if (rainbow) {
            float time = (System.currentTimeMillis() - startMillis) / 30000.0f;
            float hueSpeed = ((FloatSetting) get().get("hue")).getValue();
            float saturation = ((FloatSetting) get().get("saturation")).getValue();
            float value = ((FloatSetting) get().get("value")).getValue();
            int[] rgb = MathUtil.HSV2RGB(time * hueSpeed, saturation, value);
            r = rgb[0];
            g = rgb[1];
            b = rgb[2];
            a = ((IntSetting) get().get("a")).getValue();
        } else {
            r = ((IntSetting) get().get("r")).getValue();
            g = ((IntSetting) get().get("g")).getValue();
            b = ((IntSetting) get().get("b")).getValue();
            a = ((IntSetting) get().get("a")).getValue();
        }
        return MathUtil.RGBA2Int(r, g, b, a);
    }
}
