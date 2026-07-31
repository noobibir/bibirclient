package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.ChatUtil;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.render.Render2d;
import oshi.util.tuples.Pair;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ListSetting extends CategorySetting {
    private final Class<? extends Setting> settingClass;
    private final Object[] args;
    private int ind = 0;

    public ListSetting(String name, Class<? extends Setting> settingClass, Object[] args) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>().getMap());
        this.settingClass = settingClass;
        this.args = args;
    }

    private void add() throws InstantiationException, IllegalAccessException, InvocationTargetException {
        Setting s = (Setting) settingClass.getConstructors()[0].newInstance(args);
        this.get().put("" + ind, s);
        ind ++;
        recalcHeight();
    }

    public void add(int i) throws InstantiationException, IllegalAccessException, InvocationTargetException {
        ind = i;
        add();
    }

    public List<Setting> getValues() {
        return new ArrayList<>(get().values());
    }

    private void drawPlusMinusSquare(float posX, float posY, boolean plus) {
        Render2d.rectWithSmoothCorners2(
                posX, posY,
                17, 17,
                3, 20,
                (plus ? getColor1() : getColor2()),
                true
        );
        Render2d.rect2(
                posX + 1,
                posY + 8,
                15, 1,
                MathUtil.RGBA2Int(255, 255, 255, 255)
        );
        if (plus) {
            Render2d.rect2(
                    posX + 8,
                    posY + 1,
                    1, 15,
                    MathUtil.RGBA2Int(255, 255, 255, 255)
            );
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        boolean changed = super.mouseClicked(mouseX, mouseY);
        CustomFont font = getFont();
        if (mouseX > this.posX + font.getStringWidth(this.settingName + " v") + 3
                && mouseX < this.posX + font.getStringWidth(this.settingName + " v") + 20
                && mouseY > this.posY
                && mouseY < this.posY + font.getHeight()
        ) {
            try {
                this.add();
                return true;
            } catch (Exception ignored) {}
        }

        if (!isOpened) {
            return false;
        }

        for (Map.Entry<String, Setting> ss : this.get().entrySet()) {
            Setting s = ss.getValue();
            if (mouseX > s.getPosX() + font.getStringWidth(s.getSettingName() + " v") + 3
                    && mouseX < s.getPosX() + font.getStringWidth(s.getSettingName() + " v") + 20
                    && mouseY > s.getPosY()
                    && mouseY < s.getPosY() + font.getHeight()
            ) {
                this.get().remove(ss.getKey());
                recalcHeight();
                return true;
            }
        }
        return changed;
    }

    public void render() {
        super.render();
        CustomFont font = getFont();
        drawPlusMinusSquare(
                this.posX + font.getStringWidth(this.settingName + " v") + 3,
                this.posY, true
        );

        if (!isOpened) {
            return;
        }

        for (Setting s : this.get().values()) {
            drawPlusMinusSquare(
                    s.getPosX() + font.getStringWidth(s.getSettingName() + " v") + 3,
                    s.getPosY(), false
            );
        }
    }
}
