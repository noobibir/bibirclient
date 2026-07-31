package net.bibirclient.module.impl.misc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;

@ModuleInfo(
        name="Teams",
        description = "prevents killaura from attacking teammates",
        category = Category.Misc
)
public class Teams extends Module {
    public Teams() {
        settings.addSetting("mode", new ChoiceSetting("mode", new String[] {
                "armorHelmet", "armorChestplate", "armorLeggings", "armorBoots"
        }, "armorHelmet"));
    }

    public boolean isTeam(Entity entity) {
        if (!this.toggled) {
            return false;
        }

        if (!(entity instanceof EntityPlayer)) {
            return false;
        }
        EntityPlayer ep = (EntityPlayer) entity;
        String mode = ((ChoiceSetting) settings.get().get("mode")).getValue();

        int slot = -1; // will not crash since mode cannot be any other value

        if (mode.equals("armorHelmet")) slot = 3;
        else if (mode.equals("armorChestplate")) slot = 2;
        else if (mode.equals("armorLeggings")) slot = 1;
        else if (mode.equals("armorBoots")) slot = 0;

        ItemStack armor1 = ep.getCurrentArmor(slot);
        ItemStack armor2 = mc.thePlayer.getCurrentArmor(slot);

        if (armor1 == null || armor2 == null) {
            return armor1 == armor2;
        }

        return armor1.getIsItemStackEqual(armor2);
    }
}
