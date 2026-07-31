package net.bibirclient.module.impl.movement;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.impl.movement.flyModes.*;
import net.bibirclient.module.impl.movement.speedModes.IntaveSpeed;
import net.bibirclient.module.impl.movement.speedModes.LowHopSpeed;
import net.bibirclient.module.impl.movement.speedModes.SimpleSpeed;
import net.bibirclient.module.impl.movement.speedModes.SpeedMode;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;

@ModuleInfo(
        name = "Speed",
        description = "",
        category = Category.Movement
)
public class Speed extends Module {
    private final SimpleSpeed simpleSpeed;
    private final LowHopSpeed lowHopSpeed;
    private final IntaveSpeed intaveSpeed;

    public Speed() {
        settings.addSetting("mode", new ChoiceSetting("speed mode", new String[] {
                "simple", "lowhop", "intave"
        }, "simple"));
        simpleSpeed = new SimpleSpeed(mc, this);
        lowHopSpeed = new LowHopSpeed(mc, this);
        intaveSpeed = new IntaveSpeed(mc, this);

        settings.addSetting("speedSettings", simpleSpeed.settings);
    }

    private SpeedMode getSelectedSpeed() {
        String mode = get("mode", ChoiceSetting.class).getValue();
        switch (mode) {
            case "simple":
                return simpleSpeed;
            case "lowhop":
                return lowHopSpeed;
            case "intave":
                return intaveSpeed;
            default:
                return null;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        SpeedMode selectedSpeed = getSelectedSpeed();
        if (selectedSpeed != null) {
            selectedSpeed.onEnable();
        }
    }

    @Override
    public void onDisable() {
        SpeedMode selectedSpeed = getSelectedSpeed();
        if (selectedSpeed != null) {
            selectedSpeed.onDisable();
        }
        super.onDisable();
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY) {
        super.mouseClicked(mouseX, mouseY);

        SpeedMode selectedSpeed = getSelectedSpeed();
        if (selectedSpeed != null) {
            settings.addSetting("speedSettings", selectedSpeed.settings);
        }
        updSettingsPos();
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;
        SpeedMode selectedSpeed = getSelectedSpeed();
        if (selectedSpeed != null) {
            selectedSpeed.tick();
        }
    }

    @Subscribe
    public void onPacket (EventPacket e) {
        if (e.isCancelled()) return;
        SpeedMode selectedSpeed = getSelectedSpeed();
        if (selectedSpeed != null) {
            selectedSpeed.packet(e);
        }
    }
}
