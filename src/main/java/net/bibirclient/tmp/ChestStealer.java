package net.bibirclient.tmp;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventInv;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Module;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.util.ChatUtil;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

//@ModuleInfo(
//        name="ChestStealer",
//        description="",
//        category=Category.Player
//)
public class ChestStealer extends Module {
    private boolean isOpened = false;
    private int ticksLeft = 0;

    public ChestStealer () {
        settings.addSetting("startDelay", new FloatRangeSetting("start delay", 5, 10, 0, 5));
        settings.addSetting("delayMode", new ChoiceSetting("click delay mode", new String[]{ "random", "smart", "instant" }, "smart" ));
        settings.addSetting("smartMult", new FloatSetting("distance multiplier", 1, 0, 5));
        settings.addSetting("delay", new FloatRangeSetting("delay", 3, 5, 0, 3));
        settings.addSetting("priority", new ChoiceSetting("item priority", new String[]{ "random", "distance", "armor-first", "tools-first", "blocks-first" }, "distance"));
        settings.addSetting("everything", new BooleanSetting("take everything", true));
    }

    @Subscribe
    private final Listener<EventInv> invListener = new Listener<>(e -> {
        if (!mc.playerController.gameIsSurvivalOrAdventure()) return;
        this.isOpened = e.isOpened() && e.isChest();

        if (!e.isOpened()) {
            this.isOpened = false;
        }
        if (isOpened) {
            ticksLeft = Math.round(((FloatRangeSetting) settings.get().get("startDelay")).getRandomBetween() * 20);
        }
    });

    @Subscribe
    private final Listener<EventTick> tickListener = new Listener<>(e -> {
        if (e.getPhase() != EventPhase.PRE) return;

        ticksLeft --;
        if (ticksLeft <= 0 && isOpened) {
            take();
            ticksLeft = Math.round(((FloatRangeSetting) settings.get().get("delay")).getRandomBetween() * 20);
        }
    });

    private boolean isItemUseful(ItemStack itemStack) {
        return false;
    }

    private void take() {
        if (mc.currentScreen == null || !(mc.currentScreen instanceof GuiChest)) {
            isOpened = false;
            return;
        }

        boolean everything = ((BooleanSetting) settings.get().get("everything")).getValue();
        GuiChest chest = (GuiChest) mc.currentScreen;
        int windowID = chest.inventorySlots.windowId;

        for (Slot s : chest.inventorySlots.inventorySlots) {
            if (s.slotNumber >= 27) {
                continue;
            }

            if (s.getStack() != null && (everything || isItemUseful(s.getStack()))) {
                ChatUtil.addChatMessage("took" + s.slotNumber, false);
                mc.playerController.windowClick(windowID, s.slotNumber, 0, 1, mc.thePlayer);
                break;
            }
        }
    }
}
