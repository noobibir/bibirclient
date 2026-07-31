package net.bibirclient.module.impl.visual;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.event.EventPriority;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.BibirVariables;
import net.bibirclient.event.impl.Event3D;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.event.impl.PostClientInit;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.render.Render3d;
import net.bibirclient.util.rotUtil.RotationManager;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

@ModuleInfo(
        name="Rotations",
        description = "",
        category = Category.Visual
)
public class Rotations extends Module {
    private RotationManager rotManager;
    private Vec3 aimPos;
    private Vec3 prevAimPos;
    private float prevHeadPitch;
    private float headPitch;

    public Rotations () {
        settings.addSetting("aimPoint", new BooleanSetting("show aim point", true));
        settings.addSetting("aimPointSize", new FloatSetting("aim point size", 0.05f, 0f, 0.5f));

        settings.addSetting("aimPointColorR", new IntSetting("aim point color-r", 255, 0, 255));
        settings.addSetting("aimPointColorG", new IntSetting("aim point color-g", 255, 0, 255));
        settings.addSetting("aimPointColorB", new IntSetting("aim point color-b", 255, 0, 255));
        settings.addSetting("aimPointColorA", new IntSetting("aim point color-a", 255, 0, 255));

        settings.addSetting("f5", new BooleanSetting("rotate head in f5", true));

        BibirClient.BUS.subscribe(this);
    }

    @Subscribe
    Listener<PostClientInit> postClientInitListener = new Listener<>(e -> {
        rotManager = BibirClient.INSTANCE.getRotationManager();
        BibirClient.BUS.unsubscribe(this);
    });

    @Subscribe(priority=EventPriority.HIGHEST)
    Listener<EventTick> onTick = new Listener<>(e -> {
        if (rotManager.getCurrentRot() == null) {
            aimPos = null;
            prevAimPos = null;
            BibirVariables.overrideRenderHeadPitch = false;
            return;
        }

        float yaw = rotManager.getCurrentRot().getCurrentYaw();
        float pitch = rotManager.getCurrentRot().getCurrentPitch();
        if (e.getPhase() == EventPhase.PRE) {
            prevAimPos = mc.thePlayer
                    .getPositionEyes(1)
                    .add(MathUtil.angles2vec(yaw, pitch));
        }
        if (e.getPhase() == EventPhase.POST) {
            aimPos = mc.thePlayer
                    .getPositionEyes(1)
                    .add(MathUtil.angles2vec(yaw, pitch));
        }

        boolean f5 = ((BooleanSetting) settings.get().get("f5")).getValue();
        if (mc.gameSettings.thirdPersonView != 0 && f5) {
            BibirVariables.overrideRenderHeadPitch = true;
            if (e.getPhase() == EventPhase.PRE) {
                mc.thePlayer.prevRotationYawHead = yaw;
                prevHeadPitch = pitch;
            }
            if (e.getPhase() == EventPhase.POST) {
                mc.thePlayer.rotationYawHead = yaw;
                mc.thePlayer.renderYawOffset = mc.thePlayer.rotationYawHead;
                headPitch = pitch;
            }
        }
    });

    @Override
    public void onEnable() {
        super.onEnable();
        BibirVariables.overrideRenderHeadPitch = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.overrideRenderHeadPitch = false;
    }

    @Override
    public void onConfigLoad() {
        BibirVariables.overrideRenderHeadPitch = this.toggled;
    }

    @Subscribe
    Listener<Event3D> listener3D = new Listener<>(e -> {
        if (e.getPhase() != EventPhase.POST) return;
        float partialTicks = e.getPartialTicks();

        boolean f5 = ((BooleanSetting) settings.get().get("f5")).getValue();
        if (f5) {
            BibirVariables.renderHeadPitch = MathUtil.lerp(partialTicks, prevHeadPitch, headPitch);
        }

        boolean aimPoint = ((BooleanSetting) settings.get().get("aimPoint")).getValue();
        if (aimPoint && prevAimPos != null && aimPos != null) {
            Vec3 rotVec = MathUtil.lerp(partialTicks, prevAimPos, aimPos);

            float aimPointSize = ((FloatSetting) settings.get().get("aimPointSize")).getValue();
            float r = ((IntSetting) settings.get().get("aimPointColorR")).getValue() / 255.0f;
            float g = ((IntSetting) settings.get().get("aimPointColorG")).getValue() / 255.0f;
            float b = ((IntSetting) settings.get().get("aimPointColorB")).getValue() / 255.0f;
            float a = ((IntSetting) settings.get().get("aimPointColorA")).getValue() / 255.0f;

            AxisAlignedBB aabb = new AxisAlignedBB(
                    rotVec.xCoord - mc.getRenderManager().getRenderPosX() - aimPointSize / 2,
                    rotVec.yCoord - mc.getRenderManager().getRenderPosY() - aimPointSize / 2,
                    rotVec.zCoord - mc.getRenderManager().getRenderPosZ() - aimPointSize / 2,
                    rotVec.xCoord - mc.getRenderManager().getRenderPosX() + aimPointSize / 2,
                    rotVec.yCoord - mc.getRenderManager().getRenderPosY() + aimPointSize / 2,
                    rotVec.zCoord - mc.getRenderManager().getRenderPosZ() + aimPointSize / 2
            );

            GL11.glBlendFunc(770, 771);
            GL11.glEnable(GL11.GL_LINE_SMOOTH);
            GlStateManager.enableBlend();
            GlStateManager.depthMask(false);
            GlStateManager.disableCull();
            GlStateManager.disableTexture2D();
            GlStateManager.disableDepth();

            GlStateManager.color(r, g, b, a);
            Render3d.drawBoundingBox(aabb);

            GlStateManager.enableDepth();
            GlStateManager.disableBlend();
            GL11.glBlendFunc(770, 771);
            GlStateManager.depthMask(true);
            GlStateManager.enableCull();
            GlStateManager.enableTexture2D();
            GL11.glDisable(GL11.GL_LINE_SMOOTH);
        }
    });
}
