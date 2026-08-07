package net.bibirclient.module.impl.player;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.event.impl.Event3D;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.MultiChoiceSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ColorSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ESPSetting;
import net.bibirclient.util.PacketUtil;
import net.bibirclient.util.render.ESPRender;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.util.Vec3;

import java.util.*;

@ModuleInfo(
        name="Blink",
        category= Category.Player,
        description=""
)
public class Blink extends Module {
    private List<Packet> packetsIn;
    private List<Packet> packetsOut;
    private List<Class<? extends Packet>> packetsSelected;
    private final HashMap<String, Class<? extends Packet>> nameToClass;
    private List<Vec3> trail;
    private Vec3 startPos;
    private int blinkTicks;
    private boolean disablePacketsListener = false;

    public Blink() {
        List<Class<? extends Packet>> packetInClasses = new ArrayList<>(PacketUtil.packetsIn);
        List<Class<? extends Packet>> packetOutClasses = new ArrayList<>(PacketUtil.packetsOut);

        packetsSelected = new ArrayList<>();
        nameToClass = new HashMap<>();

        List<String> packetInNames = new ArrayList<>();
        List<String> packetOutNames = new ArrayList<>();

        for (Class<? extends Packet> p : packetInClasses) {
            nameToClass.put(p.getSimpleName(), p);
            packetInNames.add(p.getSimpleName());
        }
        for (Class<? extends Packet> p : packetOutClasses) {
            nameToClass.put(p.getSimpleName(), p);
            packetOutNames.add(p.getSimpleName());
        }

        settings.addSetting("packetsIn", new MultiChoiceSetting(
                "incoming packets",
                packetInNames.toArray(new String[0]),
                new boolean[packetInNames.size()])
        );
        settings.addSetting("packetsOut", new MultiChoiceSetting(
                "outcoming packets",
                packetOutNames.toArray(new String[0]),
                new boolean[packetOutNames.size()])
        );

        settings.addSetting("pulse", new BooleanSetting("pulse", false));
        settings.addSetting("pulseTicks", new IntSetting("pulse ticks", 10, 0, 100));
        settings.addSetting("esp", new ESPSetting("esp start pos"));
        settings.addSetting("trail", new BooleanSetting("trail", false));
        settings.addSetting("trailColor", new ColorSetting("trail color"));
        packetsIn = new ArrayList<>();
        packetsOut = new ArrayList<>();
        trail = new ArrayList<>();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        packetsIn.clear();
        packetsOut.clear();
        trail.clear();
        startPos = mc.thePlayer.getPositionVector();
        if (get("trail", BooleanSetting.class).getValue()) {
            trail.add(startPos);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        releasePackets();
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        packetsSelected.clear();

        boolean[] selectedIn = ((MultiChoiceSetting) settings.get().get("packetsIn")).getValue();
        String[] pvaluesIn = ((MultiChoiceSetting) settings.get().get("packetsIn")).getpValues();
        boolean[] selectedOut = ((MultiChoiceSetting) settings.get().get("packetsOut")).getValue();
        String[] pvaluesOut = ((MultiChoiceSetting) settings.get().get("packetsOut")).getpValues();

        for (int i = 0; i < selectedIn.length; i++) {
            if (selectedIn[i]) {
                packetsSelected.add(nameToClass.get(pvaluesIn[i]));
            }
        }
        for (int i = 0; i < selectedOut.length; i++) {
            if (selectedOut[i]) {
                packetsSelected.add(nameToClass.get(pvaluesOut[i]));
            }
        }
    }

    private void releasePackets() {
        disablePacketsListener = true;
        while (!packetsOut.isEmpty()) {
            Packet p = packetsOut.get(0);
            packetsOut.remove(0);
            mc.thePlayer.sendQueue.addToSendQueue(p);
        }
        INetHandler netHandler = mc.getNetHandler();
        while (!packetsIn.isEmpty()) {
            Packet p = packetsIn.get(0);
            packetsIn.remove(0);
            try {
                p.processPacket(netHandler);
            } catch (Exception ignored) {}
        }
        disablePacketsListener = false;
    }

    @Subscribe
    public void onPacket (EventPacket e) {
        if (e.isCancelled() || disablePacketsListener) return;
        Packet p = e.getPacket();
        for (Class<? extends Packet> packetType : packetsSelected) {
            if (packetType.isInstance(p)) {
                if (e.isInbound()) {
                    packetsIn.add(p);
                    e.cancel();
                    break;
                }
                if (e.isOutbound()) {
                    packetsOut.add(p);
                    e.cancel();
                    break;
                }
            }
        }
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (mc.thePlayer == null || mc.theWorld == null) {
            toggled = false;
            this.onDisable();
        }

        if (get("trail", BooleanSetting.class).getValue()) {
            trail.add(mc.thePlayer.getPositionVector());
        }

        if (e.getPhase() != EventPhase.PRE) return;
        if (!get("pulse", BooleanSetting.class).getValue()) return;
        blinkTicks--;
        if (blinkTicks <= 0) {
            releasePackets();
            trail.clear();
            startPos = mc.thePlayer.getPositionVector();
            blinkTicks = get("pulseTicks", IntSetting.class).getValue();
        }
    }

    @Subscribe
    public void on3D (Event3D e) {
        if (e.getPhase() != EventPhase.POST) return;
        ESPSetting esp = get("esp", ESPSetting.class);
        if (startPos != null) {
            esp.renderESP(startPos, e.getPartialTicks());
        }
        if (get("trail", BooleanSetting.class).getValue()) {
            int trailColor = get("trailColor", ColorSetting.class).getColor();
            int r = (trailColor >> 16 & 255);
            int g = (trailColor >> 8 & 255);
            int b = (trailColor & 255);
            int a = (trailColor >> 24 & 255);

            GlStateManager.color(r / 255.0f, g / 255.0f, b / 255.0f, a / 255.0f);
            GlStateManager.disableDepth();
            ESPRender.lines(trail, 3);
            GlStateManager.enableDepth();
        }
    }
}
