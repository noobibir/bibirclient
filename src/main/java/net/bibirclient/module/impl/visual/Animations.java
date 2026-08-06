package net.bibirclient.module.impl.visual;

import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ListSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ItemTransform;
import net.bibirclient.ui.animations.Animation;
import net.bibirclient.ui.animations.AnimationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(
        name="Animations",
        description = "",
        category = Category.Visual
)
public class Animations extends Module {
    public Animations() {
        settings.addSetting("noEquip", new BooleanSetting("no equip reset", true));
        settings.addSetting("forceEquipOnHit", new BooleanSetting("force equip reset on hit", false));
        settings.addSetting("noSwing", new BooleanSetting("no swing", false));
        settings.addSetting("defTransform", new ItemTransform("default transform"));
        settings.addSetting("blockTransform", new ItemTransform("blocking transform"));
        settings.addSetting("customAnim", new BooleanSetting("use custom animation", false));
        settings.addSetting("animSpeed", new FloatSetting("speed", 10, 0, 20));
        settings.addSetting("frames", new ListSetting("frames", ItemTransform.class, new Object[]{ "transform" }));
    }

    @Override
    public void onSettingChanged() {
        super.onSettingChanged();
        AnimationManager am = BibirClient.INSTANCE.getAnimManager();
        am.selectedAnim = getAnim();
        am.noSwing = get("noSwing", BooleanSetting.class).getValue();
        am.defTransform = get("defTransform", ItemTransform.class).getAnimFrame();
        am.blockTransform = get("blockTransform", ItemTransform.class).getAnimFrame();
        am.noEquipReset = get("noEquip", BooleanSetting.class).getValue();
    }

    private Animation getAnim() {
        float speed = get("animSpeed", FloatSetting.class).getValue();
        Animation a = new Animation(new ArrayList<>(), speed);
        List<Setting> frameList = get("frames", ListSetting.class).getValues();
        if (frameList.isEmpty()) return null;
        boolean custom = get("customAnim", BooleanSetting.class).getValue();
        if (!custom) return null;
        for (Setting s : frameList) {
            a.addFrame(((ItemTransform) s).getAnimFrame());
        }
        return a;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        AnimationManager am = BibirClient.INSTANCE.getAnimManager();
        am.isEnabled = true;
        onSettingChanged();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        AnimationManager am = BibirClient.INSTANCE.getAnimManager();
        am.isEnabled = false;
    }

    @Subscribe
    public void onPacket(EventPacket e) {
        Packet p = e.getPacket();

        if (p instanceof C02PacketUseEntity) {
            C02PacketUseEntity p1 = (C02PacketUseEntity) p;
            if (p1.getAction() == C02PacketUseEntity.Action.ATTACK) {
                Entity entity = p1.getEntityFromWorld(mc.theWorld);
                if (entity instanceof EntityLivingBase &&
                        ((EntityLivingBase) entity).hurtTime < 9 &&
                        get("forceEquipOnHit", BooleanSetting.class).getValue()
                ) {
                    mc.entityRenderer.itemRenderer.resetEquippedProgress();
                }
            }
        }
    }
}
