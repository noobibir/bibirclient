package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;
import org.lwjgl.input.Mouse;

public class FloatSetting extends Setting {
    private float value;
    private final float maxValue;
    private final float minValue;
    private int valueHeld = -1;

    public FloatSetting (String name, float value, float minValue, float maxValue) {
        super(name);
        this.value = value;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public float getMinValue() {
        return minValue;
    }

    public float getMaxValue() {
        return maxValue;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }

    private float roundTo2(float x) {
        return (int) (x * 100) / 100.0f;
    }

    private String getValueString() {
        return ": " + roundTo2(value);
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

        int fontHeight = getFont().getHeight();
        if (mouseX >= posX &&
            mouseY >= posY &&
            mouseX <= posX + 100 &&
            mouseY <= posY + fontHeight + 5
        ) {
            this.valueHeld = 1;
        }
        return false; // value only changes after mouse is released;
    }

    @Override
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
            value = (mouseX - posX) * (maxValue - minValue) / 100.0f + minValue;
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
                posX + (int) ((value - minValue) * 100 / (maxValue - minValue)),
                posY + font.getHeight() + 3,
                3, 20,
                getColor1()
        );
    }

    @Override
    public String toString() {
        return String.valueOf(roundTo2(this.value));
    }

    @Override
    public boolean fromString(String str) {
        try {
            this.value = Float.parseFloat(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}