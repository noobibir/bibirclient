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
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;

@ModuleInfo(
        name = "Fly",
        description = "",
        category = Category.Movement
)
public class Fly extends Module {
    private final SimpleFly simpleFly;
    private final MotionFly motionFly;
    private final KaizenFly kaizenFly;
    private final AirPlaceFly airPlaceFly;
    private final PolarBoatFly polarBoatFly;
    private final IntaveGlideFly intaveGlideFly;

    public Fly() {
        settings.addSetting("flyMode", new ChoiceSetting("fly mode", new String[]{
                "simple", "motion", "kaizen", "airPlace", "polarBoat", "intaveGlide"
        }, "simple"));

        simpleFly = new SimpleFly(mc, this);
        motionFly = new MotionFly(mc, this);
        kaizenFly = new KaizenFly(mc, this);
        airPlaceFly = new AirPlaceFly(mc, this);
        polarBoatFly = new PolarBoatFly(mc, this);
        intaveGlideFly = new IntaveGlideFly(mc, this);

        settings.addSetting("flySettings", simpleFly.settings);
    }

    private FlyMode getSelectedFly() {
        String flyMode = ((ChoiceSetting) settings.get().get("flyMode")).getValue();

        switch (flyMode) {
            case "simple":
                return simpleFly;
            case "motion":
                return motionFly;
            case "kaizen":
                return kaizenFly;
            case "airPlace":
                return airPlaceFly;
            case "polarBoat":
                return polarBoatFly;
            case "intaveGlide":
                return intaveGlideFly;
            default:
                return null;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        FlyMode selectedFly = getSelectedFly();
        if (selectedFly != null) {
            selectedFly.onEnable();
        }
    }

    @Override
    public void onDisable() {
        FlyMode selectedFly = getSelectedFly();
        if (selectedFly != null) {
            selectedFly.onDisable();
        }
        super.onDisable();
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        FlyMode selectedFly = getSelectedFly();
        if (selectedFly != null) {
            settings.addSetting("flySettings", selectedFly.settings);
        }
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;
        FlyMode selectedFly = getSelectedFly();
        if (selectedFly != null) {
            selectedFly.tick();
        }
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        if (e.isCancelled()) return;
        FlyMode selectedFly = getSelectedFly();
        if (selectedFly != null) {
            selectedFly.packet(e);
        }
    }
}
