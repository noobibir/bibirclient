package net.bibirclient.module.impl.player;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.EventInv;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntRangeSetting;
import net.bibirclient.util.ChatUtil;
import net.bibirclient.util.InvAction;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(
        name="InventoryManager",
        description="",
        category= Category.Player
)
public class InventoryManager extends Module {
    private boolean isOpened = false;
    private int ticksLeft;
    private List<InvAction> actions = new ArrayList<>();

    public InventoryManager() {
        settings.addSetting("startDelay", new IntRangeSetting("start delay", 3, 5, 0, 20));
        settings.addSetting("delay", new IntRangeSetting("delay range", 2, 4, 0, 20));
        settings.addSetting("inv", new BooleanSetting("only when inventory opened", true));
        settings.addSetting("food", new ChoiceSetting("sort food by",
                new String[] {"count", "saturation", "count*saturation"}, "count*saturation"));

        settings.addSetting("slot1", new ChoiceSetting("slot 1",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "sword"));
        settings.addSetting("slot2", new ChoiceSetting("slot 2",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "block"));
        settings.addSetting("slot3", new ChoiceSetting("slot 3",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "block"));
        settings.addSetting("slot4", new ChoiceSetting("slot 4",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "gapple"));
        settings.addSetting("slot5", new ChoiceSetting("slot 5",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "bow"));
        settings.addSetting("slot6", new ChoiceSetting("slot 6",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "pearl"));
        settings.addSetting("slot7", new ChoiceSetting("slot 7",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "axe"));
        settings.addSetting("slot8", new ChoiceSetting("slot 8",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "pickaxe"));
        settings.addSetting("slot9", new ChoiceSetting("slot 9",
                new String[] {"sword", "pickaxe", "axe", "block", "pearl", "gapple", "bow", "rod", "throwable", "food"}, "throwable"));
    }

    @Subscribe
    public void onInv (EventInv e) {
        if (!mc.playerController.gameIsSurvivalOrAdventure()) return;
        this.isOpened = e.isOpened();
        if (isOpened && !e.isChest()) {
            ticksLeft = ((IntRangeSetting) settings.get().get("startDelay")).getRandomBetween();
        }
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;

        boolean requireInv = ((BooleanSetting) settings.get().get("inv")).getValue();
        if (!isOpened && requireInv) return;

        ticksLeft--;
        int windowID = mc.thePlayer.inventoryContainer.windowId;
        if (ticksLeft <= 0) {
            if (actions.isEmpty()) {
                for (int i = 4; i < 40; i++) {
                    actions.addAll(getActionFor(i));
                    if (!actions.isEmpty()) {
                        break;
                    }
                }
            }
            if (!actions.isEmpty()) {
                actions.get(0).exec(mc, windowID);
                actions.remove(0);
            }
            ticksLeft = ((IntRangeSetting) settings.get().get("delay")).getRandomBetween();
        }
    }

    private final Item[] toolPriority = new Item[] {
            Items.leather_boots,      Items.chainmail_boots,      Items.golden_boots,      Items.iron_boots,      Items.diamond_boots,
            Items.leather_leggings,   Items.chainmail_leggings,   Items.golden_leggings,   Items.iron_leggings,   Items.diamond_leggings,
            Items.leather_chestplate, Items.chainmail_chestplate, Items.golden_chestplate, Items.iron_chestplate, Items.diamond_chestplate,
            Items.leather_helmet,     Items.chainmail_helmet,     Items.golden_helmet,     Items.iron_helmet,     Items.diamond_helmet,

            Items.wooden_sword,       Items.golden_sword,         Items.stone_sword,       Items.iron_sword,      Items.diamond_sword,
            Items.wooden_pickaxe,     Items.golden_pickaxe,       Items.stone_pickaxe,     Items.iron_pickaxe,    Items.diamond_pickaxe,
            Items.wooden_axe,         Items.golden_axe,           Items.stone_axe,         Items.iron_axe,        Items.diamond_axe
    };

    private static int getEnchantmentLevel(ItemStack item, Enchantment ench) {
        int enchLevel = 0;
        NBTTagCompound cmpd = item.getTagCompound();
        if (cmpd != null) {
            NBTTagList tagList = cmpd.getTagList("ench", 10);
            if (tagList != null) {
                for (int i = 0; i < tagList.tagCount(); i++) {
                    NBTTagCompound enchCmpd = tagList.getCompoundTagAt(i);
                    short id = enchCmpd.getShort("id");
                    short lvl = enchCmpd.getShort("lvl");
                    if (id == ench.effectId) {
                        enchLevel = lvl;
                    }
                }
            }
        }
        return enchLevel;
    }

    /* returns is tool2 better that tool1 */
    private boolean isToolBetter(ItemStack tool1, ItemStack tool2) {
        if (tool1 == null && tool2 != null) {
            return true;
        }
        else if (tool1 != null && tool2 == null) {
            return false;
        }
        else if (tool1 == null && tool2 == null) {
            return false;
        }
        Item item1 = tool1.getItem();
        Item item2 = tool2.getItem();

        float index1 = -1;
        float index2 = -1;
        for (int i = 0; i < toolPriority.length; i++) {
            if (toolPriority[i] == item1) index1 = i;
            if (toolPriority[i] == item2) index2 = i;
        }

        index1 += getEnchantmentLevel(tool1, Enchantment.protection);
        index2 += getEnchantmentLevel(tool2, Enchantment.protection);
        index1 += getEnchantmentLevel(tool1, Enchantment.sharpness) * 1.25f;
        index2 += getEnchantmentLevel(tool2, Enchantment.sharpness) * 1.25f;
        index1 += getEnchantmentLevel(tool1, Enchantment.efficiency);
        index2 += getEnchantmentLevel(tool2, Enchantment.efficiency);
        index1 += getEnchantmentLevel(tool1, Enchantment.power);
        index2 += getEnchantmentLevel(tool2, Enchantment.power);

        return index2 > index1;
    }

    /* returns is food2 better than food1 */
    private boolean isFoodBetter(ItemStack foodStack1, ItemStack foodStack2) {
        if (foodStack1 == null && foodStack2 != null) {
            return true;
        }
        if (foodStack1 != null && foodStack2 == null) {
            return false;
        }
        if (foodStack1 == null && foodStack2 == null) {
            return false;
        }

        Item item1 = foodStack1.getItem();
        Item item2 = foodStack2.getItem();

        if (item2 instanceof ItemFood && !(item1 instanceof ItemFood)) {
            return true;
        }
        if (!(item2 instanceof ItemFood) && item1 instanceof ItemFood) {
            return false;
        }
        if (!(item2 instanceof ItemFood) && !(item1 instanceof ItemFood)) {
            return false;
        }

        ItemFood food1 = (ItemFood) item1;
        ItemFood food2 = (ItemFood) item2;
        String sortBy = get("food", ChoiceSetting.class).getValue();
        switch (sortBy) {
            case "count":
                return foodStack2.stackSize > foodStack1.stackSize;
            case "count*saturation":
                return food2.getSaturationModifier(foodStack2) * foodStack2.stackSize
                        > food1.getSaturationModifier(foodStack1) * foodStack1.stackSize;
            case "saturation":
            default:
                return food2.getSaturationModifier(foodStack2) > food1.getSaturationModifier(foodStack1);
        }
    }

    private int getSlotFor(String name) {
        ChoiceSetting slot1 = get("slot1", ChoiceSetting.class);
        ChoiceSetting slot2 = get("slot2", ChoiceSetting.class);
        ChoiceSetting slot3 = get("slot3", ChoiceSetting.class);
        ChoiceSetting slot4 = get("slot4", ChoiceSetting.class);
        ChoiceSetting slot5 = get("slot5", ChoiceSetting.class);
        ChoiceSetting slot6 = get("slot6", ChoiceSetting.class);
        ChoiceSetting slot7 = get("slot7", ChoiceSetting.class);
        ChoiceSetting slot8 = get("slot8", ChoiceSetting.class);
        ChoiceSetting slot9 = get("slot9", ChoiceSetting.class);
        ChoiceSetting[] slots = new ChoiceSetting[] {slot1, slot2, slot3, slot4, slot5, slot6, slot7, slot8, slot9};
        for (int i = 0; i < 9; i++) {
            if (slots[i].getValue().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /* returns all the actions that need to be done with this slot */
    public List<InvAction> getActionFor(int slot) {
        ItemStack itemStack = InvAction.getItemStack(slot, mc.thePlayer.inventory);
        List<InvAction> actions = new ArrayList<>();

        if (itemStack == null || itemStack.stackSize == 0 || itemStack.getItem() == null) {
            return actions;
        }

        Item item = itemStack.getItem();
        if (item.isItemTool(itemStack)) {
            int toolSlot = -1;
            if (item instanceof ItemSword) {
                toolSlot = getSlotFor("sword");
            }
            if (item instanceof ItemPickaxe) {
                toolSlot = getSlotFor("pickaxe");
            }
            if (item instanceof ItemAxe) {
                toolSlot = getSlotFor("axe");
            }
            if (item instanceof ItemBow) {
                toolSlot = getSlotFor("bow");
            }
            if (item instanceof ItemFishingRod) {
                toolSlot = getSlotFor("rod") + 31;
                ItemStack oldRod = InvAction.getItemStack(toolSlot, mc.thePlayer.inventory);

                if (oldRod != null && !(oldRod.getItem() instanceof ItemFishingRod)) {
                    //drop
                    actions.add(new InvAction(1, toolSlot));
                }
                //swap with new rod
                actions.add(new InvAction(2, slot, toolSlot));

                return actions;
            }
            if (item instanceof ItemArmor) {
                ItemArmor arm = (ItemArmor) item;
                toolSlot = arm.armorType;
                ItemStack curArm = InvAction.getItemStack(toolSlot, mc.thePlayer.inventory);

                if (isToolBetter(curArm, itemStack)) {
                    if (curArm != null) {
                        //drop
                        actions.add(new InvAction(1, toolSlot));
                    }
                    //swap with new armor
                    actions.add(new InvAction(2, slot, toolSlot));
                } else {
                    //drop new armor
                    actions.add(new InvAction(1, slot));
                }

                return actions;
            }

            if (toolSlot == -1 || toolSlot + 31 == slot) {
                return actions;
            }
            toolSlot += 31;

            ItemStack curTool = InvAction.getItemStack(toolSlot, mc.thePlayer.inventory);

            if (isToolBetter(curTool, itemStack)) {
                if (curTool != null) {
                    //drop
                    actions.add(new InvAction(1, toolSlot));
                }
                //swap with new tool
                actions.add(new InvAction(2, slot, toolSlot));
            } else {
                //drop
                actions.add(new InvAction(1, slot));
            }

            return actions;
        }
        else if (item instanceof ItemBlock) {
            Block block = ((ItemBlock) item).getBlock();
            int blockSlot = getSlotFor("block") + 31;
            if (block.isBlockNormalCube() && blockSlot != 30 && blockSlot != slot) {
                ItemStack curItemStack = InvAction.getItemStack(blockSlot, mc.thePlayer.inventory);

                if (curItemStack == null) {
                    //move
                    actions.add(new InvAction(2, slot, blockSlot));
                    return actions;
                }
                Item curItem = curItemStack.getItem();
                if (!(curItem instanceof ItemBlock)) {
                    //swap
                    actions.add(new InvAction(4, slot, blockSlot));
                    return actions;
                }
                else {
                    if (curItemStack.stackSize < itemStack.stackSize) {
                        //swap
                        actions.add(new InvAction(4, slot, blockSlot));
                        return actions;
                    }
                }
            }
            if (!block.isNormalCube()) {
                actions.add(new InvAction(1, slot));
                return actions;
            }
        }
        else if (item instanceof ItemAppleGold) {
            int gappleSlot = getSlotFor("gapple") + 31;
            if (gappleSlot == 30) {
                //drop
                actions.add(new InvAction(1, slot));
                return actions;
            }
            if (gappleSlot == slot) {
                return actions;
            }

            ItemStack curItem = InvAction.getItemStack(gappleSlot, mc.thePlayer.inventory);
            if (curItem == null) {
                //move
                actions.add(new InvAction(2, slot, gappleSlot));
                return actions;
            }
            else if (!(curItem.getItem() instanceof ItemAppleGold)) {
                //swap
                actions.add(new InvAction(4, slot, gappleSlot));
                return actions;
            }
            else if (itemStack.getMetadata() == curItem.getMetadata() && curItem.stackSize + itemStack.stackSize <= 64) {
                //move (can merge stacks)
                actions.add(new InvAction(2, slot, gappleSlot));
                return actions;
            }
            else {
                //drop
                actions.add(new InvAction(1, slot));
            }
        }
        else if (item instanceof ItemFood) {
            int foodSlot = getSlotFor("food") + 31;

            if (foodSlot == 30) {
                //drop
                actions.add(new InvAction(1, slot));
                return actions;
            }
            if (foodSlot == slot) {
                return actions;
            }
            ItemStack curItem = InvAction.getItemStack(foodSlot, mc.thePlayer.inventory);
            boolean isBetter = isFoodBetter(curItem, itemStack);
            if (!isBetter) {
                //drop
                actions.add(new InvAction(1, slot));
                return actions;
            }
            if (curItem != null) {
                //swap
                actions.add(new InvAction(4, slot, foodSlot));
            }
            else {
                //move
                actions.add(new InvAction(2, slot, foodSlot));
            }
            return actions;
        }
        else if (item instanceof ItemEnderPearl) {
            int pearlSlot = getSlotFor("pearl") + 31;
            if (pearlSlot == 30) {
                //drop
                actions.add(new InvAction(1, slot));
                return actions;
            }
            if (pearlSlot == slot) {
                return actions;
            }

            ItemStack curItem = InvAction.getItemStack(pearlSlot, mc.thePlayer.inventory);
            if (curItem == null) {
                //move
                actions.add(new InvAction(2, slot, pearlSlot));
                return actions;
            }
            else if (!(curItem.getItem() instanceof ItemEnderPearl)) {
                //swap
                actions.add(new InvAction(4, slot, pearlSlot));
                return actions;
            }
            else if (curItem.stackSize + itemStack.stackSize <= 16) {
                //move (can merge stacks)
                actions.add(new InvAction(2, slot, pearlSlot));
                return actions;
            }
            else {
                //drop
                actions.add(new InvAction(1, slot));
                return actions;
            }
        }
        else if (isThrowable(item)) {
            int thrSlot = getSlotFor("throwable") + 31;
            if (thrSlot == 30) {
                //drop
                actions.add(new InvAction(1, slot));
                return actions;
            }
            if (thrSlot == slot) {
                return actions;
            }

            ItemStack curItem = InvAction.getItemStack(thrSlot, mc.thePlayer.inventory);
            if (curItem == null) {
                //move
                actions.add(new InvAction(2, slot, thrSlot));
                return actions;
            }
            else if (!isThrowable(curItem.getItem())) {
                //swap
                actions.add(new InvAction(4, slot, thrSlot));
                return actions;
            }
            else if (curItem.getItem().equals(item) && curItem.stackSize + itemStack.stackSize <= 16) {
                //move (can merge stacks)
                actions.add(new InvAction(2, slot, thrSlot));
                return actions;
            } else if (curItem.stackSize < itemStack.stackSize) {
                //swap
                actions.add(new InvAction(4, slot, thrSlot));
                return actions;
            }
        }

        return actions;
    }

    private boolean isThrowable(Item item) {
        return item instanceof ItemEgg || item instanceof ItemSnowball;
    }
}
