package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;
import org.lwjgl.input.Mouse;

public class IntSetting extends Setting {
    private int value;
    private final int maxValue;
    private final int minValue;
    private int valueHeld = -1;

    public IntSetting (String name, int value, int minValue, int maxValue) {
        super(name);
        this.value = value;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public int getMinValue() {
        return minValue;
    }

    public int getMaxValue() {
        return maxValue;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    private String getValueString() {
        return ": " + value;
    }

    @Override
    public int getSettingHeight() {
        if (isVisible) {
            return getFont().getHeight() + 6;
        }
        else {
            return 0;
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        if (!isVisible) {
            return false;
        }

        CustomFont font = getFont();
        if (mouseX >= posX &&
            mouseY >= posY &&
            mouseX <= posX + 100 &&
            mouseY <= posY + font.getHeight() + 5
        ) {
            this.valueHeld = 1;
        }
        return false;
    }

    public boolean mouseReleased(int mouseX, int mouseY) {
        boolean changed = valueHeld != -1;
        this.valueHeld = -1;
        return changed;
    }

    public void render() {
        if (!isVisible) {
            return;
        }

        if (this.valueHeld == 1) {
            int mouseX = Mouse.getX();
            value = Math.round((mouseX - posX) * (maxValue - minValue) / 100.0f) + minValue;
            if (value > maxValue) value = maxValue;
            else if (value < minValue) value = minValue;
        }

        CustomFont font = this.getFont();
        font.drawString(settingName + getValueString(), posX, posY, MathUtil.RGBA2Int(255, 255, 255, 255));
        Render2d.rect2(
                posX,
                posY + font.getHeight() + 2,
                100, 1,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );
        Render2d.circle(
                posX + (value - minValue) * 100.0f / (maxValue - minValue),
                posY + font.getHeight() + 3,
                3, 20,
                getColor1()
        );
    }

    @Override
    public String toString() {
        return String.valueOf(this.value);
    }

    @Override
    public boolean fromString(String str) {
        try {
            this.value = Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}