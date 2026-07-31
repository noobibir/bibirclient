package net.bibirclient.ui.mainmenu;

import net.bibirclient.util.MathUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class Fish extends GuiScreen {
    ResourceLocation fish = new ResourceLocation("bibirclient/fish.png");
    private float xPos;
    private float yPos;
    private float velocityX;
    private float velocityY;
    private int mouseX;
    private int mouseY;
    private boolean fishExists = false;

    public Fish() {}

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (!fishExists) {
            if (Math.random() < 0.25) {
                xPos = (int) (Math.random() * width);
                yPos = -50;
            }
            else if (Math.random() < 0.5) {
                xPos = (int) (Math.random() * width);
                yPos = this.height + 50;
            }
            else if (Math.random() < 0.75) {
                yPos = (int) (Math.random() * height);
                xPos = -50;
            }
            else {
                yPos = (int) (Math.random() * height);
                xPos = this.width + 50;
            }
            fishExists = true;
            velocityX = mouseX - xPos;
            velocityY = mouseY - yPos;
            float length = (float) Math.sqrt(velocityX * velocityX + velocityY * velocityY);
            velocityX /= length;
            velocityY /= length;
            velocityX *= 10;
            velocityY *= 10;
        }
        else {
            xPos += velocityX;
            yPos += velocityY;

            if (xPos < -100 ||
                xPos > width + 100 ||
                yPos < -100 ||
                yPos > height + 100
            ) {
                fishExists = false;
            }
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        drawRect(0, 0, this.width, this.height, MathUtil.RGBA2Int(0, 0, 0, 255));

        GlStateManager.disableFog();
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        GlStateManager.disableAlpha();

        GlStateManager.color(1, 1, 1, 1);

        GlStateManager.pushMatrix();
        float angle = (float) Math.atan2(velocityY, velocityX) * 180 / 3.1415f;
        angle += 180;
        GlStateManager.translate(
                (xPos - 16 + partialTicks * velocityX),
                (yPos - 16 + partialTicks * velocityY),
                0
        );
        GlStateManager.rotate(angle, 0, 0, 1);
        GlStateManager.translate(
                -(xPos - 16 + partialTicks * velocityX),
                -(yPos - 16 + partialTicks * velocityY),
                0
        );
        mc.getTextureManager().bindTexture(fish);
        drawModalRectWithCustomSizedTexture(
                (int) (xPos + partialTicks * velocityX),
                (int) (yPos + partialTicks * velocityY),
                0F, 0F,
                32, 32,
                32, 32);
        GlStateManager.popMatrix();
    }
}
