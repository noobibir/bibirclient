package net.bibirclient.util.render;

import net.bibirclient.BibirClient;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class Render3d {
    public static AxisAlignedBB fixAABBforRender(AxisAlignedBB aabbIn) {
        RenderManager rm = BibirClient.INSTANCE.getMC().getRenderManager();
        double xOffset = rm.getRenderPosX();
        double yOffset = rm.getRenderPosY();
        double zOffset = rm.getRenderPosZ();

        return new AxisAlignedBB(
                aabbIn.minX - xOffset,
                aabbIn.minY - yOffset,
                aabbIn.minZ - zOffset,
                aabbIn.maxX - xOffset,
                aabbIn.maxY - yOffset,
                aabbIn.maxZ - zOffset
        );
    }

    public static Vec3 fixVecForRender(Vec3 vecIn) {
        RenderManager rm = BibirClient.INSTANCE.getMC().getRenderManager();
        double xOffset = rm.getRenderPosX();
        double yOffset = rm.getRenderPosY();
        double zOffset = rm.getRenderPosZ();

        return new Vec3(
                vecIn.xCoord - xOffset,
                vecIn.yCoord - yOffset,
                vecIn.zCoord - zOffset
        );
    }

    public static void drawBoundingBox(AxisAlignedBB aabb) {
        final Tessellator tessellator = Tessellator.getInstance();
        final WorldRenderer worldrenderer = tessellator.getWorldRenderer();

        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.field_181705_e);
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.minY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.minY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.maxY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.maxY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.minY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.minY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.maxY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.maxY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.minY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.minY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.maxY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.maxY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.minY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.minY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.maxY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.maxY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.minY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.minY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.minY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.minY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.maxY, (float)aabb.minZ).endVertex();
        worldrenderer.startVertex((float)aabb.minX, (float)aabb.maxY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.maxY, (float)aabb.maxZ).endVertex();
        worldrenderer.startVertex((float)aabb.maxX, (float)aabb.maxY, (float)aabb.minZ).endVertex();
        tessellator.draw();
    }

    public static void lines(List<Vec3> points, float lineWidth) {
        final Tessellator tessellator = Tessellator.getInstance();
        final WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        GL11.glLineWidth(lineWidth);
        worldrenderer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.field_181705_e);
        for (Vec3 point : points) {
            Vec3 fixed = fixVecForRender(point);
            worldrenderer.startVertex(
                    (float) fixed.xCoord,
                    (float) fixed.yCoord,
                    (float) fixed.zCoord
            ).endVertex();
        }
        tessellator.draw();
    }

    public static void drawBoundingBoxEdges(AxisAlignedBB aabb, float lineWidth) {
        final Tessellator tessellator = Tessellator.getInstance();
        final WorldRenderer worldrenderer = tessellator.getWorldRenderer();

        GL11.glLineWidth(lineWidth);
        worldrenderer.begin(GL11.GL_LINES, DefaultVertexFormats.field_181705_e);
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.maxY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.minY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.maxY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.maxY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.minY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.maxY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.maxY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.minY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.maxY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.minY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.maxY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.maxY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.maxY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.minY, (float) aabb.minZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.minY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.minX, (float) aabb.minY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.minY, (float) aabb.maxZ).endVertex();
        worldrenderer.startVertex((float) aabb.maxX, (float) aabb.minY, (float) aabb.minZ).endVertex();

        tessellator.draw();
    }

    public static void drawCircle(Vec3 center, float radius, int pointNum) {
        final Tessellator tessellator = Tessellator.getInstance();
        final WorldRenderer worldrenderer = tessellator.getWorldRenderer();

        float r = 360.0f / pointNum;
        float deg2rad = (float) (Math.PI / 180.0f);

        worldrenderer.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.field_181705_e);
        for (int i = 0; i < pointNum; i ++) {
            worldrenderer.startVertex(
                    (float) (center.xCoord + Math.cos(i * r * deg2rad) * radius),
                    (float) (center.yCoord),
                    (float) (center.zCoord + Math.sin(i * r * deg2rad) * radius)
            ).endVertex();
        }
        tessellator.draw();
    }
}
