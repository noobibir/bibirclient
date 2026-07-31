package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.render.ESPRender;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

public class ESPSetting extends CategorySetting {
    String mode;
    public ESPSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("mode", new ChoiceSetting("esp-mode", new String[]{"none", "full-box", "box-edges", "circle"}, "full-box"))
                .add("boxSizeX", new FloatSetting("box size x", 1, 0, 3))
                .add("boxSizeY", new FloatSetting("box size y", 1, 0, 3))
                .add("boxSizeZ", new FloatSetting("box size z", 1, 0, 3))
                .add("lineWidth", new FloatSetting("line width", 1, 0, 5))
                .add("circleRadius", new FloatSetting("circle radius", 1, 0, 3))
                .add("circleY", new FloatRangeSetting("circle animation height", 0.2f, 1.6f, 0, 2))
                .add("speed", new FloatSetting("circle animation speed", 0.5f, 0, 2))
                .add("color", new ColorSetting("color"))

                .getMap()
        );
        updateSettings();
    }

    private void updateSettings() {
        Setting color = get().get("color");
        Setting boxSizeX = get().get("boxSizeX");
        Setting boxSizeY = get().get("boxSizeY");
        Setting boxSizeZ = get().get("boxSizeZ");
        Setting lineWidth = get().get("lineWidth");
        Setting circleRadius = get().get("circleRadius");
        Setting circleY = get().get("circleY");
        Setting speed = get().get("speed");

        mode = ((ChoiceSetting) get().get("mode")).getValue();
        boolean boxEnabled = mode.equals("full-box") || mode.equals("box-edges");
        boolean circleEnabled = mode.equals("circle");
        boolean drawsLines = mode.equals("circle") || mode.equals("box-edges");
        boolean none = mode.equals("none");

        color.isVisible = !none;
        boxSizeX.isVisible = boxEnabled;
        boxSizeY.isVisible = boxEnabled;
        boxSizeZ.isVisible = boxEnabled;
        lineWidth.isVisible = drawsLines;
        circleRadius.isVisible = circleEnabled;
        circleY.isVisible = circleEnabled;
        speed.isVisible = circleEnabled;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY) {
        boolean changed = super.mouseClicked(mouseX, mouseY);
        if (changed) {
            updateSettings();
        }
        return changed;
    }

    public void renderESP(Vec3 at, float partialTicks) {
        mode = ((ChoiceSetting) get().get("mode")).getValue();
        if (mode.equals("none")) {
            return;
        }

        ColorSetting color = (ColorSetting) get().get("color");
        GlStateManager.color(
                color.getR() / 255.0f,
                color.getG() / 255.0f,
                color.getB() / 255.0f,
                color.getA() / 255.0f
        );

        boolean fullBox = mode.equals("full-box");
        boolean boxEdges = mode.equals("box-edges");
        boolean circle = mode.equals("circle");
        if (fullBox || boxEdges) {
            float sizeX = ((FloatSetting) get().get("boxSizeX")).getValue();
            float sizeY = ((FloatSetting) get().get("boxSizeY")).getValue();
            float sizeZ = ((FloatSetting) get().get("boxSizeZ")).getValue();

            AxisAlignedBB aabb = new AxisAlignedBB(
                    at.xCoord - sizeX / 2,
                    at.yCoord,
                    at.zCoord - sizeZ / 2,
                    at.xCoord + sizeX / 2,
                    at.yCoord + sizeY,
                    at.zCoord + sizeZ / 2
            );

            if (fullBox) {
                ESPRender.simpleBox(aabb);
            }
            if (boxEdges) {
                float lineWidth = ((FloatSetting) get().get("lineWidth")).getValue();
                ESPRender.boxEdges(aabb, lineWidth);
            }
        }
        if (circle) {
            float circleRadius = ((FloatSetting) get().get("circleRadius")).getValue();
            float circleSpeed = ((FloatSetting) get().get("speed")).getValue();
            float lineWidth = ((FloatSetting) get().get("lineWidth")).getValue();
            FloatRangeSetting circleYRange = (FloatRangeSetting) get().get("circleY");
            float circleY = (float) (Math.sin((
                        mc.thePlayer.ticksExisted + partialTicks)
                        / Math.PI * circleSpeed) / 2 + 0.5)
                    * (circleYRange.getValue2() - circleYRange.getValue1())
                    + circleYRange.getValue1();
            at = at.addVector(0, circleY, 0);
            ESPRender.circle(at, circleRadius, lineWidth);
        }
    }
}
