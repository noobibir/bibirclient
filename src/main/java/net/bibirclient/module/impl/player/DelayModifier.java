package net.bibirclient.module.impl.player;

import net.bibirclient.BibirVariables;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;

@ModuleInfo(
        name="DelayModifier",
        category= Category.Player,
        description=""
)
public class DelayModifier extends Module {
    public DelayModifier() {
        settings.addSetting("rightClick", new IntSetting("right click delay", 4, 0, 4));
        settings.addSetting("jump", new IntSetting("jump delay", 10, 0, 10));
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        BibirVariables.rightClickDelay = get("rightClick", IntSetting.class).getValue();
        BibirVariables.jumpDelay = get("jump", IntSetting.class).getValue();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        BibirVariables.rightClickDelay = get("rightClick", IntSetting.class).getValue();
        BibirVariables.jumpDelay = get("jump", IntSetting.class).getValue();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.rightClickDelay = 4;
        BibirVariables.jumpDelay = 10;
    }
}
