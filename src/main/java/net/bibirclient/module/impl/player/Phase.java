package net.bibirclient.module.impl.player;

import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirVariables;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.util.ChatUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.WorldSettings;

@ModuleInfo(name="Phase", category= Category.Player, description="")
public class Phase extends Module {
    boolean isPhasing = false;
    double startY = -200.f;
    int vertTicks = 0;
    int vertTicksDelay = 0;

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.allowBlockBreaking = false;
        BibirVariables.phasing = false;
        BibirVariables.phasingVert = false;
        isPhasing = false;
        vertTicks = 0;
        BibirVariables.phaseSneak = false;
        startY = -200.f;
    }

    @Subscribe
    public void onTick(EventTick event) {
        BibirVariables.allowBlockBreaking = true;
        if (!isPhasing) return;

        if (startY - mc.thePlayer.getEntityBoundingBox().minY >= 0.99) {
            BibirVariables.phaseSneak = true;
            BibirVariables.phasing = true;
        }
        if (vertTicks > 5) {
            BibirVariables.phasingVert = false;
            vertTicks = 0;
            vertTicksDelay = 60;
        }
        if (mc.gameSettings.keyBindSneak.isKeyDown() && vertTicksDelay <= 0) {
            vertTicks++;
            BibirVariables.phasingVert = true;
        }
        ChatUtil.addChatMessage(String.format("%d %d", vertTicks, vertTicksDelay), true);
        if (vertTicksDelay > 0)
            vertTicksDelay--;
    }

    @Subscribe
    public void onPacket(EventPacket event) {
        if (event.isCancelled()) return;

        if (!mc.playerController.getHittingBlock()) {
            return;
        }
        if (!isPhasing) {
            startY = mc.thePlayer.getEntityBoundingBox().minY;
        }
        isPhasing = true;
        if (event.getPacket() instanceof C03PacketPlayer) {
            mc.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK, mc.objectMouseOver.getBlockPos(), EnumFacing.UP));
            for (int i = 0; i < 2; i++) {
                mc.thePlayer.sendQueue.getNetworkManager().sendPacket(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY, mc.thePlayer.posZ, mc.thePlayer.onGround));
            }
        }
    }
}
