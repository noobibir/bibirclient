package net.bibirclient.ui.clickgui;

import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.PostClientInit;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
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

    public ClickGUI() {
        setKey(Keyboard.KEY_RSHIFT);

        settings.addSetting("color1", new CategorySetting("first client color", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("colorR", new IntSetting("color r", 207, 0, 255))
                .add("colorG", new IntSetting("color g", 159, 0, 255))
                .add("colorB", new IntSetting("color b", 255, 0, 255))
                .getMap())
        );
        settings.addSetting("color2", new CategorySetting("second client color", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("colorR", new IntSetting("color r", 218, 0, 255))
                .add("colorG", new IntSetting("color g", 112, 0, 255))
                .add("colorB", new IntSetting("color b", 214, 0, 255))
                .getMap())
        );
    }

    public void createScreen() {
        screen = new ClickGUIScreen(font, this);
    }

    private void updColors() {
        CategorySetting color1s = get("color1", CategorySetting.class);
        CategorySetting color2s = get("color2", CategorySetting.class);
        int color1r = ((IntSetting) color1s.get().get("colorR")).getValue();
        int color1g = ((IntSetting) color1s.get().get("colorG")).getValue();
        int color1b = ((IntSetting) color1s.get().get("colorB")).getValue();
        int color2r = ((IntSetting) color2s.get().get("colorR")).getValue();
        int color2g = ((IntSetting) color2s.get().get("colorG")).getValue();
        int color2b = ((IntSetting) color2s.get().get("colorB")).getValue();
        color1 = MathUtil.RGBA2Int(color1r, color1g, color1b, 255);
        color2 = MathUtil.RGBA2Int(color2r, color2g, color2b, 255);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY) {
        super.mouseClicked(mouseX, mouseY);
        updColors();
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY) {
        super.mouseReleased(mouseX, mouseY);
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
}
