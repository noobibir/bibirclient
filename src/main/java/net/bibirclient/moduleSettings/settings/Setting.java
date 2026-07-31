package net.bibirclient.moduleSettings.settings;

import net.bibirclient.ui.customFont.CustomFont;
import net.minecraft.client.Minecraft;
import net.bibirclient.BibirClient;

public abstract class Setting {
    protected final Minecraft mc = BibirClient.INSTANCE.getMC();
    protected final String settingName;
    public boolean isVisible;

    protected float posX;
    protected float posY;

    public Setting(String settingName) {
        this.settingName = settingName;
        isVisible = true;
    }

    public String getSettingName() {
        return settingName;
    }

    public abstract void render();

    public abstract int getSettingHeight();

    public void move(float posX, float posY) {
        this.posX = posX;
        this.posY = posY;
    }

    public abstract boolean mouseClicked(int mouseX, int mouseY);

    public abstract boolean mouseReleased(int mouseX, int mouseY);

    protected CustomFont getFont() {
        return BibirClient.INSTANCE.getClickGUI().getFont();
    }

    protected int getColor1() {
        return BibirClient.INSTANCE.getClickGUI().color1;
    }

    protected int getColor2() {
        return BibirClient.INSTANCE.getClickGUI().color2;
    }

    public float getPosX() {
        return posX;
    }

    public float getPosY() {
        return posY;
    }

    /* returns false if value failed to load*/
    public abstract boolean fromString(String str);
    public abstract String toString();
}
