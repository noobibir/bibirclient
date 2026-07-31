package net.bibirclient.ui.mainmenu;

import net.bibirclient.util.MathUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class BivirCircle extends GuiScreen {
    ResourceLocation background = new ResourceLocation("bibirclient/beaver.png");

    int backgroundSizeX = 512;
    int backgroundSizeY = 512;

    int resizedBackgroundSizeX = 100;
    int resizedBackgroundSizeY = 100;

    float backgroundScaleW = (float) resizedBackgroundSizeX / backgroundSizeX;
    float backgroundScaleH = (float) resizedBackgroundSizeY / backgroundSizeY;

    int timeTicks = 0;
    float speed = 1;
    int bivirCount = 6;

    public void updateScreen() {
        timeTicks ++;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, MathUtil.RGBA2Int(0, 0, 0, 255));
        GlStateManager.enableTexture2D();
        mc.getTextureManager().bindTexture(background);
        int centerX = (int) (width / 2.0 / backgroundScaleW) - backgroundSizeX / 2;
        int centerY = (int) (height / 2.0 / backgroundScaleH) - backgroundSizeY / 2;

        for (int i = 0; i < bivirCount; i ++) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(backgroundScaleW, backgroundScaleH, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            int angle = (int) (((timeTicks + partialTicks) * speed + 180) % 360) + (360 / bivirCount) * i;
            int xPos = centerX + (int) (Math.sin(angle / 180.0f * Math.PI) * 600);
            int yPos = centerY + (int) (Math.cos(angle / 180.0f * Math.PI) * 600);
            GlStateManager.translate(xPos + backgroundSizeX / 2.0, yPos + backgroundSizeY / 2.0, 0);
            GlStateManager.rotate(180 - angle, 0, 0, 1);
            GlStateManager.translate(-xPos - backgroundSizeX / 2.0, -yPos - backgroundSizeY / 2.0, 0);

            drawModalRectWithCustomSizedTexture(
                    xPos, yPos,
                    0F, 0F,
                    backgroundSizeX, backgroundSizeY,
                    backgroundSizeX, backgroundSizeY);

            GlStateManager.popMatrix();
        }
    }
}
