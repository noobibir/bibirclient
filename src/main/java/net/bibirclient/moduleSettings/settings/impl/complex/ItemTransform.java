package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.ui.animations.AnimationFrame;
import net.bibirclient.util.MapBuilder;

public class ItemTransform extends CategorySetting {
    public ItemTransform(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("posX", new FloatSetting("position x", 0, -10, 10))
                .add("posY", new FloatSetting("position y", 0, -10, 10))
                .add("posZ", new FloatSetting("position z", 0, -10, 10))
                .add("rotX", new FloatSetting("rotation x", 0, -90, 90))
                .add("rotY", new FloatSetting("rotation y", 0, -90, 90))
                .add("rotZ", new FloatSetting("rotation z", 0, -90, 90))
                .getMap()
        );
    }

    public AnimationFrame getAnimFrame() {
        float posX = ((FloatSetting) get().get("posX")).getValue();
        float posY = ((FloatSetting) get().get("posY")).getValue();
        float posZ = ((FloatSetting) get().get("posZ")).getValue();
        float rotX = ((FloatSetting) get().get("rotX")).getValue();
        float rotY = ((FloatSetting) get().get("rotY")).getValue();
        float rotZ = ((FloatSetting) get().get("rotZ")).getValue();
        return new AnimationFrame(posX, posY, posZ, rotX, rotY, rotZ);
    }
}
