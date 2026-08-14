package net.bibirclient.module.impl.misc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;

@ModuleInfo(
        name="AntiBot",
        description = "prevents killaura from attacking bots",
        category = Category.Misc
)
public class AntiBot extends Module {
    public AntiBot() {
        settings.addSetting("mode", new ChoiceSetting("mode", new String[] {
                "armor",
                "team"
        }, "armor"));
    }

    public boolean isBot(Entity entity) {
        if (!this.toggled) {
            return false;
        }

        if (!(entity instanceof EntityPlayer)) {
            return false;
        }
        EntityPlayer ep = (EntityPlayer) entity;
        String mode = ((ChoiceSetting) settings.get().get("mode")).getValue();
        if (mode.equals("team")) {
            if (ep.getTeam() == null) return false;
            return ep.getTeam().getRegisteredName().toLowerCase().contains("npc");
        }else if (mode.equals("armor")) {
            ItemStack armor1 = ep.getCurrentArmor(0);
            ItemStack armor2 = ep.getCurrentArmor(0);
            ItemStack armor3 = ep.getCurrentArmor(0);
            ItemStack armor4 = ep.getCurrentArmor(0);

            return armor1 == null &&
                    armor2 == null &&
                    armor3 == null &&
                    armor4 == null;
        }

        return false;
    }
}
