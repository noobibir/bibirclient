package net.bibirclient.module.impl.visual;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.event.EventPriority;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.Event2D;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.impl.combat.KillAura;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSetting;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.render.Render2d;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

@ModuleInfo(
        name="TargetHUD",
        category= Category.Visual,
        description=""
)
public class TargetHUD extends Module {
    private float targetMaxHealth = 20;
    private float targetHealth = 20;
    private final CustomFont font = new CustomFont("Segoe UI", 24, 0, true, true);
    private Entity target;
    private float targetDistance;

    public TargetHUD() {
        settings.addSetting("x", new IntSetting("x", 0, -100, 100));
        settings.addSetting("y", new IntSetting("y", -20, -100, 100));
        settings.addSetting("width", new IntSetting("width", 200, 100, 300));
        settings.addSetting("cornerRadius", new FloatSetting("corner radius", 5, 0, 20));
        settings.addSetting("borderWidth", new FloatSetting("border width", 0, 0, 5));
        settings.addSetting("borderColor", new ColorSetting("border color"));
        settings.addSetting("background", new ColorSetting("background color", MathUtil.RGBA2Int(30, 30, 30, 200)));
        settings.addSetting("text", new ColorSetting("text color", MathUtil.RGBA2Int(255, 255, 255, 255)));
        settings.addSetting("health", new ColorSetting("health color", MathUtil.RGBA2Int(255, 30, 30, 255)));
        settings.addSetting("showDist", new BooleanSetting("show distance", false));
        settings.addSetting("showHealth", new BooleanSetting("show health", false));
    }

    @Subscribe(priority = EventPriority.LOW)
    public void onUpdate(EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;

        KillAura killAura = (KillAura) BibirClient.INSTANCE.getModuleManager().getModule(KillAura.class);
        Entity newTarget = killAura.getTarget();
        if (target != newTarget) {
            target = newTarget;
            targetMaxHealth = 20;
        }
        if (target == null) return;
        float health = target.getDataWatcher().getWatchableObjectFloat(6);
        if (health > targetMaxHealth) {
            targetMaxHealth = health;
        }
        targetHealth = health;
        targetDistance = mc.thePlayer.getDistanceToEntity(target);
    }

    private float roundTo2(float x) {
        return (int) (x * 100) / 100.0f;
    }

    @Subscribe
    public void on2D (Event2D e) {
        if (target == null || !(target instanceof EntityPlayer)) return;

        int width = get("width", IntSetting.class).getValue();
        float x = e.getSr().getScaledWidth() / 2.0f - width / 2.0f + get("x", IntSetting.class).getValue();
        float y = e.getSr().getScaledHeight() / 2.0f - 20 + get("y", IntSetting.class).getValue();
        int bgColor = get("background", ColorSetting.class).getColor();
        int textColor = get("text", ColorSetting.class).getColor();
        int healthColor = get("health", ColorSetting.class).getColor();
        float cornerRadius = get("cornerRadius", FloatSetting.class).getValue();
        float borderWidth = get("borderWidth", FloatSetting.class).getValue();

        if (borderWidth != 0) {
            int borderColor = get("borderColor", ColorSetting.class).getColor();
            Render2d.rectWithSmoothCorners2(
                    x - borderWidth, y - borderWidth,
                    width + 2 * borderWidth, 40 + 2 * borderWidth,
                    cornerRadius, 20,
                    borderColor, true
            );
        }
        Render2d.rectWithSmoothCorners2(
                x, y,
                width, 40,
                cornerRadius, 20,
                bgColor, true
        );
        font.drawString(((EntityPlayer) target).getGameProfile().getName(), x + 2, y + 2, textColor);
        Render2d.rectWithSmoothCorners2(
                x + 10,
                y + font.getHeight() + 5,
                targetHealth / targetMaxHealth * (width - 20),
                5, 2, 20,
                healthColor, true
        );

        String s = "";
        if (get("showDist", BooleanSetting.class).getValue()) {
            s += (roundTo2(targetDistance) + "m ");
        }
        if (get("showHealth", BooleanSetting.class).getValue()) {
            s += (roundTo2(targetHealth) + "hp ");
        }

        if (!s.isEmpty()) {
            font.drawString(s, x + 2,
                    y + font.getHeight() + 12, textColor);
        }
    }
}
