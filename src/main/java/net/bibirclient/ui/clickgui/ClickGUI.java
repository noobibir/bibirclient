package net.bibirclient.ui.clickgui;

import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.PostClientInit;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSetting;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.event.impl.Event2D;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.MathUtil;
import org.lwjgl.input.Keyboard;

import java.awt.*;

@ModuleInfo(
        name = "ClickGUI",
        description = "",
        category = Category.Visual
)
public class ClickGUI extends Module {
    private final CustomFont font = new CustomFont("Segoe UI", 30, 0, true, true);
    private ClickGUIScreen screen;
    public int color1 = MathUtil.RGBA2Int(207, 159, 255, 255);
    public int color2 = MathUtil.RGBA2Int(218, 112, 214, 255);
    public int background = MathUtil.RGBA2Int(30, 30, 30, 255);

    public ClickGUI() {
        setKey(Keyboard.KEY_RSHIFT);

        settings.addSetting("color1", new ColorSetting("first client color", color1));
        settings.addSetting("color2", new ColorSetting("second client color", color2));
        settings.addSetting("background", new ColorSetting("background color", background));
        settings.addSetting("scrollSpeed", new FloatSetting("scroll speed", 5, 0, 20));
    }

    public void createScreen() {
        screen = new ClickGUIScreen(font, this);
    }

    private void updColors() {
        color1 = get("color1", ColorSetting.class).getColor();
        color2 = get("color2", ColorSetting.class).getColor();
        background = get("background", ColorSetting.class).getColor();
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updColors();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        screen.onGuiOpened();
        mc.displayGuiScreen(screen);
    }

    public ClickGUIScreen getScreen() {
        return screen;
    }
    public CustomFont getFont() {
        return font;
    }
    public float getScrollSpeed() {
        return get("scrollSpeed", FloatSetting.class).getValue();
    }
}
