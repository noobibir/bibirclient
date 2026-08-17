package net.bibirclient.module.impl.world;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.Event3D;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ESPSetting;
import net.bibirclient.util.ChatUtil;
import net.bibirclient.util.render.ESPRender;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

@ModuleInfo(name = "BedRaper", category = Category.World)
public class BedRaper extends Module {
    private S08PacketPlayerPosLook pkt;
    private boolean once = true;
    private boolean waitForPost = false;
    private boolean cancelC03 = false;
    private boolean started = false;
    private BlockPos blockpos;
    private Vec3 oldPlayerPos;

    public BedRaper() {
        ESPSetting esp = new ESPSetting("esp");
        ((FloatSetting) esp.get().get("boxSizeY")).setValue(1);
        settings.addSetting("esp", esp);
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        resetStates();
    }

    void resetStates() {
        pkt = null;
        once =true;
        waitForPost = false;
        cancelC03 = false;
        if(pkt != null) pkt.processPacket(mc.getNetHandler());
        blockpos = null;
        oldPlayerPos = null;
    }

    @Subscribe
    private void onUpdate(EventTick event) {
        BlockPos playerPos = mc.thePlayer.getPosition();

        if (blockpos == null) {
            for (int x = -4; x <= 4; x++) {
                for (int y = -4; y <= 4; y++) {
                    for (int z = -4; z <= 4; z++) {
                        BlockPos pos = playerPos.add(x, y, z);

                        if (mc.theWorld.getBlockState(pos).getBlock() == Blocks.bed) {
                            blockpos = pos;
                            break;
                        }
                    }
                }
            }
        }

        if (blockpos == null) return;
        if (once && event.getPhase() == EventPhase.PRE) {
            oldPlayerPos = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
            mc.thePlayer.setPosition(blockpos.getX() + 0.5, blockpos.getY() - 1, blockpos.getZ() + 0.5);
            ChatUtil.addChatMessage("pos set", true);
            once = false;
            waitForPost = true;
        }
        if (waitForPost && event.getPhase() == EventPhase.POST) {
            mc.thePlayer.setPosition(oldPlayerPos.xCoord, oldPlayerPos.yCoord, oldPlayerPos.zCoord);
            waitForPost = false;
            cancelC03 = true;
        }
        if (cancelC03 && event.getPhase() == EventPhase.PRE) {
            mc.thePlayer.setPosition(oldPlayerPos.xCoord, oldPlayerPos.yCoord, oldPlayerPos.zCoord);
            mc.thePlayer.motionX = 0;
            mc.thePlayer.motionY = 0;
            mc.thePlayer.motionZ = 0;
            if (!started){
                mc.playerController.clickBlock(blockpos, mc.objectMouseOver.sideHit);
                started = true;
            }
            if (mc.theWorld.getBlockState(blockpos).getBlock().getMaterial() != Material.air) {
                if (mc.playerController.onPlayerDamageBlock(blockpos, mc.objectMouseOver.sideHit)) {
                    mc.thePlayer.swingItem();
                }
            }else {
                resetStates();
            }
        }
    }

    @Subscribe
    private void onpacket(EventPacket event) {
        if (event.getPacket() instanceof C03PacketPlayer && cancelC03) {
            event.cancel();
        }
        if (event.getPacket() instanceof S08PacketPlayerPosLook) {
            S08PacketPlayerPosLook tp = (S08PacketPlayerPosLook) event.getPacket();
            ChatUtil.addChatMessage("tptp " + tp.toString(), true);
            event.cancel();
            pkt = tp;
        }
    }

    @Subscribe
    private void onRender3d(Event3D event) {
        if (blockpos == null) return;
        GlStateManager.disableDepth();
        ESPSetting esp = get("esp", ESPSetting.class);
        esp.renderESP(new Vec3(
                blockpos.getX() + 0.5f,
                blockpos.getY(),
                blockpos.getZ() + 0.5f
        ), event.getPartialTicks());
        GlStateManager.enableDepth();
    }
}
