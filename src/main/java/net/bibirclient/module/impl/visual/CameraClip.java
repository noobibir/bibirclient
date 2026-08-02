package net.bibirclient.module.impl.visual;

import net.bibirclient.BibirVariables;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;

@ModuleInfo(
        name="CameraClip",
        category= Category.Visual,
        description=""
)
public class CameraClip extends Module {
    @Override
    public void onEnable() {
        super.onEnable();
        BibirVariables.cameraClip = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.cameraClip = false;
    }
}
