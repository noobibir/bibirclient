package net.bibirclient.module.impl.visual;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.Event3D;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSetting;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.render.ESPRender;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.util.AxisAlignedBB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.stream.Collectors;

@ModuleInfo(
        name="ESP",
        description="",
        category= Category.Visual
)
public class ESPModule extends Module {
    private final List<Integer> renderTargets = new ArrayList<>();
    public ESPModule() {
        settings.addSetting("mode", new ChoiceSetting("mode",
                new String[] {"full-box", "box-edges"}, "box-edges"));

        settings.addSetting("sizeX", new FloatSetting("box size x", 0.5f, 0, 1));
        settings.addSetting("sizeY", new FloatSetting("box size y", 0.5f, 0, 2));
        settings.addSetting("sizeZ", new FloatSetting("box size z", 0.5f, 0, 1));
        settings.addSetting("lineWidth", new FloatSetting("line width", 1, 0, 3));
        settings.addSetting("color", new ColorSetting("color"));
        settings.addSetting("useHitbox", new BooleanSetting("use collision box", true));
        settings.addSetting("targets", new MultiChoiceSetting("targets",
                new String[] {"players", "mobs"},
                new boolean[] {true, false}
        ));
    }

    @Subscribe
    private final Listener<EventPacket> eventPacketListener = new Listener<>(e -> {
        if (mc.thePlayer == null) {
            return;
        }

        boolean[] values = ((MultiChoiceSetting) settings.get().get("targets")).getValue();
        boolean players = values[0];
        boolean mobs = values[1];
        if (e.getPacket() instanceof S0FPacketSpawnMob && mobs) {
            S0FPacketSpawnMob packet = (S0FPacketSpawnMob) e.getPacket();
            renderTargets.add(packet.getEntityID());
        }
        else if (e.getPacket() instanceof S0CPacketSpawnPlayer && players) {
            S0CPacketSpawnPlayer packet = (S0CPacketSpawnPlayer) e.getPacket();
            if (packet.getEntityID() != mc.thePlayer.getEntityId()) {
                renderTargets.add(packet.getEntityID());
            }
        }
        else if (e.getPacket() instanceof S13PacketDestroyEntities) {
            S13PacketDestroyEntities packet = (S13PacketDestroyEntities) e.getPacket();
            Arrays.stream(packet.getEntityIDs())
                    .forEach(id -> renderTargets.remove(Integer.valueOf(id)));
        }
    });

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        boolean useHitbox = ((BooleanSetting) settings.get().get("useHitbox")).getValue();
        Setting sizeX = settings.get().get("sizeX");
        Setting sizeY = settings.get().get("sizeY");
        Setting sizeZ = settings.get().get("sizeZ");
        sizeX.isVisible = sizeY.isVisible = sizeZ.isVisible = !useHitbox;

        boolean boxEdges = ((ChoiceSetting) settings.get().get("mode")).getValue().equals("box-edges");
        Setting lineWidth = settings.get().get("lineWidth");
        lineWidth.isVisible = boxEdges;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        if (mc.theWorld == null) return;
        boolean[] values = ((MultiChoiceSetting) settings.get().get("targets")).getValue();
        boolean players = values[0];
        boolean mobs = values[1];
        renderTargets.clear();
        if (players) {
            renderTargets.addAll(mc.theWorld
                    .getEntities(EntityPlayer.class, (e) -> true)
                    .stream()
                    .map(Entity::getEntityId)
                    .filter(id -> id != mc.thePlayer.getEntityId())
                    .collect(Collectors.toList()));
        }

        if (mobs) {
            renderTargets.addAll(mc.theWorld
                    .getEntities(EntityMob.class, (e) -> true)
                    .stream()
                    .map(Entity::getEntityId)
                    .collect(Collectors.toList()));
        }
    }

    @Subscribe
    private final Listener<Event3D> event3DListener = new Listener<>(e -> {
        if (e.getPhase() != EventPhase.POST) return;

        String mode = ((ChoiceSetting) settings.get().get("mode")).getValue();
        float sizeX = ((FloatSetting) settings.get().get("sizeX")).getValue();
        float sizeY = ((FloatSetting) settings.get().get("sizeY")).getValue();
        float sizeZ = ((FloatSetting) settings.get().get("sizeZ")).getValue();
        float lineWidth = ((FloatSetting) settings.get().get("lineWidth")).getValue();
        ColorSetting trailColor = get("color", ColorSetting.class);
        GlStateManager.color(
                trailColor.getR() / 255.0f,
                trailColor.getG() / 255.0f,
                trailColor.getB() / 255.0f,
                trailColor.getA() / 255.0f
        );
        boolean useHitbox = ((BooleanSetting) settings.get().get("useHitbox")).getValue();

        float pt = e.getPartialTicks();
        try {
            for (int entityID : renderTargets) {
                Entity entity = mc.theWorld.getEntityByID(entityID);
                if (entity == null) {
                    continue;
                }
                AxisAlignedBB aabb;
                if (useHitbox) {
                    aabb = entity.getEntityBoundingBox();
                    double aabbSizeX = aabb.maxX - aabb.minX;
                    double aabbSizeY = aabb.maxY - aabb.minY;
                    double aabbSizeZ = aabb.maxZ - aabb.minZ;

                    aabb = new AxisAlignedBB(
                            MathUtil.lerp(pt, entity.prevPosX, entity.posX) - aabbSizeX / 2,
                            MathUtil.lerp(pt, entity.prevPosY, entity.posY),
                            MathUtil.lerp(pt, entity.prevPosZ, entity.posZ) - aabbSizeZ / 2,
                            MathUtil.lerp(pt, entity.prevPosX, entity.posX) + aabbSizeX / 2,
                            MathUtil.lerp(pt, entity.prevPosY, entity.posY) + aabbSizeY,
                            MathUtil.lerp(pt, entity.prevPosZ, entity.posZ) + aabbSizeZ / 2
                    );
                } else {
                    aabb = new AxisAlignedBB(
                            MathUtil.lerp(pt, entity.prevPosX, entity.posX) - sizeX / 2,
                            MathUtil.lerp(pt, entity.prevPosY, entity.posY),
                            MathUtil.lerp(pt, entity.prevPosZ, entity.posZ) - sizeZ / 2,
                            MathUtil.lerp(pt, entity.prevPosX, entity.posX) + sizeX / 2,
                            MathUtil.lerp(pt, entity.prevPosY, entity.posY) + sizeY,
                            MathUtil.lerp(pt, entity.prevPosZ, entity.posZ) + sizeZ / 2
                    );
                }

                GlStateManager.disableDepth();
                if (mode.equals("full-box")) {
                    ESPRender.simpleBox(aabb);
                }
                if (mode.equals("box-edges")) {
                    ESPRender.boxEdges(aabb, lineWidth);
                }
                GlStateManager.enableDepth();
            }
        } catch (ConcurrentModificationException ignored) {
            // received a remove entity packet while rendering
        }
    });
}
