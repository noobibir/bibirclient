package net.minecraft.client.gui;

import net.bibirclient.BibirVariables;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.io.IOException;

public class GuiMainMenu extends GuiScreen {
    private GuiScreen selectedScreen = null;

    ResourceLocation clientName = new ResourceLocation("bibirclient/client name.png");
    CustomFont font = new CustomFont("Segoe UI", 24, 0, true, true);

    int clientNameSizeX = 238;
    int clientNameSizeY = 43;

    int clientNameY = 50;
    int singlePlayerButtonY = 100;
    int multiPlayerButtonY = 125;
    int settingsButtonY = 150;
    int exitButtonY = 175;

    int buttonSizeX = 100;
    int buttonSizeY = 20;

    public GuiMainMenu() {
        try {
            if (BibirVariables.mainMenu != null) {
                selectedScreen = BibirVariables.mainMenu.newInstance();
            }
        } catch (IllegalAccessException | InstantiationException e) {
            selectedScreen = null;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        GlStateManager.disableFog();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.disableDepth();

        if (selectedScreen != null) {
            selectedScreen.drawScreen(mouseX, mouseY, partialTicks);
        } else {
            drawRect(0, 0, this.width, this.height, MathUtil.RGBA2Int(0, 0, 0, 255));
        }

        GlStateManager.enableTexture2D();
        mc.getTextureManager().bindTexture(clientName);
        GlStateManager.color(1, 1, 1, 1);
        drawModalRectWithCustomSizedTexture(
                width / 2 - clientNameSizeX / 2,
                clientNameY,
                0F, 0F,
                clientNameSizeX,
                clientNameSizeY,
                clientNameSizeX,
                clientNameSizeY
        );

        //singleplayer button
        drawRectWithSmoothCorners(
                width / 2 - buttonSizeX / 2,
                singlePlayerButtonY,
                width / 2 + buttonSizeX / 2,
                singlePlayerButtonY + buttonSizeY,
                3,
                MathUtil.RGBA2Int(35, 35, 35, 255)
        );

        font.drawString(
                "singleplayer",
                (float) width / 2 - (float) font.getStringWidth("singleplayer") / 2,
                singlePlayerButtonY + 3,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );

        //multiplayer button
        drawRectWithSmoothCorners(
                width / 2 - buttonSizeX / 2,
                multiPlayerButtonY,
                width / 2 + buttonSizeX / 2,
                multiPlayerButtonY + buttonSizeY,
                3,
                MathUtil.RGBA2Int(35, 35, 35, 255)
        );

        font.drawString(
                "multiplayer",
                (float) width / 2 - (float) font.getStringWidth("multiplayer") / 2,
                multiPlayerButtonY + 3,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );

        // settings button
        drawRectWithSmoothCorners(
                width / 2 - buttonSizeX / 2,
                settingsButtonY,
                width / 2 + buttonSizeX / 2,
                settingsButtonY + buttonSizeY,
                3,
                MathUtil.RGBA2Int(35, 35, 35, 255)
        );

        font.drawString(
                "settings",
                (float) width / 2 - (float) font.getStringWidth("settings") / 2,
                settingsButtonY + 3,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );

        drawRectWithSmoothCorners(
                width / 2 - buttonSizeX / 2,
                exitButtonY,
                width / 2 + buttonSizeX / 2,
                exitButtonY + buttonSizeY,
                3,
                MathUtil.RGBA2Int(35, 35, 35, 255)
        );

        font.drawString(
                "exit",
                (float) width / 2 - (float) font.getStringWidth("exit") / 2,
                exitButtonY + 3,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );
    }

    @Override
    public void updateScreen() {
        if (selectedScreen != null) {
            selectedScreen.updateScreen();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseX > width / 2 - buttonSizeX / 2 &&
                mouseX < width / 2 + buttonSizeX / 2 &&
                mouseY > singlePlayerButtonY &&
                mouseY < singlePlayerButtonY + buttonSizeY
        ) {
            mc.displayGuiScreen(new GuiSelectWorld(this));
        }

        if (mouseX > width / 2 - buttonSizeX / 2 &&
                mouseX < width / 2 + buttonSizeX / 2 &&
                mouseY > multiPlayerButtonY &&
                mouseY < multiPlayerButtonY + buttonSizeY
        ) {
            mc.displayGuiScreen(new GuiMultiplayer(this));
        }

        if (mouseX > width / 2 - buttonSizeX / 2 &&
                mouseX < width / 2 + buttonSizeX / 2 &&
                mouseY > settingsButtonY &&
                mouseY < settingsButtonY + buttonSizeY
        ) {
            mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        }

        if (mouseX > width / 2 - buttonSizeX / 2 &&
                mouseX < width / 2 + buttonSizeX / 2 &&
                mouseY > exitButtonY &&
                mouseY < exitButtonY + buttonSizeY
        ) {
            mc.shutdown();
        }

        if (selectedScreen != null) {
            selectedScreen.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    public void setWorldAndResolution(Minecraft mc, int width, int height) {
        super.setWorldAndResolution(mc, width, height);
        if (selectedScreen != null) {
            selectedScreen.setWorldAndResolution(mc, width, height);
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (selectedScreen != null) {
            selectedScreen.handleMouseInput();
        }
    }

    @Override
    public void handleKeyboardInput() throws IOException {
        super.handleKeyboardInput();
        if (selectedScreen != null) {
            selectedScreen.handleKeyboardInput();
        }
    }

    @Override
    public void handleInput() throws IOException {
        super.handleInput();
        if (selectedScreen != null) {
            selectedScreen.handleInput();
        }
    }
}
