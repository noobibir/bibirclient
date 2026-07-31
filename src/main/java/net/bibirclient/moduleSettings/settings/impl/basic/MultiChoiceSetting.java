package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;

public class MultiChoiceSetting extends Setting {
    private boolean[] value;
    private final String[] pValues;
    private boolean isOpened = false;
    private float checkboxPosX;

    public MultiChoiceSetting (String name, String[] possibleValues, boolean[] defaultValues) {
        super(name);
        if (possibleValues.length != defaultValues.length) {
            throw new IllegalStateException("length of possible values doesn't match length of default values");
        }
        this.value = defaultValues;
        this.pValues = possibleValues;
    }

    public boolean[] getValue() {
        return value;
    }

    public String[] getpValues() {
        return pValues;
    }

    @Override
    public int getSettingHeight() {
        if (isVisible) {
            int fontHeight = getFont().getHeight();
            return isOpened ? (pValues.length + 1) * fontHeight : fontHeight;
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
            mouseX < checkboxPosX + font.getHeight() &&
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
                value[i] = !value[i];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(int mouseX, int mouseY) {
        return false;
    }

    @Override
    public void render() {
        if (!isVisible) {
            return;
        }

        CustomFont font = this.getFont();
        checkboxPosX = posX + font.getStringWidth(settingName + " ");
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
                    getColor2()
            );
            for (int i = 0; i < pValues.length; i++) {
                String pValue = pValues[i];
                int color;
                if (value[i]) {
                    color = getColor1();
                }
                else {
                    color = MathUtil.RGBA2Int(255, 255, 255, 255);
                }
                font.drawString(
                        pValue,
                        posX + 2,
                        posY + (i + 1) * font.getHeight(),
                        color
                );
            }
        }
    }

    @Override
    public String toString() {
        String s = "";
        for (int i = 0; i < value.length; i ++) {
            boolean v = value[i];
            if (v) s += "1";
            else s += "0";

            if (i != value.length - 1) s += "|";
        }
        return s;
    }

    @Override
    public boolean fromString(String str) {
        String[] newValueS = str.split("\\|");

        if (newValueS.length != this.value.length) return false;
        for (int i = 0; i < newValueS.length; i ++) {
            if (newValueS[i].equals("0")) {
                value[i] = false;
            }
            else if (newValueS[i].equals("1")) {
                value[i] = true;
            }
            else {
                return false;
            }
        }
        return true;
    }
}