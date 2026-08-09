package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.util.MapBuilder;

public class AutoblockSetting extends CategorySetting {
    public AutoblockSetting(String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("mode", new ChoiceSetting("mode", new String[] {"none", "fake", "interact"}, "none"))
                .add("unblock", new BooleanSetting("unblock pre hit", true))
                .add("blockChance", new FloatSetting("re-block chance", 1, 0, 1))
                .add("blockRange", new FloatSetting("block range", 3, 0, 6))
                .add("blockTicks", new IntRangeSetting("max blocking ticks", 1, 2, 0, 20))
                .add("fake", new BooleanSetting("always render block", false))
                .getMap()
        );
    }

    private void updateSettings() {
        String mode = ((ChoiceSetting) get().get("mode")).getValue();
        boolean fake = mode.equals("fake");
        boolean interact = mode.equals("interact");
        get().get("blockTicks").isVisible = interact;
        get().get("unblock").isVisible = interact;
        get().get("blockChance").isVisible = interact;
        get().get("blockRange").isVisible = interact || fake;
        get().get("fake").isVisible = interact;
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        updateSettings();
    }

    public boolean isFake() {
        return ((ChoiceSetting) get().get("mode")).getValue().equals("fake") ||
                ((BooleanSetting) get().get("fake")).getValue();
    }

    public boolean isInteract() {
        return ((ChoiceSetting) get().get("mode")).getValue().equals("interact");
    }

    public boolean doUnblock() {
        return ((BooleanSetting) get().get("unblock")).getValue();
    }

    public float getBlockChance() {
        return ((FloatSetting) get().get("blockChance")).getValue();
    }

    public float getBlockRange() {
        return ((FloatSetting) get().get("blockRange")).getValue();
    }

    public int getBlockTicks() {
        return ((IntRangeSetting) get().get("blockTicks")).getRandomBetween();
    }
}
