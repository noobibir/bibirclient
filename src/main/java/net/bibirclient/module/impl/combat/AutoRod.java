package net.bibirclient.module.impl.combat;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.Event3D;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.ModuleManager;
import net.bibirclient.module.impl.misc.AntiBot;
import net.bibirclient.module.impl.misc.Teams;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatRangeSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.ESPSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.RotationSetting;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.rotUtil.RotationManager;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ModuleInfo(
        name = "AutoRod",
        description = "",
        category = Category.Combat
)
public class AutoRod extends Module {
    // 0 = switch slot
    // 1 = throw rod
    // 2 = pick up rod
    private int plannedAction = 0;
    private int ticksTillAction = 0;

    private KillAura killAura;
    private Backtrack backtrack;
    private Teams teams;
    private AntiBot antiBot;

    Vec3 aimAt;
    private Entity target;
    private RotationManager rotManager;
    private RotationBase rot;
    private int prevSlot;
    private final List<Class<? extends Entity>> targetTypes = new ArrayList<>(Arrays.asList(EntityMob.class, EntityPlayer.class));

    public AutoRod() {
        settings.addSetting("range", new FloatRangeSetting("range", 3, 5, 0, 10));
        settings.addSetting("cooldown", new FloatRangeSetting("cooldown", 0.4f, 0.5f, 0, 4));
        settings.addSetting("throwDelay", new FloatRangeSetting("throw delay", 0.05f, 0.1f, 0, 0.5f));
        settings.addSetting("pickupDelay", new FloatRangeSetting("pickup delay", 0.3f, 0.4f, 0, 4));
        settings.addSetting("kaTarget", new BooleanSetting("take target from killaura", true));
        settings.addSetting("predictFactor", new FloatSetting("predictionFactor", 1, 0, 5));
        settings.addSetting("esp", new ESPSetting("esp"));
        settings.addSetting("rotation", new RotationSetting("rotations"));
    }

    @Override
    public void onEnable() {
        super.onEnable();

        ModuleManager mm = BibirClient.INSTANCE.getModuleManager();
        rotManager = BibirClient.INSTANCE.getRotationManager();
        backtrack = (Backtrack) mm.getModule(Backtrack.class);
        killAura = (KillAura) mm.getModule(KillAura.class);
        teams = (Teams) mm.getModule(Teams.class);
        antiBot = (AntiBot) mm.getModule(AntiBot.class);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (rot != null) {
            rotManager.removeRot(rot.id);
            rot = null;
        }
    }

    private int findRod() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemInSlot = mc.thePlayer.inventory.getStackInSlot(i);
            if (itemInSlot == null) continue;
            Item item = itemInSlot.getItem();
            if (item == null) continue;
            if (item == Items.fishing_rod) {
                return i;
            }
        }
        return -1;
    }

    private int getThrowDelay() {
        return Math.round(20 * ((FloatRangeSetting) settings.get().get("throwDelay")).getRandomBetween());
    }

    private int getCooldown() {
        return Math.round(20 * ((FloatRangeSetting) settings.get().get("cooldown")).getRandomBetween());
    }

    private int getPickupDelay() {
        return Math.round(20 * ((FloatRangeSetting) settings.get().get("pickupDelay")).getRandomBetween());
    }

    private Entity targetPriority(Entity a, Entity b) {
        if (a.getDistanceToEntity(mc.thePlayer) < b.getDistanceToEntity(mc.thePlayer)) {
            return a;
        } else {
            return b;
        }
    }

    private Entity findTarget() {
        boolean kaTarget = ((BooleanSetting) settings.get().get("kaTarget")).getValue();
        Entity target = null;

        if (kaTarget && killAura.isToggled() && killAura.getTarget() != null) {
            target = killAura.getTarget();
            float minRange = ((FloatRangeSetting) settings.get().get("range")).getValue1();
            float maxRange = ((FloatRangeSetting) settings.get().get("range")).getValue2();
            float distance = target.getDistanceToEntity(mc.thePlayer);
            if (distance < minRange || distance > maxRange) {
                target = null;
            }
        }
        else {
            float minRange = ((FloatRangeSetting) settings.get().get("range")).getValue1();
            float maxRange = ((FloatRangeSetting) settings.get().get("range")).getValue2();
            for (Class<? extends Entity> entityType : targetTypes) {
                List<Entity> entities = mc.theWorld.getEntities(entityType, entity -> {
                            float distance = entity.getDistanceToEntity(mc.thePlayer);
                            return (distance <= maxRange) && (distance >= minRange) && (entity != mc.thePlayer);
                        }
                );
                for (Entity entity : entities) {
                    boolean isBot = antiBot.isBot(entity);
                    boolean isTeam = teams.isTeam(entity);

                    if (isBot || isTeam) {
                        continue;
                    }

                    if (target == null) {
                        target = entity;
                    } else {
                        target = targetPriority(target, entity);
                    }
                }
            }
        }

        return target;
    }

    private void aimAtTarget(Entity e) {
        RotationSetting rotSetting = (RotationSetting) settings.get().get("rotation");

        if (backtrack.isToggled() && backtrack.isBacktracking() && backtrack.getTarget() == e) {
            aimAt = backtrack.getLastPosition();
        }
        else {
            aimAt = e.getPositionVector();

            float predictFactor = ((FloatSetting) settings.get().get("predictFactor")).getValue();
            aimAt.addVector(
                    e.motionX * predictFactor,
                    e.motionY * predictFactor,
                    e.motionZ * predictFactor
            );
        }

        Vec3 diff = mc.thePlayer.getPositionVector().subtract(aimAt);
        Pair<Float, Float> angles = MathUtil.vec2angles(diff);

        if (rot == null) {
            rot = rotSetting.getRotation(angles.getA(), angles.getB());
            rotManager.addRot(rot);
        }
        else {
            rot.setTargetYaw(angles.getA());
            rot.setTargetPitch(angles.getB());
        }
    }

    @Subscribe
    public void onUpdat(EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;

        if (target != null) {
            float minRange = ((FloatRangeSetting) settings.get().get("range")).getValue1();
            float maxRange = ((FloatRangeSetting) settings.get().get("range")).getValue2();
            float distance = mc.thePlayer.getDistanceToEntity(target);
            if (distance < minRange || distance > maxRange) {
                target = null;
            }
        }

        if (target == null) {
            target = findTarget();
        }

        ticksTillAction --;
        for (int i = 0; i < 3; i++) {
            if (ticksTillAction <= 0) {
                if (plannedAction == 0) {
                    int rodSlot = findRod();
                    if (rodSlot == -1) {
                        plannedAction = 0;
                        ticksTillAction = getCooldown();
                        return;
                    }

                    if (rodSlot == mc.thePlayer.inventory.currentItem) {
                        plannedAction = 1;
                        ticksTillAction = 0; // don't need to switch item
                        return;
                    }
                    prevSlot = mc.thePlayer.inventory.currentItem;
                    mc.playerController.sendSlotPacket(mc.thePlayer.inventory.getStackInSlot(rodSlot), rodSlot);
                    mc.thePlayer.inventory.currentItem = rodSlot;
                    plannedAction = 1;
                    ticksTillAction = getThrowDelay();
                } else if (plannedAction == 1 && target != null) {
                    mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem());
                    plannedAction = 2;
                    ticksTillAction = getPickupDelay();
                } else if (plannedAction == 2 && target != null) {
                    mc.playerController.sendSlotPacket(mc.thePlayer.inventory.getStackInSlot(prevSlot), prevSlot);
                    mc.thePlayer.inventory.currentItem = prevSlot;
                    plannedAction = 0;
                    ticksTillAction = getCooldown();

                    if (rot != null) {
                        rotManager.removeRot(rot.id);
                        rot = null;
                    }
                }
            }

            if (plannedAction != 0 && target != null) {
                aimAtTarget(target);
            }
        }
    }

    @Subscribe
    public void on3D (Event3D e) {
        if (e.getPhase() != EventPhase.POST) return;
        if (target == null || aimAt == null) {
            return;
        }

        ESPSetting esp = (ESPSetting) settings.get().get("esp");
        esp.renderESP(aimAt, e.getPartialTicks());
    }
}
