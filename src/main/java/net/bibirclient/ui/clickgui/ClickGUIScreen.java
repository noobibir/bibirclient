package net.bibirclient.ui.clickgui;

import net.bibirclient.BibirClient;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.render.Render2d;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.*;

public class ClickGUIScreen extends GuiScreen {
    private final CustomFont font;
    private final ClickGUI clickGUI;
    private final Map<Category, List<Module>> modules;
    private Category selectedCategory;
    private Module selectedModule;
    private final Category[] categories;

    private float screenSizeX = 800;
    private float screenSizeY = 500;
    private float scale = 0.5f;
    private float posX;
    private float posY;
    private float scroll;

    public ClickGUIScreen(CustomFont font, ClickGUI clickGUI) {
        this.font = font;
        this.clickGUI = clickGUI;

        categories = Category.values();
        selectedCategory = categories[0];
        modules = new HashMap<>();
        for (Category cat : categories) {
            modules.put(cat, new ArrayList<>());
        }
        for (Module mod : BibirClient.INSTANCE.getModuleManager().getModules().values()) {
            modules.get(mod.getCategory()).add(mod);
        }
        for (Category cat : categories) {
            modules.get(cat).sort(Comparator.comparingInt(m -> -font.getStringWidth(m.getName())));
        }
    }

    public void move(float xto, float yto) {
        this.posX = xto;
        this.posY = yto;

        float y = posY + 20 + font.getHeight();
        for (Map.Entry<Category, List<Module>> ml : modules.entrySet()) {
            if (!ml.getValue().isEmpty()) {
                float x = posX + 20 + font.getStringWidth(ml.getValue().get(0).getName());
                for (Module m : ml.getValue()) {
                    m.move(x, y);
                }
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.clickGUI.updColors();
        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, scale);
        Render2d.rectWithSmoothCorners2(this.posX, this.posY, screenSizeX, screenSizeY, 5, 5,
                clickGUI.background, true);
        float catSpacing = (screenSizeX - 20 - font.getStringWidth(categories[categories.length - 1].name())) / (categories.length - 1);
        for (int i = 0; i < categories.length; i++) {
            Category cat = categories[i];
            font.drawString(cat.name(), posX + 10 + i * catSpacing, posY + 10, MathUtil.RGBA2Int(255, 255, 255, 255));
            if (cat == selectedCategory) {
                Render2d.rect2(posX + 10 + i * catSpacing, posY + 15 + font.getHeight(),
                        font.getStringWidth(cat.name()), 2,
                        MathUtil.RGBA2Int(255, 255, 255, 255)
                );
            }
        }

        for (int i = 0; i < modules.get(selectedCategory).size(); i++) {
            Module m = modules.get(selectedCategory).get(i);
            int c;
            if (m.isToggled()) {
                c = clickGUI.color2;
            } else {
                c = MathUtil.RGBA2Int(255, 255, 255, 255);
            }
            font.drawString(m.getName(), posX + 10,
                    this.posY + 20 + (i + 1) * font.getHeight(), c);
        }

        if (selectedModule != null) {
            float x = posX + 20 + font.getStringWidth(modules.get(selectedCategory).get(0).getName());
            float y = posY + 20 + font.getHeight();
            float sizeX = posX + screenSizeX - x;
            float sizeY = posY + screenSizeY - y;

            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(
                    (int) x,
                    (int) (mc.displayHeight - posY - screenSizeY),
                    (int) sizeX,
                    (int) sizeY
            );
            selectedModule.renderSettings();
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }

        GL11.glPopMatrix();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);

        float catSpacing = (screenSizeX - 20 - font.getStringWidth(categories[categories.length - 1].name())) / (categories.length - 1);
        if (mouseButton == 0) {
            for (int i = 0; i < categories.length; i++) {
                Category cat = categories[i];
                if (mouseX > posX + 10 + i * catSpacing &&
                        mouseY > posY + 10 &&
                        mouseX < posX + 10 + i * catSpacing + font.getStringWidth(cat.name()) &&
                        mouseY < posY + 10 + font.getHeight()
                ) {
                    selectedCategory = cat;
                    selectedModule = null;
                    return;
                }
            }

            for (int i = 0; i < modules.get(selectedCategory).size(); i++) {
                Module m = modules.get(selectedCategory).get(i);
                if (mouseX > posX + 10 &&
                        mouseY > posY + 20 + (i + 1) * font.getHeight() &&
                        mouseX < posX + 10 + font.getStringWidth(m.getName()) &&
                        mouseY < posY + 20 + (i + 2) * font.getHeight()
                ) {
                    m.toggle();
                    return;
                }
            }

            if (selectedModule != null) {
                selectedModule.mouseClicked(mouseX, mouseY);
            }
        }
        if (mouseButton == 1) {
            for (int i = 0; i < modules.get(selectedCategory).size(); i++) {
                Module m = modules.get(selectedCategory).get(i);
                if (mouseX > posX + 10 &&
                        mouseY > posY + 20 + (i + 1) * font.getHeight() &&
                        mouseX < posX + 10 + font.getStringWidth(m.getName()) &&
                        mouseY < posY + 20 + (i + 2) * font.getHeight()
                ) {
                    selectedModule = m;
                    selectedModule.calculateTotalSettingsHeight();
                    return;
                }
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (selectedModule == null) {
            return;
        }
        int dwheel = Mouse.getDWheel();
        float scrollSpeed = clickGUI.getScrollSpeed();
        if (dwheel > 0 && scroll > 0) {
            scroll -= scrollSpeed;
        }
        else if (dwheel < 0) {
            scroll += scrollSpeed;
        }

        float y = posY + 20 + font.getHeight();
        float x = posX + 20 + font.getStringWidth(modules.get(selectedModule.getCategory()).get(0).getName());
        selectedModule.move(x, y - scroll);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (selectedModule != null) {
            selectedModule.mouseReleased(mouseX, mouseY);
        }
    }

    public void onGuiOpened() {
        move(200, 100);
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        BibirClient.INSTANCE.getClickGUI().setToggled(false);
        BibirClient.INSTANCE.getClickGUI().onDisable();
        BibirClient.INSTANCE.getClickGUI().onToggle();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    public float getScreenSizeX() {
        return screenSizeX;
    }

    public float getScreenSizeY() {
        return screenSizeY;
    }

    public float getPosX() {
        return posX;
    }

    public float getPosY() {
        return posY;
    }
}