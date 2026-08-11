package net.bibirclient.module.impl.misc;

import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.impl.combat.Backtrack;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.ChatUtil;
import net.bibirclient.util.MathUtil;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

@ModuleInfo(
        name="AttackDistanceLogger",
        description="shows attack distance when using backtrack",
        category= Category.Misc
)
public class AttackDistanceLogger extends Module {
    public AttackDistanceLogger() {
        settings.addSetting("minDist", new FloatSetting("min distance to log", 3, 0, 6));
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        if (e.isCancelled()) return;
        Backtrack backtrack = (Backtrack) BibirClient.INSTANCE.getModuleManager().getModule(Backtrack.class);
        if (!backtrack.isToggled() || !backtrack.isBacktracking()) return;
        Packet<?> packet = e.getPacket();
        if (packet instanceof C02PacketUseEntity) {
            C02PacketUseEntity packet1 = (C02PacketUseEntity) packet;
            if (packet1.getAction() == C02PacketUseEntity.Action.ATTACK) {
                Entity entity = packet1.getEntityFromWorld(mc.theWorld);
                Vec3 realPos = backtrack.getLastPosition();
                AxisAlignedBB aabb = new AxisAlignedBB(
                        realPos.xCoord - entity.width / 2,
                        realPos.yCoord,
                        realPos.zCoord - entity.width / 2,
                        realPos.xCoord + entity.width / 2,
                        realPos.yCoord + entity.height,
                        realPos.zCoord + entity.width / 2
                );
                Vec3 vec1 = mc.thePlayer.getPositionEyes(1);
                Vec3 vec2 = new Vec3(
                        MathHelper.clamp_double(vec1.xCoord, aabb.minX, aabb.maxX),
                        MathHelper.clamp_double(vec1.yCoord, aabb.minY, aabb.maxY),
                        MathHelper.clamp_double(vec1.zCoord, aabb.minZ, aabb.maxZ)
                );
                double distance = vec1.distanceTo(vec2);
                if (distance > get("minDist", FloatSetting.class).getValue()) {
                    ChatUtil.addChatMessage("attack distance: " + distance, true);
                }
            }
        }
    }
}
