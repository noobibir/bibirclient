package net.bibirclient.module.impl.visual;

import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSettingOffset;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.event.impl.Event2D;
import net.bibirclient.event.impl.EventModuleToggle;
import net.bibirclient.event.impl.EventWindowResize;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.util.render.Render2d;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(
        name="ArrayList",
        description="shows enabled modules",
        category = Category.Visual
)
public class ArrayListModule extends Module {
    private List<Module> moduleList;
    private CustomFont font;

    public ArrayListModule() {
        moduleList = new ArrayList<>();
        settings.addSetting("posX", new IntSetting("position x", 0, 0, mc.displayWidth));
        settings.addSetting("posY", new IntSetting("position y", 0, 0, mc.displayHeight));
        settings.addSetting("align", new ChoiceSetting("list alignment", new String[]{
                "right", "center", "left"
        }, "right"));
        settings.addSetting("fontSize", new IntSetting("font size", 16, 0, 50));
        settings.addSetting("color", new ColorSettingOffset("color"));
        settings.addSetting("bgColor", new ColorSettingOffset("background color"));
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updateFont();
    }

    private void updateFont() {
        int size = get("fontSize", IntSetting.class).getValue();
        this.font = new CustomFont("Segoe UI", size, 0, true, true);
    }

    private void updateModules() {
        moduleList.clear();
        for (Module m : BibirClient.INSTANCE.getModuleManager().getModules().values()) {
            if (m.isToggled()) {
                moduleList.add(m);
            }
        }
        moduleList.sort((module1, module2) ->
                font.getStringWidth(module2.getName()) - font.getStringWidth(module1.getName()));
    }

    @Override
    public void onEnable() {
        super.onEnable();
        updateModules();
    }

    @Override
    public void onConfigLoad() {
        updateModules();
    }

    @Subscribe
    private final Listener<EventWindowResize> eventWindowResizeListener = new Listener<>((e) -> {
        int oldValueX = ((IntSetting) settings.get().get("posX")).getValue();
        int oldValueY = ((IntSetting) settings.get().get("posY")).getValue();
        settings.addSetting("posX", new IntSetting("position x", oldValueX, 0, e.getNewWidth()));
        settings.addSetting("posY", new IntSetting("position y", oldValueY, 0, e.getNewHeight()));
    });

    @Subscribe
    private final Listener<EventModuleToggle> moduleToggleListener = new Listener<>((e) -> {
        if (!this.toggled) return;
        boolean enabled = e.isEnabled();
        Module module = e.getModule();
        if (enabled) {
            boolean didGetAdded = false;
            int nameWidth = font.getStringWidth(module.getName());
            for (int i = 0; i < moduleList.size(); i++) {
                int mWidth = font.getStringWidth(moduleList.get(i).getName());
                if (nameWidth >= mWidth) {
                    moduleList.add(i, module);
                    didGetAdded = true;
                    break;
                }
            }
            if (!didGetAdded) {
                moduleList.add(module);
            }
        }
        else {
            moduleList.remove(module);
        }
    });

    @Subscribe
    private final Listener<Event2D> event2DListener = new Listener<>((e) -> {
        if (moduleList.isEmpty()) return;
        int posX = get("posX", IntSetting.class).getValue();
        int posY = get("posY", IntSetting.class).getValue();
        ColorSettingOffset textColor = get("color", ColorSettingOffset.class);
        ColorSettingOffset bgColor = get("bgColor", ColorSettingOffset.class);

        String align = get("align", ChoiceSetting.class).getValue();
        switch (align) {
            case "left":
                for (int i = 0; i < moduleList.size(); i++) {
                    Module m = moduleList.get(i);
                    Render2d.rect2(
                            posX, posY + i * font.getHeight(),
                            font.getStringWidth(m.getName()), font.getHeight(),
                            bgColor.getColor(i)
                    );
                    font.drawString(m.getName(), posX, posY + i * font.getHeight(), textColor.getColor(i));
                }
                break;
            case "center":
                float centerX = font.getStringWidth(moduleList.get(0).getName()) / 2.0f + posX;
                for (int i = 0; i < moduleList.size(); i++) {
                    Module m = moduleList.get(i);
                    float nameWidth = font.getStringWidth(m.getName());
                    Render2d.rect2(
                            centerX - nameWidth / 2, posY + i * font.getHeight(),
                            nameWidth, font.getHeight(),
                            bgColor.getColor(i)
                    );
                    font.drawCenteredString(m.getName(), centerX, posY + i * font.getHeight(), textColor.getColor(i));
                }
                break;
            case "right":
                float rightX = e.getSr().getScaledWidth() - posX;
                for (int i = 0; i < moduleList.size(); i++) {
                    Module m = moduleList.get(i);
                    float posx1 = rightX - font.getStringWidth(m.getName());
                    Render2d.rect2(
                            posx1, posY + i * font.getHeight(),
                            font.getStringWidth(m.getName()), font.getHeight(),
                            bgColor.getColor(i)
                    );
                    font.drawString(m.getName(), posx1, posY + i * font.getHeight(), textColor.getColor(i));
                }
                break;
        }
        GL11.glEnable(GL11.GL_BLEND);
    });
}
