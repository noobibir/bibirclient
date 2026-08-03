package net.bibirclient.module;

import me.zero.alpine.listener.Subscriber;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.minecraft.client.Minecraft;
import net.bibirclient.event.impl.EventModuleToggle;
import net.bibirclient.BibirClient;
import net.bibirclient.moduleSettings.ModuleSettings;
import net.bibirclient.moduleSettings.settings.Setting;
import org.apache.commons.lang3.Validate;

public abstract class Module implements Subscriber {
    protected boolean toggled;
    private final String name, description;
    private final Category category;
    public int totalSettingsHeight;
    public int scroll;
    protected ModuleSettings settings = new ModuleSettings();
    private int key;
    protected final Minecraft mc = BibirClient.INSTANCE.getMC();
    private float posX, posY;

    public Module() {
        ModuleInfo info = getClass().getAnnotation(ModuleInfo.class);
        Validate.notNull(info, "wrong annotation exception");

        this.name = info.name();
        this.description = info.description();
        this.category = info.category();
    }
    public void calculateTotalSettingsHeight() {
        totalSettingsHeight = 0;
        for (Setting s : settings.get().values()) {
            totalSettingsHeight += s.getSettingHeight();
        }
    }
    public void onEnable() {
        BibirClient.BUS.subscribe(this);
    }
    public void onDisable() {
        BibirClient.BUS.unsubscribe(this);
    }
    public void onToggle() {
        BibirClient.BUS.post(new EventModuleToggle(toggled, this));
    }
    public void toggle() {
        toggled = !toggled;
        onToggle();
        if (toggled) onEnable();
        else onDisable();
    }
    public void onConfigLoad() {}
    public void onSettingChanged() {
        for (Setting s : this.settings.get().values()) {
            if (s instanceof CategorySetting) {
                ((CategorySetting) s).onSettingChanged();
            }
        }
    }
    public <T extends Setting> T get(String name, Class<T> settingClass) {
        Setting s = settings.get().get(name);
        return settingClass.cast(s);
    }
    public int getKey() {
        return key;
    }
    public String getName() {
        return name;
    }
    public Category getCategory() {
        return category;
    }
    public String getDescription() {
        return description;
    }
    public void setKey(int key) {
        this.key = key;
    }
    public boolean isToggled() {
        return toggled;
    }
    public void setToggled(boolean toggled) {
        this.toggled = toggled;
    }
    public void renderSettings() {
        for (Setting s : this.settings.get().values()) {
            s.render();
        }
    }
    public void mouseClicked(int mouseX, int mouseY) {
        boolean changed = false;
        for (Setting s : settings.get().values()) {
            if (s.mouseClicked(mouseX, mouseY)) {
                changed = true;
            }
        }
        if (changed) {
            onSettingChanged();
            updSettingsPos();
        }
    }
    public void mouseReleased(int mouseX, int mouseY) {
        boolean changed = false;
        for (Setting s : settings.get().values()) {
            if (s.mouseReleased(mouseX, mouseY)) {
                changed = true;
            }
        }
        if (changed) {
            onSettingChanged();
            updSettingsPos();
        }
    }
    public void move(float newx, float newy) {
        this.posX = newx;
        this.posY = newy;

        float y = newy;
        for (Setting s : this.settings.get().values()) {
            s.move(newx, y);
            y += s.getSettingHeight();
        }
    }
    protected void updSettingsPos() {
        move(posX, posY);
        calculateTotalSettingsHeight();
    }
    public float getPosX() {
        return posX;
    }
    public float getPosY() {
        return posY;
    }
}