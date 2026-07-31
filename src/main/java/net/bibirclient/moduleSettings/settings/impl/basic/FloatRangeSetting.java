package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;
import org.lwjgl.input.Mouse;

public class FloatRangeSetting extends Setting {
    private float value1;
    private float value2;
    private final float maxValue;
    private final float minValue;
    private int valueHeld = -1;

    public FloatRangeSetting (
            String settingName,
            float value1,
            float value2,
            float minValue,
            float maxValue
    ) {
        super(settingName);
        this.value1 = value1;
        this.value2 = value2;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public float getMinValue() {
        return minValue;
    }

    public float getMaxValue() {
        return maxValue;
    }

    public float getValue1() {
        return value1;
    }

    public float getValue2() {
        return value2;
    }

    public float getRandomBetween() {
        return (float) Math.random() * (value2 - value1) + value1;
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

        CustomFont font = this.getFont();
        if (
                mouseX >= posX &&
                mouseY >+ posY &&
                mouseX <= posX + 100 &&
                mouseY <= posY + font.getHeight() + 5
        ) {
            float newValue = (mouseX - posX) * (maxValue - minValue) / 100.0f + minValue;

            float d1 = Math.abs(newValue - value1);
            float d2 = Math.abs(newValue - value2);

            if (d1 < d2) {
                this.valueHeld = 1;
            }
            else if (d1 > d2) {
                this.valueHeld = 2;
            }
            else {
                if (value1 > newValue) {
                    this.valueHeld = 1;
                }
                if (value2 < newValue) {
                    this.valueHeld = 2;
                }
            }
        }
        return false; // value only changes after mouse is released
    }

    private float roundTo2(float x) {
        return (int) (x * 100) / 100.0f;
    }

    private String getValueString() {
        return ": " + roundTo2(value1) + "-" + roundTo2(value2);
    }

    @Override
    public boolean mouseReleased(int mouseX, int mouseY) {
        boolean changed = this.valueHeld != -1;
        this.valueHeld = -1;
        return changed;
    }

    @Override
    public void render() {
        if (!isVisible) {
            return;
        }

        if (this.valueHeld != -1) {
            int mouseX = Mouse.getX();
            float newValue = (mouseX - posX) * (maxValue - minValue) / 100.0f + minValue;
            if (this.valueHeld == 1) {
                value1 = newValue;
                if (value1 > maxValue) value1 = maxValue;
                else if (value1 < minValue) value1 = minValue;
                if (value1 > value2) value1 = value2;
            }
            else {
                value2 = newValue;
                if (value2 > maxValue) value2 = maxValue;
                else if (value2 < minValue) value2 = minValue;
                if (value2 < value1) value2 = value1;
            }
        }

        CustomFont font = this.getFont();
        font.drawString(settingName + getValueString(), posX, posY, MathUtil.RGBA2Int(255, 255, 255, 255));
        Render2d.rect2(
                posX,
                posY + font.getHeight() + 2,
                100, 1,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );
        Render2d.rect(
                posX + (value1 - minValue) * 100 / (maxValue - minValue),
                posY + font.getHeight() + 2,
                posX + (value2 - minValue) * 100 / (maxValue - minValue),
                posY + font.getHeight() + 3,
                getColor2()
        );
        Render2d.circle(
                posX + (value1 - minValue) * 100 / (maxValue - minValue),
                posY + font.getHeight() + 3,
                3, 20,
                getColor1()
        );
        Render2d.circle(
                posX + (value2 - minValue) * 100 / (maxValue - minValue),
                posY + font.getHeight() + 3,
                3, 20,
                getColor1()
        );
    }

    @Override
    public String toString() {
        return roundTo2(this.value1) + ".." + roundTo2(this.value2);
    }

    @Override
    public boolean fromString(String str) {
        String[] values = str.split("\\.\\.");
        if (values.length != 2) {
            return false;
        }
        String valueS1 = values[0];
        String valueS2 = values[1];
        try {
            this.value1 = Float.parseFloat(valueS1);
            this.value2 = Float.parseFloat(valueS2);
        } catch (NumberFormatException e) {
            return false;
        }

        return true;
    }
}