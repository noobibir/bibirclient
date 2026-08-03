package net.bibirclient.moduleSettings.settings.impl.basic;

import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.util.MathUtil;

import java.util.LinkedHashMap;

public class CategorySetting extends Setting {
    private final LinkedHashMap<String, Setting> settingsIn;
    protected boolean isOpened = false;
    private int totalSettingsHeight = 0;

    public CategorySetting (String name, LinkedHashMap<String, Setting> settingsIn) {
        super(name);
        this.settingsIn = settingsIn;
    }

    public LinkedHashMap<String, Setting> get() {
        return settingsIn;
    }

    @Override
    public int getSettingHeight() {
        if (isVisible) {
            CustomFont fontRenderer = this.getFont();
            return isOpened ? totalSettingsHeight + fontRenderer.getHeight() : fontRenderer.getHeight();
        }
        else {
            return 0;
        }
    }

    protected void recalcHeight() {
        totalSettingsHeight = 0;
        for (Setting s : settingsIn.values()) {
            totalSettingsHeight += s.getSettingHeight();
        }
    }

    @Override
    public void move(float posX, float posY) {
        super.move(posX, posY);
        CustomFont fontRenderer = this.getFont();
        float y = posY + fontRenderer.getHeight();
        for (Setting s : this.settingsIn.values()) {
            s.move(posX + 3, y);
            y += s.getSettingHeight();
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        if (!isVisible) {
            return false;
        }

        CustomFont fontRenderer = this.getFont();
        if (mouseX > posX &&
            mouseY > posY &&
            mouseX < posX + fontRenderer.getStringWidth(settingName) &&
            mouseY < posY + fontRenderer.getHeight()
        ) {
            isOpened = !isOpened;
            return false;
        }

        boolean changed = false;
        if (isOpened) {
            for (Setting s : settingsIn.values()) {
                if (s.mouseClicked(mouseX, mouseY)) {
                    changed = true;
                }
            }
        }

        recalcHeight();
        return changed;
    }

    @Override
    public boolean mouseReleased(int mouseX, int mouseY) {
        if (!isVisible) {
            return false;
        }

        boolean changed = false;
        for (Setting s : settingsIn.values()) {
            if (s.mouseReleased(mouseX, mouseY)) {
                changed = true;
            }
        }

        recalcHeight();
        return changed;
    }

    public void onSettingChanged() {
        for (Setting s : this.settingsIn.values()) {
            if (s instanceof CategorySetting) {
                ((CategorySetting) s).onSettingChanged();
            }
        }
    }

    @Override
    public void render() {
        if (!isVisible) {
            return;
        }

        CustomFont fontRenderer = this.getFont();
        fontRenderer.drawString(
                settingName + (isOpened ? " V" : " >"),
                posX,
                posY,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );
        if (isOpened) {
            Render2d.rect2(
                    posX,
                    posY + fontRenderer.getHeight(),
                    1,
                    totalSettingsHeight,
                    getColor2()
            );
            for (Setting s : settingsIn.values()) {
                s.render();
            }
        }
    }

    @Override
    public String toString() {
        return "";
    }

    @Override
    public boolean fromString(String str) {
        return false;
    }
}