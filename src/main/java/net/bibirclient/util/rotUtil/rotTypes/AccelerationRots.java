package net.bibirclient.util.rotUtil.rotTypes;

import net.minecraft.util.MathHelper;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.PerlinNoiseGen;

public class AccelerationRots extends RotationBase {
    private final FloatRangeSetting startYawSpeed;
    private final FloatRangeSetting startPitchSpeed;
    private final FloatRangeSetting yawAccel;
    private final FloatRangeSetting pitchAccel;
    private final boolean perlinNoise;

    private final PerlinNoiseGen perlinNoiseGen;
    private int time;

    private float yawMod;
    private float currentYawSpeed;
    private float currentPitchSpeed;

    public AccelerationRots(
            FloatRangeSetting startYawSpeed,
            FloatRangeSetting startPitchSpeed,
            FloatRangeSetting yawAccel,
            FloatRangeSetting pitchAccel,
            BooleanSetting accelPerlinNoise,
            float targetYaw,
            float targetPitch,
            BooleanSetting fixVelocity,
            BooleanSetting fixGCD,
            IntSetting priority
    ) {
        super(targetYaw, targetPitch, fixVelocity.getValue(), fixGCD.getValue(), priority.getValue());
        this.startYawSpeed = startYawSpeed;
        this.startPitchSpeed = startPitchSpeed;
        this.yawAccel = yawAccel;
        this.pitchAccel = pitchAccel;
        this.perlinNoise = accelPerlinNoise.getValue();
        perlinNoiseGen = new PerlinNoiseGen();

        currentYawSpeed = startYawSpeed.getRandomBetween();
        currentPitchSpeed = startPitchSpeed.getRandomBetween();
    }

    @Override
    public void updateRotation() {
        updateYaw();
        updatePitch();
        if (perlinNoise) {
            time ++;
        }
        if (isFinished()) {
            currentYawSpeed = startYawSpeed.getRandomBetween();
            currentPitchSpeed = startPitchSpeed.getRandomBetween();
        }
    }

    private void updateYaw() {
        if (perlinNoise) {
            double noiseValue = (perlinNoiseGen.noise(time, 0) + 1) / 2;
            currentYawSpeed += (float) noiseValue * (yawAccel.getMaxValue() - yawAccel.getMinValue()) + yawAccel.getMinValue();
        } else {
            currentYawSpeed += yawAccel.getRandomBetween();
        }

        yawMod = MathHelper.wrapAngleTo180_float(currentYaw);

        float diff = (yawMod - targetYaw) % 360;
        if (diff < 0) diff += 360;

        if (diff < 180) {
            currentYaw -= Math.min(diff, currentYawSpeed);
        }
        else {
            currentYaw += Math.min(360 - diff, currentYawSpeed);
        }
    }

    private void updatePitch() {
        if (perlinNoise) {
            double noiseValue = (perlinNoiseGen.noise(0, time) + 1) / 2;
            currentPitchSpeed += (float) noiseValue * (pitchAccel.getMaxValue() - pitchAccel.getMinValue()) + pitchAccel.getMinValue();
        }
        else {
            currentPitchSpeed += pitchAccel.getRandomBetween();
        }

        if (currentPitch > targetPitch) {
            if (currentPitch - targetPitch > currentPitchSpeed) {
                currentPitch -= currentPitchSpeed;
            }
            else {
                currentPitch = targetPitch;
            }
        }
        if (targetPitch > currentPitch) {
            if (targetPitch - currentPitch > currentPitchSpeed) {
                currentPitch += currentPitchSpeed;
            }
            else {
                currentPitch = targetPitch;
            }
        }
    }

    @Override
    public boolean isFinished() {
        return Math.abs(MathHelper.wrapAngleTo180_float(currentYaw - targetYaw)) < 0.0000001D &&
                Math.abs(MathHelper.wrapAngleTo180_float(currentPitch - targetPitch)) < 0.0000001D;
    }
}
