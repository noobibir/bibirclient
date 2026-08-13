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
import net.bibirclient.util.MathUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

@ModuleInfo(
        name="Watermark",
        category=Category.Visual,
        description=""
)
public class Watermark extends Module {
    private CustomFont font;
    private ResourceLocation bivirImage;
    private ResourceLocation kingivirImage;

    public Watermark() {
        settings.addSetting("mode", new ChoiceSetting("mode",
                new String[] {"bivir", "kingivir", "text"}, "bivir"));
        settings.addSetting("color", new ColorSetting("color"));
        settings.addSetting("scale", new FloatSetting("scale", 1, 0.1f, 2f));
        settings.addSetting("posX", new IntSetting("position x", 0, 0, mc.displayWidth));
        settings.addSetting("posY", new IntSetting("position y", 0, 0, mc.displayHeight));

        font = new CustomFont("BlackOpsOne-Regular", 24, 0, true, true);
        bivirImage = new ResourceLocation("bibirclient/beaver.png");
        kingivirImage = new ResourceLocation("bibirclient/kingivir.png");

        settings.get().get("color").isVisible = false;
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        String mode = get("mode", ChoiceSetting.class).getValue();
        settings.get().get("color").isVisible = mode.equals("text");
    }

    @Subscribe
    public void on2D (Event2D e) {
        String mode = get("mode", ChoiceSetting.class).getValue();
        float scale = get("scale", FloatSetting.class).getValue();
        int posX = get("posX", IntSetting.class).getValue();
        int posY = get("posY", IntSetting.class).getValue();
        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, scale);
        switch (mode) {
            case "bivir":
                mc.getTextureManager().bindTexture(bivirImage);
                GlStateManager.color(1, 1, 1, 1);
                Gui.drawModalRectWithCustomSizedTexture(
                        (int) (posX / scale), (int) (posY / scale),
                        0, 0, 128, 128, 128, 128);
                break;
            case "kingivir":
                mc.getTextureManager().bindTexture(kingivirImage);
                GlStateManager.color(1, 1, 1, 1);
                Gui.drawModalRectWithCustomSizedTexture(
                        (int) (posX / scale), (int) (posY / scale),
                        0, 0, 128, 128, 128, 128);
                break;
            case "text":
                font.drawString("BIBIR", posX / scale, posY / scale, get("color", ColorSetting.class).getColor());
                break;
        }
        GlStateManager.popMatrix();
    }

    @Subscribe
    public void onWindowResize(EventWindowResize e) {
        int oldValueX = ((IntSetting) settings.get().get("posX")).getValue();
        int oldValueY = ((IntSetting) settings.get().get("posY")).getValue();
        settings.addSetting("posX", new IntSetting("position x", oldValueX, 0, e.getNewWidth()));
        settings.addSetting("posY", new IntSetting("position y", oldValueY, 0, e.getNewHeight()));
    }
}
