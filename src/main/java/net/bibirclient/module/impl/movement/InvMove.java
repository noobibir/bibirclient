package net.bibirclient.module.impl.movement;

import net.bibirclient.BibirVariables;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;

@ModuleInfo(
        name="InvMove",
        description="",
        category= Category.Movement
)
public class InvMove extends Module {
    @Override
    public void onConfigLoad() {
        BibirVariables.allowInvMove = this.isToggled();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        BibirVariables.allowInvMove = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.allowInvMove = false;
    }
}
