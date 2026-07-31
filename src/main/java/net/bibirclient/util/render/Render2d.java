package net.bibirclient.util.render;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public class Render2d {
    public static void rect(float left, float top, float right, float bottom, int color) {
        if (left < right)
        {
            float i = left;
            left = right;
            right = i;
        }

        if (top < bottom)
        {
            float j = top;
            top = bottom;
            bottom = j;
        }

        float a = (float)(color >> 24 & 255) / 255.0F;
        float r = (float)(color >> 16 & 255) / 255.0F;
        float g = (float)(color >> 8 & 255) / 255.0F;
        float b = (float)(color & 255) / 255.0F;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL14.glBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(r, g, b, a);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(left, bottom);
        GL11.glVertex2f(right, bottom);
        GL11.glVertex2f(right, top);
        GL11.glVertex2f(left, top);
        GL11.glEnd();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
    }

    public static void rect2(float left, float top, float width, float height, int color) {
        rect(left, top, left + width, top + height, color);
    }

    public static void circle(float centerX, float centerY, float radius, int smoothness, int color) {
        rectWithSmoothCorners(centerX, centerY, centerX, centerY, radius, smoothness, color, false);
    }

    public static void rectWithSmoothCorners(float left, float top, float right, float bottom, float cornerRadius, int smoothness, int color, boolean subtractRadius) {
        float a = (float)(color >> 24 & 255) / 255.0F;
        float r = (float)(color >> 16 & 255) / 255.0F;
        float g = (float)(color >> 8 & 255) / 255.0F;
        float b = (float)(color & 255) / 255.0F;

        if (subtractRadius) {
            left += cornerRadius;
            right -= cornerRadius;
            top += cornerRadius;
            bottom -= cornerRadius;
        }

        GlStateManager.color(r, g, b, a);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        GL11.glBegin(GL11.GL_POLYGON);
        for (int angle = 180; angle > 90; angle -= 90 / smoothness) {
            GL11.glVertex2d(
                    left + cornerRadius * Math.cos(angle / 180.0 * Math.PI),
                    bottom + cornerRadius * Math.sin(angle / 180.0 * Math.PI)
            );
        }

        for (int angle = 90; angle > 0; angle -= 90 / smoothness) {
            GL11.glVertex2d(
                    right + cornerRadius * Math.cos(angle / 180.0 * Math.PI),
                    bottom + cornerRadius * Math.sin(angle / 180.0 * Math.PI)
            );
        }

        for (int angle = 360; angle > 270; angle -= 90 / smoothness) {
            GL11.glVertex2d(
                    right + cornerRadius * Math.cos(angle / 180.0 * Math.PI),
                    top + cornerRadius * Math.sin(angle / 180.0 * Math.PI)
            );
        }

        for (int angle = 270; angle > 180; angle -= 90 / smoothness) {
            GL11.glVertex2d(
                    left + cornerRadius * Math.cos(angle / 180.0 * Math.PI),
                    top + cornerRadius * Math.sin(angle / 180.0 * Math.PI)
            );
        }
        GL11.glEnd();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
    }

    public static void rectWithSmoothCorners2(float left, float top, float width, float height, float cornerRadius, int smoothness, int color, boolean subtractRadius) {
        rectWithSmoothCorners(left, top, left + width, top + height, cornerRadius, smoothness, color, subtractRadius);
    }
}
