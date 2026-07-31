package net.bibirclient.util.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class ESPRender {
    public static void simpleBox(BlockPos pos) {
        AxisAlignedBB fixed = Render3d.fixAABBforRender(new AxisAlignedBB(
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                pos.getX() + 1,
                pos.getY() + 1,
                pos.getZ() + 1
        ));

        GL11.glBlendFunc(770, 771);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.disableTexture2D();
        Render3d.drawBoundingBox(fixed);
        GlStateManager.disableBlend();
        GL11.glBlendFunc(770, 771);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void simpleBox(AxisAlignedBB aabb) {
        AxisAlignedBB fixed = Render3d.fixAABBforRender(aabb);

        GL11.glBlendFunc(770, 771);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.disableTexture2D();
        Render3d.drawBoundingBox(fixed);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void lines(List<Vec3> points, float lineWidth) {
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.disableTexture2D();
        Render3d.lines(points, lineWidth);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void simpleBox(Entity e) {
        simpleBox(e.getEntityBoundingBox());
    }

    public static void boxEdges(AxisAlignedBB aabb, float lineWidth) {
        AxisAlignedBB fixed = Render3d.fixAABBforRender(aabb);

        GL11.glBlendFunc(770, 771);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.disableTexture2D();
        Render3d.drawBoundingBoxEdges(fixed, lineWidth);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void boxEdges(Entity e, float lineWidth) {
        boxEdges(e.getEntityBoundingBox(), lineWidth);
    }

    public static void circle(Vec3 vec, float radius, float lineWidth) {
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.disableTexture2D();
        GL11.glLineWidth(lineWidth);

        Vec3 fixed = Render3d.fixVecForRender(vec);
        Render3d.drawCircle(fixed, radius, 100);

        GlStateManager.disableBlend();
        GL11.glBlendFunc(770, 771);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void circle(Entity e, float radius, float lineWidth) {
        circle(e.getPositionVector(), radius, lineWidth);
    }
}
