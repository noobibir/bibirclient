package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;

import java.util.Arrays;

public class ChoiceSetting extends Setting {
    private String value;
    private final String[] pValues;
    private boolean isOpened = false;

    public ChoiceSetting (String name, String[] possibleValues, String defaultValue) {
        super(name);
        this.value = defaultValue;
        this.pValues = possibleValues;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String[] getpValues() {
        return pValues;
    }

    @Override
    public int getSettingHeight() {
        int fontHeight = getFont().getHeight();
        if (isVisible) {
            return isOpened ? (pValues.length + 1) * fontHeight : (fontHeight + 1);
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
        if (mouseX > posX &&
            mouseY > posY &&
            mouseX < posX + font.getStringWidth(settingName) &&
            mouseY < posY + font.getHeight()
        ) {
            isOpened = !isOpened;
            return false;
        }

        if (!isOpened) {
            return false;
        }
        for (int i = 0; i < pValues.length; i++) {
            String pValue = pValues[i];
            if (mouseX > posX + 2 &&
                mouseX < posX + 2 + font.getStringWidth(pValue) &&
                mouseY > posY + font.getHeight() * (i + 1) &&
                mouseY < posY + font.getHeight() * (i + 2)) {
                value = pValue;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(int mouseX, int mouseY) {
        return false;
    }

    public void render() {
        if (!isVisible) {
            return;
        }

        CustomFont font = this.getFont();
        font.drawString(
                settingName + (isOpened ? " V" : " >"),
                posX,
                posY,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );
        if (isOpened) {
            Render2d.rect2(
                    posX,
                    posY + font.getHeight(),
                    1,
                    font.getHeight() * pValues.length,
                    getColor1()
            );
            for (int i = 0; i < pValues.length; i++) {
                String pValue = pValues[i];
                int color;
                if (pValue.equals(value)) {
                    color = getColor1();
                }
                else {
                    color = MathUtil.RGBA2Int(255, 255, 255, 255);
                }
                font.drawString(
                        pValue,
                        posX + 3,
                        posY + (i + 1) * font.getHeight(),
                        color
                );
            }
        }
    }

    @Override
    public String toString() {
        return this.value;
    }

    @Override
    public boolean fromString(String str) {
        if (Arrays.asList(pValues).contains(str)) {
            this.value = str;
            return true;
        }
        else {
            return false;
        }
    }
}