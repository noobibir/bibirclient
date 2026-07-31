package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;
import org.lwjgl.input.Mouse;

public class IntRangeSetting extends Setting {
    private int value1;
    private int value2;
    private final int maxValue;
    private final int minValue;
    private int valueHeld = -1;

    public IntRangeSetting (
            String settingName,
            int value1,
            int value2,
            int minValue,
            int maxValue
    ) {
        super(settingName);
        this.value1 = value1;
        this.value2 = value2;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public int getMinValue() {
        return minValue;
    }

    public int getMaxValue() {
        return maxValue;
    }

    public int getValue1() {
        return value1;
    }

    public int getValue2() {
        return value2;
    }

    public int getRandomBetween() {
        return (int) (Math.random() * (value2 - value1) + value1);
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

    public void setValue1(int value1) {
        this.value1 = value1;
    }

    public void setValue2(int value2) {
        this.value2 = value2;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        if (!isVisible) {
            return false;
        }

        CustomFont font = getFont();
        if (mouseX > posX &&
            mouseY > posY + font.getHeight() &&
            mouseX < posX + 100 &&
            mouseY < posY + font.getHeight() + 6
        ) {
            int newValue = Math.round((mouseX - posX) * (maxValue - minValue) / 100.0f) + minValue;

            if (newValue <= value1) {
                this.valueHeld = 1;
            }
            else if (newValue >= value2){
                this.valueHeld = 2;
            }
            else {
                if (Math.abs(newValue - value1) < Math.abs(newValue - value2)) {
                    this.valueHeld = 1;
                } else {
                    this.valueHeld = 2;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(int mouseX, int mouseY) {
        boolean changed = valueHeld != -1;
        this.valueHeld = -1;
        return changed;
    }

    private String getValueString() {
        return ": " + value1 + "-" + value2;
    }

    public void render() {
        if (!isVisible) {
            return;
        }

        if (this.valueHeld != -1) {
            int mouseX = Mouse.getX();
            int newValue = Math.round((mouseX - posX) * (maxValue - minValue) / 100.0f) + minValue;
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
                posX + (value1 - minValue) * 100.0f / (maxValue - minValue),
                posY + font.getHeight() + 2,
                posX + (value2 - minValue) * 100.0f / (maxValue - minValue),
                posY + font.getHeight() + 3,
                getColor2()
        );
        Render2d.circle(
                posX + (value1 - minValue) * 100.0f / (maxValue - minValue),
                posY + font.getHeight() + 3,
                3, 20,
                getColor1()
        );
        Render2d.circle(
                posX + (value2 - minValue) * 100.0f / (maxValue - minValue),
                posY + font.getHeight() + 3,
                3, 20,
                getColor1()
        );
    }

    @Override
    public String toString() {
        return value1 + ".." + value2;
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
            this.value1 = Integer.parseInt(valueS1);
            this.value2 = Integer.parseInt(valueS2);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}