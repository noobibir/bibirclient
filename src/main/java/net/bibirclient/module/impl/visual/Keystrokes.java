package net.bibirclient.module.impl.visual;

import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.Event2D;
import net.bibirclient.event.impl.EventWindowResize;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSetting;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.render.Render2d;
import net.minecraft.client.renderer.GlStateManager;

@ModuleInfo(
        name="Keystrokes",
        category= Category.Visual,
        description=""
)
public class Keystrokes extends Module {
    private CustomFont font = new CustomFont("Segoe UI", 24, 0, true, true);

    public Keystrokes() {
        settings.addSetting("posX", new IntSetting("position x", 0, 0, mc.displayWidth));
        settings.addSetting("posY", new IntSetting("position y", 0, 0, mc.displayHeight));
        settings.addSetting("alignment", new ChoiceSetting("alignment",
                new String[] {"left", "right"}, "left"));
        settings.addSetting("size", new FloatSetting("size", 20, 0, 50));
        settings.addSetting("offset", new FloatSetting("offset", 3, 0, 10));
        settings.addSetting("fontSize", new IntSetting("font size", 24, 0, 50));
        settings.addSetting("cornerRadius", new FloatSetting("corner radius", 2, 0, 5));
        settings.addSetting("background", new ColorSetting("normal background"));
        settings.addSetting("pressed", new ColorSetting("pressed background"));
        settings.addSetting("text", new ColorSetting("text color"));
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        font = new CustomFont("Segoe UI", get("fontSize", IntSetting.class).getValue(),
                0, true, true);
    }

    private void drawBlock(float x, float y, float width, float height, String text, boolean pressed) {
        int bgColor;
        if (pressed) {
            bgColor = get("pressed", ColorSetting.class).getColor();
        } else {
            bgColor = get("background", ColorSetting.class).getColor();
        }
        Render2d.rectWithSmoothCorners2(
                x, y, width, height,
                get("cornerRadius", FloatSetting.class).getValue(),
                20, bgColor, true
        );
        int textColor = get("text", ColorSetting.class).getColor();
        font.drawCenteredString(
                text, x + (width / 2.0f),
                y + (height / 2.0f) - font.getHeight() / 2.0f,
                textColor
        );
    }

    @Subscribe
    public void on2D(Event2D e) {
        float x = get("posX", IntSetting.class).getValue();
        float y = get("posY", IntSetting.class).getValue();
        float size = get("size", FloatSetting.class).getValue();
        float offset = get("offset", FloatSetting.class).getValue();
        if (get("alignment", ChoiceSetting.class).getValue().equals("right")) {
            x = e.getSr().getScaledWidth() - x - size * 3 - offset * 2;
        }

        drawBlock(x + size + offset, y, size, size, "W", mc.gameSettings.keyBindForward.isKeyDown());
        drawBlock(x, y + size + offset, size, size, "A", mc.gameSettings.keyBindLeft.isKeyDown());
        drawBlock(x + size + offset, y + size + offset, size, size, "S", mc.gameSettings.keyBindBack.isKeyDown());
        drawBlock(x + (size + offset) * 2, y + size + offset, size, size, "D", mc.gameSettings.keyBindRight.isKeyDown());
        float mouseButtonSize = (size * 3 + offset) / 2;
        drawBlock(x, y + (size + offset) * 2, mouseButtonSize, size, "left", mc.gameSettings.keyBindAttack.isKeyDown());
        drawBlock(x + mouseButtonSize + offset, y + (size + offset) * 2, mouseButtonSize, size, "right",
                mc.gameSettings.keyBindUseItem.isKeyDown());
        GlStateManager.enableAlpha();
    }

    @Subscribe
    public void onWindowResize(EventWindowResize e) {
        int oldValueX = ((IntSetting) settings.get().get("posX")).getValue();
        int oldValueY = ((IntSetting) settings.get().get("posY")).getValue();
        settings.addSetting("posX", new IntSetting("position x", oldValueX, 0, e.getNewWidth()));
        settings.addSetting("posY", new IntSetting("position y", oldValueY, 0, e.getNewHeight()));
    }
}
