package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.rotUtil.rotTypes.AccelerationRots;
import net.bibirclient.util.rotUtil.rotTypes.LinearRots;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;

public class RotationSetting extends CategorySetting {
    public RotationSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("rotationMode", new ChoiceSetting("rotation mode",
                        new String[] {"linear", "acceleration1"}, "linear"))

                .add("linearRotYawSpeed", new FloatRangeSetting("rot yaw speed", 40, 50, 0.1f, 180))
                .add("linearRotPitchSpeed", new FloatRangeSetting("rot pitch speed", 40, 50, 0.1f, 180))

                .add("accel1startYawSpeed", new FloatRangeSetting("starting yaw speed", 15, 20, 0.1f, 180f))
                .add("accel1startPitchSpeed", new FloatRangeSetting("starting pitch speed", 5, 10, 0.1f, 180f))
                .add("accel1yawAccel", new FloatRangeSetting("yaw accel", 10, 20, 0.1f, 180f))
                .add("accel1pitchAccel", new FloatRangeSetting("pitch accel", 20, 25, 0.1f, 180f))
                .add("accel1perlinNoise", new BooleanSetting("perlin noise", false))

                .add("randomYaw", new FloatRangeSetting("randomize yaw", 0, 0, -10, 10))
                .add("randomPitch", new FloatRangeSetting("randomize pitch", 0, 0, -10, 10))
//                .add("overshoot", new CategorySetting("overshoot", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
//                        .add("yaw", new BooleanSetting("overshoot yaw rotation", false))
//                        .add("pitch", new BooleanSetting("overshoot pitch rotation", false))
//                        .add("minDistYaw", new FloatSetting("minimum distance yaw", 50, 0, 180))
//                        .add("minDistPitch", new FloatSetting("minimum distance pitch", 30, 0, 180))
//                        .add("factorYaw", new FloatSetting("factor yaw", 0.1f, 0, 1))
//                        .add("factorPitch", new FloatSetting("factor pitch", 0.1f, 0, 1))
//                        .getMap()
//                ))
                .add("priority", new IntSetting("priority", 0, 0, 5))
                .add("moveFix", new BooleanSetting("move fix", true))
                .add("gcdFix", new BooleanSetting("gcd fix", true))

                .getMap()
        );

        this.get().get("accel1startYawSpeed").isVisible = false;
        this.get().get("accel1startPitchSpeed").isVisible = false;
        this.get().get("accel1yawAccel").isVisible = false;
        this.get().get("accel1pitchAccel").isVisible = false;
        this.get().get("accel1perlinNoise").isVisible = false;
    }

    private void updateSettings() {
        Setting linearRotYawSpeed =      this.get().get("linearRotYawSpeed");
        Setting linearRotPitchSpeed =    this.get().get("linearRotPitchSpeed");

        Setting accel1startYawSpeed =    this.get().get("accel1startYawSpeed");
        Setting accel1startPitchSpeed =  this.get().get("accel1startPitchSpeed");
        Setting accel1yawAccel =         this.get().get("accel1yawAccel");
        Setting accel1pitchAccel =       this.get().get("accel1pitchAccel");
        Setting accel1perlinNoise =      this.get().get("accel1perlinNoise");

        ChoiceSetting rotationMode = (ChoiceSetting) this.get().get("rotationMode");
        boolean linearEnabled = rotationMode.getValue().equals("linear");
        boolean accel1Enabled = rotationMode.getValue().equals("acceleration1");

        linearRotYawSpeed.isVisible = linearEnabled;
        linearRotPitchSpeed.isVisible = linearEnabled;

        accel1startYawSpeed.isVisible = accel1Enabled;
        accel1startPitchSpeed.isVisible = accel1Enabled;
        accel1yawAccel.isVisible = accel1Enabled;
        accel1pitchAccel.isVisible = accel1Enabled;
        accel1perlinNoise.isVisible = accel1Enabled;

        recalcHeight();
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        boolean changed = super.mouseClicked(mouseX, mouseY);
        if (changed) {
            updateSettings();
        }
        return changed;
    }

    public RotationBase getRotation(float targetYaw, float targetPitch) {
        ChoiceSetting rotationMode = (ChoiceSetting) this.get().get("rotationMode");

        FloatRangeSetting linearRotYawSpeed     = (FloatRangeSetting) this.get().get("linearRotYawSpeed");
        FloatRangeSetting linearRotPitchSpeed   = (FloatRangeSetting) this.get().get("linearRotPitchSpeed");

        FloatRangeSetting accel1startYawSpeed   = (FloatRangeSetting) this.get().get("accel1startYawSpeed");
        FloatRangeSetting accel1startPitchSpeed = (FloatRangeSetting) this.get().get("accel1startPitchSpeed");
        FloatRangeSetting accel1yawAccel        = (FloatRangeSetting) this.get().get("accel1yawAccel");
        FloatRangeSetting accel1pitchAccel      = (FloatRangeSetting) this.get().get("accel1pitchAccel");
        BooleanSetting    accel1perlinNoise     = (BooleanSetting)    this.get().get("accel1perlinNoise");

        FloatRangeSetting randomizeYaw = (FloatRangeSetting) this.get().get("randomYaw");
        FloatRangeSetting randomizePitch = (FloatRangeSetting) this.get().get("randomYaw");
        BooleanSetting fixVelocity = (BooleanSetting) this.get().get("moveFix");
        BooleanSetting fixGCD = (BooleanSetting) this.get().get("gcdFix");
        IntSetting priority = (IntSetting) this.get().get("priority");

        switch (rotationMode.getValue()) {
            case "acceleration1": {
                return new AccelerationRots(
                        accel1startYawSpeed,
                        accel1startPitchSpeed,
                        accel1yawAccel,
                        accel1pitchAccel,
                        accel1perlinNoise,
                        targetYaw,
                        targetPitch,
                        fixVelocity,
                        fixGCD,
                        priority
                );
            }
            case "linear": {
                return new LinearRots(
                        linearRotYawSpeed,
                        linearRotPitchSpeed,
                        randomizeYaw,
                        randomizePitch,
                        targetYaw,
                        targetPitch,
                        fixVelocity,
                        fixGCD,
                        priority
                );
            }
        }
        return null;
    }
}
