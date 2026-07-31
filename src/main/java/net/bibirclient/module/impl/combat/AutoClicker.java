package net.bibirclient.module.impl.combat;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventPacket;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ClickerSetting;
import net.bibirclient.util.clickerUtil.Clicker;
import net.bibirclient.util.clickerUtil.ClickerManager;
import net.minecraft.util.MovingObjectPosition;

@ModuleInfo(
        name = "AutoClicker",
        description = "",
        category = Category.Combat
)
public class AutoClicker extends Module {
    public AutoClicker() {
        addSettings();
    }

    ClickerManager clickerManager;
    Clicker leftClicker;
    Clicker rightClicker;

    boolean isLeftEnabled = false;
    boolean isRightEnabled = false;
    boolean isBlockingEnabled = false;

    @Override
    public void onEnable() {
        super.onEnable();
        clickerManager = BibirClient.INSTANCE.getClickerManager();

        ClickerSetting left = (ClickerSetting) settings.get().get("left");
        ClickerSetting right = (ClickerSetting) settings.get().get("right");

        isLeftEnabled = ((BooleanSetting) settings.get().get("leftEnabled")).getValue();
        isRightEnabled = ((BooleanSetting) settings.get().get("rightEnabled")).getValue();

        if (isLeftEnabled) {
            leftClicker = new Clicker(left);
            clickerManager.addClicker(leftClicker);
        }
        if (isRightEnabled) {
            rightClicker = new Clicker(right);
            clickerManager.addClicker(rightClicker);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();

        if (isLeftEnabled) clickerManager.removeClicker(leftClicker.id);
        if (isRightEnabled) clickerManager.removeClicker(rightClicker.id);
    }

    private void addSettings() {
        settings.addSetting("leftEnabled", new BooleanSetting("left enabled", true));
        settings.addSetting("left", new ClickerSetting("left clicking"));
        settings.addSetting("rightEnabled", new BooleanSetting("right enabled", true));
        settings.addSetting("onlyBlocks", new BooleanSetting("only blocks", true));
        settings.addSetting("right", new ClickerSetting("right clicking"));
    }

    @Subscribe
    public void onUpdate(EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;
        if (mc.thePlayer.isUsingItem()) return;

        if (isLeftEnabled && mc.gameSettings.keyBindAttack.isKeyDown() && !mc.playerController.getHittingBlock()) {
            for (int i = 0; i < leftClicker.clicksThisTick; i++) {
                mc.thePlayer.swingItem();

                if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                    mc.playerController.attackEntity(mc.thePlayer, mc.objectMouseOver.entityHit);
                }
            }
        }
        boolean onlyBlocks = ((BooleanSetting) settings.get().get("onlyBlocks")).getValue();
        Item item = mc.thePlayer.getHeldItem() == null ? null : mc.thePlayer.getHeldItem().getItem();
        if (isRightEnabled &&
                mc.gameSettings.keyBindUseItem.isKeyDown() &&
                (item instanceof ItemBlock || !onlyBlocks)
        ) {
            for (int i = 0; i < rightClicker.clicksThisTick; i++) {
                mc.rightClickMouse();
            }
        }
    }
}
