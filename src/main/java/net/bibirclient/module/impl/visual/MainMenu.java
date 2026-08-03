package net.bibirclient.module.impl.visual;

import net.bibirclient.BibirVariables;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.ui.mainmenu.BivirCircle;
import net.bibirclient.ui.mainmenu.Fish;
import net.bibirclient.ui.mainmenu.WavingBivirs;

@ModuleInfo(
        name="MainMenu",
        description="",
        category= Category.Visual
)
public class MainMenu extends Module {
    public MainMenu() {
        settings.addSetting("mode", new ChoiceSetting("mode",
                new String[]{"waving-bivirs", "bivir-circle", "fish", "none"},
                "waving-bivirs"
        ));
    }

    private void updateMode() {
        String mode = ((ChoiceSetting) settings.get().get("mode")).getValue();
        switch(mode) {
            case "waving-bivirs":
                BibirVariables.mainMenu = WavingBivirs.class;
                break;
            case "fish":
                BibirVariables.mainMenu = Fish.class;
                break;
            case "bivir-circle":
                BibirVariables.mainMenu = BivirCircle.class;
                break;
            case "none":
            default:
                BibirVariables.mainMenu = null;
                break;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        updateMode();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.mainMenu = null;
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updateMode();
    }
}
