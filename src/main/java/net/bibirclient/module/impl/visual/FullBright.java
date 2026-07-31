package net.bibirclient.module.impl.visual;


import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;

@ModuleInfo(
        name = "FullBright",
        description = "makes everything brighter",
        category = Category.Visual
)
public class FullBright extends Module {

    private float oldGamma;

    public FullBright() {
        settings.addSetting("gamma", new IntSetting("new gamma", 3, 0, 15));
    }

    @Override
    public void onEnable() {
        oldGamma = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = ((IntSetting) settings.get().get("gamma")).getValue();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        mc.gameSettings.gammaSetting = oldGamma;
        super.onDisable();
    }
}