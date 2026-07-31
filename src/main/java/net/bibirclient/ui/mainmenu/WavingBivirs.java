package net.bibirclient.ui.mainmenu;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.bibirclient.util.MathUtil;

public class WavingBivirs extends GuiScreen {
    ResourceLocation background = new ResourceLocation("bibirclient/beaver.png");

    int backgroundSizeX = 512;
    int backgroundSizeY = 512;

    int resizedBackgroundSizeX = 100;
    int resizedBackgroundSizeY = 100;

    float backgroundScaleW = (float) resizedBackgroundSizeX / backgroundSizeX;
    float backgroundScaleH = (float) resizedBackgroundSizeY / backgroundSizeY;

    int timeTicks = 0;

    public void updateScreen() {
        timeTicks ++;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, MathUtil.RGBA2Int(0, 10, 0, 255));
        mc.getTextureManager().bindTexture(background);
        for (int x = 0; x < (width / resizedBackgroundSizeX) + 1; x++) {
            for (int y = 0; y < (height / resizedBackgroundSizeY) + 1; y++) {
                int xPos = x * backgroundSizeX;
                int yWave = (int) (Math.sin((timeTicks + x * 5 + y * 5) / 10.0F) * 20);
                int yPos = (y * backgroundSizeY) + yWave;

                GlStateManager.pushMatrix();
                GlStateManager.scale(backgroundScaleW, backgroundScaleH, 0);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

                drawModalRectWithCustomSizedTexture(
                        xPos, yPos,
                        0F, 0F,
                        backgroundSizeX, backgroundSizeY,
                        backgroundSizeX, backgroundSizeY);

                GlStateManager.popMatrix();
            }
        }
    }
}
