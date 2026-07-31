package net.bibirclient.util.rotUtil.rotTypes;

import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.util.PerlinNoiseGen;
import net.minecraft.util.MathHelper;

public class LinearRots extends RotationBase {
    private final FloatRangeSetting yawSpeed;
    private final FloatRangeSetting pitchSpeed;
    private final FloatRangeSetting randomizeYaw;
    private final FloatRangeSetting randomizePitch;
    public LinearRots(FloatRangeSetting yawSpeed,
                      FloatRangeSetting pitchSpeed,
                      FloatRangeSetting randomizeYaw,
                      FloatRangeSetting randomizePitch,
                      float targetYaw, float targetPitch,
                      BooleanSetting fixVelocity,
                      BooleanSetting fixGCD,
                      IntSetting priority) {
        super(targetYaw, targetPitch, fixVelocity.getValue(), fixGCD.getValue(), priority.getValue());

        this.randomizeYaw = randomizeYaw;
        this.randomizePitch = randomizePitch;
        this.yawSpeed = yawSpeed;
        this.pitchSpeed = pitchSpeed;
    }

    @Override
    public void updateRotation() {
        updateYaw();
        updatePitch();
    }

    public void updateYaw() {
        float newYawSpeed = yawSpeed.getRandomBetween();
        float yawMod = MathHelper.wrapAngleTo180_float(currentYaw);

        float diff = (yawMod - targetYaw) % 360;
        if (diff < 0) diff += 360;

        float distance;
        if (diff < 180) {
            distance = -Math.min(diff, newYawSpeed);
        }
        else {
            distance = Math.min(360 - diff, newYawSpeed);
        }

        currentYaw += distance;
        currentYaw += randomizeYaw.getRandomBetween();
    }

    public void updatePitch() {
        float newPitchSpeed = pitchSpeed.getRandomBetween();

        float distance;
        if (currentPitch < targetPitch) {
            if (targetPitch - currentPitch > newPitchSpeed) {
                distance = newPitchSpeed;
            } else {
                distance = targetPitch - currentPitch;
            }
        }
        else {
            if (currentPitch - targetPitch > newPitchSpeed) {
                distance = -newPitchSpeed;
            } else {
                distance = targetPitch - currentPitch;
            }
        }

        currentPitch += distance;
        currentPitch += randomizePitch.getRandomBetween();
        currentPitch = MathHelper.clamp_float(currentPitch, -90, 90);
    }

    @Override
    public boolean isFinished() {
        return Math.abs(MathHelper.wrapAngleTo180_float(currentYaw - targetYaw)) < 0.0000001F &&
                Math.abs(MathHelper.wrapAngleTo180_float(currentPitch - targetPitch)) < 0.0000001F;
    }
}
