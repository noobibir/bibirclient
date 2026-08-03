package net.bibirclient.module.impl.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.Event3D;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.impl.misc.AntiBot;
import net.bibirclient.module.impl.misc.Teams;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.ChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.AdvancedFloatRange;
import net.bibirclient.moduleSettings.settings.impl.complex.ESPSetting;
import net.bibirclient.util.BivirManager;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity.Action;
import net.minecraft.network.play.server.*;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.Vec3;

@ModuleInfo(
        name = "Backtrack",
        description = "",
        category = Category.Combat
)
public class Backtrack extends Module {
    private final List<Packet<?>> packets = new ArrayList<>();
    private final List<Packet<?>> packetsOut = new ArrayList<>();
    private Entity target;
    private Entity plannedTarget;
    private Vec3 lastPosition;
    private int serverPosX;
    private int serverPosY;
    private int serverPosZ;
    private boolean isBacktracking = false;
    private boolean disablePacketListener = false;
    private int timeTillNextBacktrack = 0;
    private int timeTillBacktrackStop = 0;
    private Teams teams;
    private AntiBot antiBot;
    private KillAura killaura;

    @Subscribe
    public void on3D (Event3D e) {
        if (this.lastPosition != null && this.isBacktracking && this.target != null) {
            ESPSetting esp = get("esp", ESPSetting.class);
            esp.renderESP(this.lastPosition, e.getPartialTicks());
        }
    }

    @Subscribe
    public void onPacket (EventPacket e) {
        if (mc.thePlayer == null) return;
        if (disablePacketListener) return;
        if (e.isCancelled()) return;

        Packet<?> packet = e.getPacket();

        if (!this.isBacktracking && packet instanceof C02PacketUseEntity) {
            C02PacketUseEntity packet1 = (C02PacketUseEntity) packet;
            Entity entity = packet1.getEntityFromWorld(mc.theWorld);
            if (entity instanceof EntityPlayer &&
                    isInRange(entity.getPositionVector()) &&
                    packet1.getAction() == Action.ATTACK &&
                    !teams.isTeam(entity) &&
                    !antiBot.isBot(entity)
            ) {
                this.setTarget(entity);
            }
        }

        if (this.isBacktracking && this.target != null) {
            if (packet instanceof C00Handshake ||
                    packet instanceof C00PacketServerQuery ||
                    packet instanceof S02PacketChat ||
                    packet instanceof S01PacketPong ||
                    packet instanceof S29PacketSoundEffect) {
                return;
            }

            if (packet instanceof S13PacketDestroyEntities) {
                List<Integer> entityIDs =
                        Arrays.stream(((S13PacketDestroyEntities)packet).getEntityIDs())
                                .boxed()
                                .collect(Collectors.toList());
                if (target == null) return;
                if (entityIDs.contains(this.target.getEntityId())) {
                    timeTillBacktrackStop = 0;
                }
            } else if (packet instanceof S06PacketUpdateHealth) {
                float health = ((S06PacketUpdateHealth)packet).getHealth();
                if (health <= 0.0F) {
                    timeTillBacktrackStop = 0;
                }
            } else if (packet instanceof S1CPacketEntityMetadata) {
                S1CPacketEntityMetadata packet1 = (S1CPacketEntityMetadata)packet;
                if (packet1.getEntityId() == this.target.getEntityId()) {
                    List<DataWatcher.WatchableObject> meta = packet1.func_149376_c();
                    meta.forEach((obj) -> {
                        if (obj.getDataValueId() != 6) return;
                        if (obj.getObjectType() != 3) return;
                        Object objValue = obj.getObject();
                        if (objValue == null) return;
                        float value = (Float)objValue;
                        if (value <= 0.0F) {
                            timeTillBacktrackStop = 0;
                        }
                    });
                }
            } else if (packet instanceof C02PacketUseEntity) {
                C02PacketUseEntity packet1 = (C02PacketUseEntity) packet;
                if (packet1.getAction() == Action.ATTACK) {
                    boolean resetOnAttack = ((BooleanSetting)this.settings.get().get("resetOnAttack")).getValue();
                    if (isBacktracking && resetOnAttack) {
                        int maxHurtTime = ((IntSetting) this.settings.get().get("resetHurtTime")).getValue();
                        if (packet1.getEntityFromWorld(this.mc.theWorld) == this.target && this.target.hurtResistantTime <= maxHurtTime) {
                            this.timeTillBacktrackStop = 1;
                            this.timeTillNextBacktrack = 1;
                        }
                    }
                }
            } else if (packet instanceof S12PacketEntityVelocity) {
                S12PacketEntityVelocity packet1 = (S12PacketEntityVelocity) packet;
                if (packet1.getEntityID() == mc.thePlayer.getEntityId()) {
                    if (!get("velocity", BooleanSetting.class).getValue()) {
                        return;
                    }
                }
            }

            if (packet instanceof S14PacketEntity) {
                S14PacketEntity packet1 = (S14PacketEntity) packet;
                if (packet1.getEntityId() != this.target.getEntityId()) {
                    return;
                }

                this.serverPosX += packet1.getPosX();
                this.serverPosY += packet1.getPosY();
                this.serverPosZ += packet1.getPosZ();
                this.lastPosition = new Vec3(this.serverPosX / 32.0F,
                        this.serverPosY / 32.0F,
                        this.serverPosZ / 32.0F);
                this.packets.add(packet);
                e.cancel();
            } else if (packet instanceof S18PacketEntityTeleport) {
                S18PacketEntityTeleport packet1 = (S18PacketEntityTeleport)packet;
                if (packet1.getEntityId() != this.target.getEntityId()) {
                    return;
                }

                this.serverPosX = packet1.getX();
                this.serverPosY = packet1.getY();
                this.serverPosZ = packet1.getZ();
                this.lastPosition = new Vec3((double)this.serverPosX / (double)32.0F, (double)this.serverPosY / (double)32.0F, (double)this.serverPosZ / (double)32.0F);
                this.packets.add(packet);
                e.cancel();
            } else if (e.isInbound()) {
                this.packets.add(packet);
                e.cancel();
            } else if (e.isOutbound() && get("delayOutgoing", BooleanSetting.class).getValue()) {
                this.packetsOut.add(packet);
                e.cancel();
            }
        }
    }

    @Subscribe
    public void onUpdate(EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;
        if (this.isBacktracking) {
            --this.timeTillBacktrackStop;
            if (this.timeTillBacktrackStop <= 0) {
                this.reset();
                return;
            }

            if (this.target != null && this.lastPosition != null && !this.isInRange(this.lastPosition)) {
                this.reset();
                return;
            }

            if (this.mc.theWorld == null || this.mc.thePlayer == null) {
                this.reset();
                return;
            }

            boolean isSmart = ((BooleanSetting)this.settings.get().get("smart")).getValue();
            if (this.isGettingCloser(this.target, true) && isSmart) {
                this.reset();
            }
        } else {
            --this.timeTillNextBacktrack;
            if (this.timeTillNextBacktrack <= 0) {
                if (get("onlyKA", BooleanSetting.class).getValue() && !killaura.isToggled()) {
                    return;
                }

                if (this.plannedTarget == null) {
                    return;
                }

                if (!this.isInRange(this.plannedTarget.getPositionVector())) {
                    return;
                }

                boolean isSmart = ((BooleanSetting)this.settings.get().get("smart")).getValue();
                if (this.isGettingCloser(this.plannedTarget, false) && isSmart) {
                    return;
                }

                this.start(this.plannedTarget);
                this.plannedTarget = null;
            }
        }
    }

    public Backtrack() {
        this.settings.addSetting("delayMode", new ChoiceSetting("delay mode", new String[]{"small", "big", "int-limit"}, "small"));
        this.settings.addSetting("delay1", new FloatRangeSetting("backtrack delay", 0.3F, 0.5F, 0.0F, 10.0F));
        this.settings.addSetting("delay2", new FloatRangeSetting("next backtrack delay", 0.1F, 0.1F, 0.0F, 1.0F));
        this.settings.addSetting("delay3", new AdvancedFloatRange("backtrack delay", 0.05F, 0.1F, 0.0F, 0.5F));
        this.settings.addSetting("delay4", new AdvancedFloatRange("next backtrack delay", 0.2F, 0.3F, 0.0F, 1.0F));
        this.settings.addSetting("smart", new BooleanSetting("smart", true));
        this.settings.addSetting("delayOutgoing", new BooleanSetting("delay outgoing packets", true));
        this.settings.addSetting("range", new FloatRangeSetting("backtrack range", 2.0F, 4.0F, 0.0F, 10.0F));
        this.settings.addSetting("resetOnAttack", new BooleanSetting("reset on attack", false));
        this.settings.addSetting("resetHurtTime", new IntSetting("attack reset max hurt time", 5, 0, 20));
        this.settings.addSetting("velocity", new BooleanSetting("delay velocity", false));
        this.settings.addSetting("onlyKA", new BooleanSetting("only on killaura", false));
        this.settings.addSetting("esp", new ESPSetting("esp"));

        this.settings.get().get("delay1").isVisible = false;
        this.settings.get().get("delay2").isVisible = false;
        this.settings.get().get("delay3").isVisible = true;
        this.settings.get().get("delay4").isVisible = true;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        teams = (Teams) BibirClient.INSTANCE.getModuleManager().getModule(Teams.class);
        antiBot = (AntiBot) BibirClient.INSTANCE.getModuleManager().getModule(AntiBot.class);
        killaura = (KillAura) BibirClient.INSTANCE.getModuleManager().getModule(KillAura.class);
    }

    private float getDelayTillStop() {
        switch (((ChoiceSetting)this.settings.get().get("delayMode")).getValue()) {
            case "small":
                return ((AdvancedFloatRange)this.settings.get().get("delay3")).getRandomBetween();
            case "big":
                return ((FloatRangeSetting)this.settings.get().get("delay1")).getRandomBetween();
            case "int-limit":
                return (float)Integer.MAX_VALUE;
            default:
                return 1.0F;
        }
    }

    private float getDelayTillStart() {
        switch (((ChoiceSetting)this.settings.get().get("delayMode")).getValue()) {
            case "small":
                return ((AdvancedFloatRange)this.settings.get().get("delay4")).getRandomBetween();
            case "big":
                return ((FloatRangeSetting)this.settings.get().get("delay2")).getRandomBetween();
            case "int-limit":
            default:
                return 1.0F;
        }
    }

    public void setTarget(Entity target) {
        this.plannedTarget = target;
    }

    public Entity getTarget() {
        return this.target;
    }

    public Vec3 getLastPosition() {
        return this.lastPosition;
    }

    public boolean isBacktracking() {
        return this.isBacktracking;
    }

    public void onDisable() {
        this.reset();
        super.onDisable();
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        String delayMode = ((ChoiceSetting)this.settings.get().get("delayMode")).getValue();
        boolean small = delayMode.equals("small");
        boolean big = delayMode.equals("big");
        Setting delay1 = this.settings.get().get("delay1");
        Setting delay2 = this.settings.get().get("delay2");
        Setting delay3 = this.settings.get().get("delay3");
        Setting delay4 = this.settings.get().get("delay4");
        delay1.isVisible = delay2.isVisible = big;
        delay3.isVisible = delay4.isVisible = small;
    }

    private void start(Entity e) {
        this.packets.clear();
        this.packetsOut.clear();
        this.target = e;
        this.lastPosition = e.getPositionVector();
        this.serverPosX = e.serverPosX;
        this.serverPosY = e.serverPosY;
        this.serverPosZ = e.serverPosZ;
        this.isBacktracking = true;
        this.timeTillBacktrackStop = Math.round(this.getDelayTillStop() * 20.0F);
    }

    private boolean isGettingCloser(Entity e, boolean whileBacktrack) {
        if (whileBacktrack) {
            double dx1 = e.posX - this.mc.thePlayer.posX;
            double dy1 = e.posY - this.mc.thePlayer.posY;
            double dz1 = e.posZ - this.mc.thePlayer.posZ;
            double dx2 = this.lastPosition.xCoord - this.mc.thePlayer.posX;
            double dy2 = this.lastPosition.yCoord - this.mc.thePlayer.posY;
            double dz2 = this.lastPosition.zCoord - this.mc.thePlayer.posZ;
            double d1 = Math.sqrt(dx1 * dx1 + dy1 * dy1 + dz1 * dz1);
            double d2 = Math.sqrt(dx2 * dx2 + dy2 * dy2 + dz2 * dz2);
            return d1 > d2;
        } else {
            double dx1 = e.prevPosX - this.mc.thePlayer.posX;
            double dy1 = e.prevPosY - this.mc.thePlayer.posY;
            double dz1 = e.prevPosZ - this.mc.thePlayer.posZ;
            double dx2 = e.posX - this.mc.thePlayer.posX;
            double dy2 = e.posY - this.mc.thePlayer.posY;
            double dz2 = e.posZ - this.mc.thePlayer.posZ;
            double d1 = Math.sqrt(dx1 * dx1 + dy1 * dy1 + dz1 * dz1);
            double d2 = Math.sqrt(dx2 * dx2 + dy2 * dy2 + dz2 * dz2);
            return d1 > d2;
        }
    }

    private void reset() {
        NetHandlerPlayClient handler = this.mc.getNetHandler();

        disablePacketListener = true;

        while (!this.packetsOut.isEmpty()) {
            Packet p = this.packetsOut.get(0);
            if (p == null) continue;
            try {
                mc.thePlayer.sendQueue.addToSendQueue(p);
            } catch (Exception ignored) {}
            this.packetsOut.remove(0);
        }

        while(!this.packets.isEmpty()) {
            Packet p = this.packets.get(0);
            if (p == null) continue;
            try {
                p.processPacket(handler);
            } catch (Exception ignored) {}
            this.packets.remove(0);
        }

        disablePacketListener = false;

        if (this.target != null) {
            this.target.serverPosX = this.serverPosX;
            this.target.serverPosY = this.serverPosY;
            this.target.serverPosZ = this.serverPosZ;
            this.target.posX = this.lastPosition.xCoord;
            this.target.posY = this.lastPosition.yCoord;
            this.target.posZ = this.lastPosition.zCoord;
            this.target = null;
        }

        this.lastPosition = null;
        this.isBacktracking = false;
        this.timeTillNextBacktrack = Math.round(this.getDelayTillStart() * 20.0F);
    }

    private boolean isInRange(Vec3 pos) {
        float minRange = ((FloatRangeSetting)this.settings.get().get("range")).getValue1();
        float maxRange = ((FloatRangeSetting)this.settings.get().get("range")).getValue2();
        float distance = (float)this.mc.thePlayer.getPositionVector().distanceTo(pos);
        return distance >= minRange && distance <= maxRange;
    }
}
