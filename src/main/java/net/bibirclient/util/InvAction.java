package net.bibirclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class InvAction {
    // bibir client has it own slot number format because Minecraft's is confusing
    // 0 1 2 3 are helmet, chestplate, leggings, boots
    // 4 to 30 are inventory slots
    // 31 to 39 are hotbar slots

    // get item stack from players inventory using bibir slot format
    public static ItemStack getItemStack (int slot, InventoryPlayer inv) {
        if (slot >= 0 && slot <= 3) {
            return inv.armorInventory[3 - slot];
        }
        else if (slot >= 4 && slot <= 30) {
            return inv.mainInventory[slot + 5];
        }
        else if (slot >= 31 && slot <= 39) {
            return inv.mainInventory[slot - 31];
        }
        return null;
    }

    // converts slot in bibir slot format to window click slot format
    public static int getClick (int slot) {
        if (slot >= 0 && slot <= 39) {
            return slot + 5;
        }
        return -1;
    }

    /* 1 = drop, 2 = move from slot1 to slot2, 3 = shift click, 4 = swap */
    int action;
    // slots in bibir format
    int slot1;
    int slot2;

    public InvAction(int action, int slot) {
        this.action = action;
        this.slot1 = slot;
        this.slot2 = -1;
    }

    public InvAction(int action, int slot1, int slot2) {
        this.action = action;
        this.slot1 = slot1;
        this.slot2 = slot2;
    }

    public void exec(Minecraft mc, int windowOn) {
        if (this.action == 1) {
            mc.playerController.windowClick(windowOn, getClick(slot1), 0, 4, mc.thePlayer);
        }
        if (this.action == 2) {
            mc.playerController.windowClick(windowOn, getClick(slot1), 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowOn, getClick(slot2), 0, 0, mc.thePlayer);
        }
        if (this.action == 3) {
            mc.playerController.windowClick(windowOn, getClick(slot1), 0, 1, mc.thePlayer);
        }
        if (this.action == 4) {
            mc.playerController.windowClick(windowOn, getClick(slot1), 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowOn, getClick(slot2), 0, 0, mc.thePlayer);
            mc.playerController.windowClick(windowOn, getClick(slot1), 0, 0, mc.thePlayer);
        }
    }

    public int getAction() {
        return action;
    }
}
