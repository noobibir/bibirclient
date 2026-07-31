package net.bibirclient.util.rotUtil;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.event.EventPriority;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import me.zero.alpine.listener.Subscriber;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.event.impl.PostRotTick;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

public class RotationManager implements Subscriber {
    private RotationBase currentRot;
    private final List<RotationBase> rotQueue;

    public RotationManager () {
        currentRot = null;
        rotQueue = new ArrayList<>();
        BibirClient.BUS.subscribe(this);
    }

    private void addRotToQueue(RotationBase rot) {
        rotQueue.add(rot);
        rotQueue.sort((r1, r2) -> r2.getPriority() - r1.getPriority());
    }

    public void addRot(RotationBase rot) {
        if (currentRot == null) {
            currentRot = rot;
        }
        else if (rot.getPriority() > currentRot.getPriority()) {
            rot.setAngles(currentRot.getCurrentYaw(), currentRot.getCurrentPitch());
            addRotToQueue(currentRot);
            currentRot = rot;
        }
        else {
            addRotToQueue(rot);
        }
    }

    public void removeRot(int id) {
        if (currentRot != null && currentRot.id == id) {
            if (!rotQueue.isEmpty()) {
                rotQueue.get(0).setAngles(currentRot.getCurrentYaw(), currentRot.getCurrentPitch());
                currentRot = rotQueue.get(0);
                rotQueue.remove(0);
            }
            else {
                currentRot = null;
            }
        }
        else {
            rotQueue.removeIf(rotQ -> rotQ.id == id);
        }
    }

    public RotationBase getCurrentRot() {
        return currentRot;
    }

    public float[] getStrafe(float oldStrafe, float oldForward) {
        if (currentRot == null || !currentRot.fixVelocity) {
            return new float[] {oldStrafe, oldForward};
        }

        float yaw = BibirClient.INSTANCE.getMC().thePlayer.rotationYaw;
        float realYaw = currentRot.getCurrentYaw();
        float diff = MathHelper.wrapAngleTo180_float(yaw - realYaw);

        float newStrafe = 0, newForward = 0;

        if (diff >= 22.5 && diff < 67.5) {
            newStrafe += oldStrafe;
            newForward += oldForward;
            newStrafe -= oldForward;
            newForward += oldStrafe;
        }
        else if (diff >= 67.5 && diff < 112.5) {
            newStrafe -= oldForward;
            newForward += oldStrafe;
        }
        else if (diff >= 112.5 && diff < 157.5) {
            newStrafe -= oldStrafe;
            newForward -= oldForward;
            newStrafe -= oldForward;
            newForward += oldStrafe;
        }
        else if (diff >= 157.5 || diff <= -157.5) {
            newStrafe -= oldStrafe;
            newForward -= oldForward;
        }
        else if (diff > -157.5 && diff <= -112.5) {
            newStrafe -= oldStrafe;
            newForward -= oldForward;
            newStrafe += oldForward;
            newForward -= oldStrafe;
        }
        else if (diff > -112.5 && diff <= -67.5) {
            newStrafe += oldForward;
            newForward -= oldStrafe;
        }
        else if (diff > -67.5 && diff <= -22.5) {
            newStrafe += oldStrafe;
            newForward += oldForward;
            newStrafe += oldForward;
            newForward -= oldStrafe;
        }
        else {
            newStrafe += oldStrafe;
            newForward += oldForward;
        }

        newForward = MathHelper.clamp_float(newForward, -1, 1);
        newStrafe = MathHelper.clamp_float(newStrafe, -1, 1);

        return new float[] { newStrafe, newForward };
    }

    public Pair<Float, Float> getPlayerServerRotation() {
        RotationBase rot = getCurrentRot();
        if (rot == null) {
            Minecraft mc = BibirClient.INSTANCE.getMC();
            return new Pair<>(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
        } else {
            return new Pair<>(rot.getCurrentYaw(), rot.getCurrentPitch());
        }
    }

    @Subscribe(priority = EventPriority.LOWEST)
    private final Listener<EventTick> onUpdate = new Listener<>((e) -> {
        if (e.getPhase() != EventPhase.PRE) return;

        if (currentRot != null) {
            currentRot.updateRotation();
            BibirClient.BUS.post(new PostRotTick(currentRot));
        }
    });
}
