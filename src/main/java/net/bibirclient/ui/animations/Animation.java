package net.bibirclient.ui.animations;

import net.bibirclient.util.MathUtil;
import net.minecraft.client.renderer.GlStateManager;

import java.util.List;

public class Animation {
    private int ticks;
    private final float speed;
    private final List<AnimationFrame> frames;

    public Animation(List<AnimationFrame> frames, float speed) {
        this.frames = frames;
        this.speed = speed;
        ticks = 0;
    }

    public void addFrame(AnimationFrame frame) {
        frames.add(frame);
    }

    public void removeFrame(AnimationFrame frame) {
        frames.remove(frame);
    }

    public void removeFrame(int index) {
        frames.remove(index);
    }

    public void tick() {
        ticks ++;
        if ((ticks + 1) / 20.0f * speed >= frames.size()) {
            ticks = 0;
        }
    }

    public void transform(float partialTicks, boolean swing) {
        if (frames.isEmpty()) {
            return;
        }
        float t1 = (ticks + partialTicks) / 20.0f * speed;
        int frame = (int) Math.floor(t1);
        float t2 = t1 - frame;
        int prevIndex = frame - 1;
        if (prevIndex < 0) prevIndex = frames.size() - 1;

        if (!swing) {
            frame = 0;
            prevIndex = 0;
            t2 = 0;
        }

        AnimationFrame aframe = frames.get(frame);
        AnimationFrame aframePrev = frames.get(prevIndex);

        float posX = MathUtil.lerp(t2, aframePrev.getPosX(), aframe.getPosX());
        float posY = MathUtil.lerp(t2, aframePrev.getPosY(), aframe.getPosY());
        float posZ = MathUtil.lerp(t2, aframePrev.getPosZ(), aframe.getPosZ());
        float rotX = MathUtil.lerp(t2, aframePrev.getRotX(), aframe.getRotX());
        float rotY = MathUtil.lerp(t2, aframePrev.getRotY(), aframe.getRotY());
        float rotZ = MathUtil.lerp(t2, aframePrev.getRotZ(), aframe.getRotZ());

        GlStateManager.translate(posX, posY, posZ);
        GlStateManager.rotate(rotX, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(rotY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(rotZ, 0.0F, 0.0F, 1.0F);
    }
}
