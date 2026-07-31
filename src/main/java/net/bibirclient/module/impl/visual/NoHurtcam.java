package net.bibirclient.module.impl.visual;

import net.bibirclient.BibirVariables;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;

@ModuleInfo(
        name="NoHurtcam",
        description="disables hurt cam animation",
        category= Category.Visual
)
public class NoHurtcam extends Module {
    @Override
    public void onEnable() {
        super.onEnable();
        BibirVariables.noHurtcam = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.noHurtcam = false;
    }
}
