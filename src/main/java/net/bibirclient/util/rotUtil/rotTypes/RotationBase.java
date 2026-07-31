package net.bibirclient.util.rotUtil.rotTypes;

import net.bibirclient.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.bibirclient.BibirClient;

public abstract class RotationBase {
    protected float currentYaw;
    protected float currentPitch;
    protected float targetYaw;
    protected float targetPitch;
    public boolean fixVelocity;
    private boolean fixGCD;
    public int id;
    private final int priority;
    protected Minecraft mc;

    public RotationBase(float targetYaw, float targetPitch, boolean fixVelocity, boolean fixGCD, int priority) {
        this.targetYaw = targetYaw;
        this.targetPitch = targetPitch;
        this.fixVelocity = fixVelocity;
        this.fixGCD = fixGCD;
        this.priority = priority;
        mc = BibirClient.INSTANCE.getMC();
        currentYaw = mc.thePlayer.rotationYaw;
        currentPitch = mc.thePlayer.rotationPitch;
        id = (int) (Math.random() * 1000000);
    }

    public float getCurrentYaw() {
        if (fixGCD) {
            return MathUtil.fixGCD(this.currentYaw, mc.gameSettings.mouseSensitivity);
        }
        return currentYaw;
    }
    public float getCurrentPitch() {
        if (fixGCD) {
            return MathUtil.fixGCD(this.currentPitch, mc.gameSettings.mouseSensitivity);
        }
        return currentPitch;
    }
    public void updateRotation() {}
    public void setTargetYaw(float yaw) {
        targetYaw = yaw;
    }
    public void setTargetPitch(float pitch) {
        targetPitch = pitch;
    }
    public boolean isFinished() {
        return true;
    }
    public int getPriority() {
        return priority;
    }
    public void setAngles(float yaw, float pitch) {
        this.currentYaw = yaw;
        this.currentPitch = pitch;
    }
}
