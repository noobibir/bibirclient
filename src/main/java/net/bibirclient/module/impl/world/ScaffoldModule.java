package net.bibirclient.module.impl.world;

import net.bibirclient.module.impl.world.scaffold.ReverseYaw;
import net.bibirclient.module.impl.world.scaffold.ScaffoldMode;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.util.rotUtil.RotationManager;
import net.bibirclient.BibirClient;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;

@ModuleInfo(
        name = "Scaffold",
        description = "bridges for you",
        category = Category.World
)
public class ScaffoldModule extends Module {
    private RotationManager rotManager;
    private final ReverseYaw reverseYaw;
    private ScaffoldMode mode;

    public ScaffoldModule() {
        settings.addSetting("mode", new ChoiceSetting("mode", new String[]{"reverseYaw"}, "reverseYaw"));
        reverseYaw = new ReverseYaw(this);
        mode = reverseYaw;
        updateSettings();
    }

    private void updateSettings() {
        settings.addSetting("modeSettings", mode.settings);
    }

    @Override
    public void onConfigLoad() {
        updateSettings();
    }

    public RotationManager getRotManager() {
        return rotManager;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY) {
        String mode1 = ((ChoiceSetting) settings.get().get("mode")).getValue();
        super.mouseClicked(mouseX, mouseY);
        String mode2 = ((ChoiceSetting) settings.get().get("mode")).getValue();
        if (!mode1.equals(mode2)) {
            updateSettings();
        }
        this.updSettingsPos();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        rotManager = BibirClient.INSTANCE.getRotationManager();
        mode.enable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        mode.disable();
    }
}