package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;

public class BooleanSetting extends Setting {
    private boolean value;

    public BooleanSetting (String name, boolean value) {
        super(name);
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    @Override
    public int getSettingHeight() {
        if (isVisible) {
            return getFont().getHeight();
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
                mouseX > posX + font.getStringWidth(settingName) + 2 &&
                        mouseY > posY + 1 &&
                        mouseX < posX + font.getStringWidth(settingName) + 32 &&
                        mouseY < posY + 16
        ) {
            value = !value;
            return true;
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
        font.drawString(settingName, posX, posY, MathUtil.RGBA2Int(255, 255, 255, 255));
        int color;
        if (this.value) color = getColor1();
        else color = getColor2();

        float settingNameWidth = font.getStringWidth(settingName);
        Render2d.rectWithSmoothCorners2(
                posX + settingNameWidth + 2,
                posY + 1, 30, 15, 2, 5,
                color, true
        );

        if (this.value) {
            Render2d.rectWithSmoothCorners2(
                    posX + settingNameWidth + 18,
                    posY + 2,
                    13, 13,
                    2, 5,
                    MathUtil.RGBA2Int(255, 255, 255, 255),
                    true
            );
        } else {
            Render2d.rectWithSmoothCorners2(
                    posX + settingNameWidth + 3,
                    posY + 2,
                    13, 13,
                    2, 5,
                    MathUtil.RGBA2Int(255, 255, 255, 255),
                    true
            );
        }
    }

    @Override
    public String toString() {
        return this.value ? "1" : "0";
    }

    @Override
    public boolean fromString(String str) {
        if (str.equals("1")) {
            this.value = true;
            return true;
        }
        else if (str.equals("0")) {
            this.value = false;
            return true;
        }
        else {
            return false;
        }
    }
}