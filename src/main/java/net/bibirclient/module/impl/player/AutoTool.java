package net.bibirclient.module.impl.player;

import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.BibirVariables;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.util.ChatUtil;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.WorldSettings;

@ModuleInfo(
        name="AutoTool",
        category=Category.Player,
        description=""
)
public class AutoTool extends Module {
    public AutoTool() {
        settings.addSetting("noDelay", new BooleanSetting("no break delay", false));
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirClient.INSTANCE.getHotbar().unsetSlot();
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        if (BibirClient.INSTANCE.getModuleManager().getModule(Phase.class).isToggled()) return;

        Packet<?> p = e.getPacket();
        if (p instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging p1 = (C07PacketPlayerDigging) p;
            if (p1.getStatus() == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK) {
                onStartDigging(p1.getPosition(), p1.getFacing());
            }
            if (p1.getStatus() == C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK || p1.getStatus() == C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK) {
                onStopDigging(p1.getPosition(), p1.getFacing());
            }
        }
    }

    private void onStopDigging(BlockPos pos, EnumFacing face) {
        BibirClient.INSTANCE.getHotbar().unsetSlot();
        if (get("noDelay", BooleanSetting.class).getValue()) {
            mc.leftClickCounter = 0;
            mc.playerController.blockHitDelay = 0;
        }
    }

    private void onStartDigging(BlockPos pos, EnumFacing face) {
        if (mc.playerController.getCurrentGameType() != WorldSettings.GameType.SURVIVAL) return;
        Block b = mc.theWorld.getBlockState(pos).getBlock();
        if (b == Blocks.air) return;
        if (b == Blocks.bedrock) return;

        float bestEffeciency = -1;
        int bestSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.thePlayer.inventory.getStackInSlot(i);
            if (itemStack == null) continue;
            Item item = itemStack.getItem();
            if (item == null) continue;

            float effeciency = item.getStrVsBlock(itemStack, b);
            if (effeciency > bestEffeciency) {
                bestEffeciency = effeciency;
                bestSlot = i;
            }
        }

        if (bestSlot != -1) {
            BibirClient.INSTANCE.getHotbar().setSlot(bestSlot);
        }
    }
}
