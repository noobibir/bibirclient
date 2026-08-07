package net.bibirclient.module.impl.combat;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.*;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.module.impl.misc.AntiBot;
import net.bibirclient.module.impl.misc.Teams;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.moduleSettings.settings.impl.complex.*;
import net.bibirclient.ui.animations.AnimationManager;
import net.bibirclient.ui.customFont.CustomFont;
import net.bibirclient.util.BivirManager;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.MathUtil;
import net.bibirclient.util.clickerUtil.Clicker;
import net.bibirclient.util.clickerUtil.ClickerManager;
import net.bibirclient.util.render.Render2d;
import net.bibirclient.util.rotUtil.RotationManager;
import net.bibirclient.util.rotUtil.rotTypes.RotationBase;
import net.minecraft.block.Block;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.*;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

@ModuleInfo(
        name = "KillAura",
        description = "attacks entities",
        category = Category.Combat
)
public class KillAura extends Module {
    private Clicker clicker;
    private RotationBase rotation;
    private Entity target = null;

    public KillAura() {
        settings.addSetting("clicking", new ClickerSetting("clicking"));
        settings.addSetting("attackRange", new FloatSetting("attack range", 3, 0, 6));
        settings.addSetting("scanRange", new FloatRangeSetting("scan range", 5, 6, 0, 10));
        settings.addSetting("keepSprint", new BooleanSetting("keep sprint", false));
        settings.addSetting("inv", new BooleanSetting("attack in inventory", false));
        settings.addSetting("attackOrderFix", new BooleanSetting("1.9 attack order fix", false));
        settings.addSetting("targets", new MultiChoiceSetting("targets",
                new String[] {"players", "mobs", "animals"}, new boolean[] {true, false, false}));
        settings.addSetting("targetPriority", new ChoiceSetting("priority mode",
                new String[] {"distance", "direction", "health"}, "distance"));
        settings.addSetting("rotations", new RotationSetting("rotations"));
        settings.addSetting("aimPoint", new AimPointSetting("aim point"));
        settings.addSetting("raycast", new BooleanSetting("ray cast", true));
        settings.addSetting("thruWalls", new BooleanSetting("raycast through walls", false));
        settings.addSetting("autoblock", new AutoblockSetting("autoblock"));
        settings.addSetting("esp", new ESPSetting("esp"));
        settings.addSetting("thud", new CategorySetting("target hud",
                new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                        .add("enabled", new BooleanSetting("enabled", true))
                        .add("x", new IntSetting("x", 0, -100, 100))
                        .add("y", new IntSetting("y", -20, -100, 100))
                        .add("background", new ColorSetting("background color", MathUtil.RGBA2Int(30, 30, 30, 200)))
                        .add("username", new ColorSetting("username color", MathUtil.RGBA2Int(255, 255, 255, 255)))
                        .add("health", new ColorSetting("health color", MathUtil.RGBA2Int(255, 30, 30, 255)))
                        .getMap()
        ));
    }

    public Entity getTarget() {
        return target;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        get("aimPoint", AimPointSetting.class).generateNoiseLayers();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        removeRot();
        removeClicker();
        target = null;
        BibirClient.INSTANCE.getAnimManager().fakeBlock = false;
    }

    private Entity distancePriority(Entity a, Entity b) {
        if (a.getDistanceToEntity(mc.thePlayer) < b.getDistanceToEntity(mc.thePlayer)) {
            return a;
        } else {
            return b;
        }
    }

    private Entity healthPriority(Entity a, Entity b) {
        float health1 = a.getDataWatcher().getWatchableObjectFloat(6);
        float health2 = b.getDataWatcher().getWatchableObjectFloat(6);
        if (health1 < health2) {
            return a;
        } else {
            return b;
        }
    }

    private Entity directionPriority(Entity a, Entity b) {
        float yaw = mc.thePlayer.rotationYaw;
        float yaw1 = MathUtil.vec2angles(mc.thePlayer.getPositionVector().subtract(a.getPositionVector())).getA();
        float yaw2 = MathUtil.vec2angles(mc.thePlayer.getPositionVector().subtract(b.getPositionVector())).getA();
        float diff1 = Math.abs(MathHelper.wrapAngleTo180_float(yaw - yaw1));
        float diff2 = Math.abs(MathHelper.wrapAngleTo180_float(yaw - yaw2));

        if (diff1 < diff2) {
            return a;
        } else {
            return b;
        }
    }

    //remove the rotation from rotation manager
    private void removeRot() {
        if (rotation != null) {
            BibirClient.INSTANCE.getRotationManager().removeRot(rotation.id);
            rotation = null;
        }
    }

    private void removeClicker() {
        if (clicker != null) {
            BibirClient.INSTANCE.getClickerManager().removeClicker(clicker.id);
            clicker = null;
        }
    }

    private boolean raytrace(Vec3 vecFrom, Vec3 rayVec, boolean thruBlocks, float vecLength) {
        Vec3 vecTo = vecFrom.add(rayVec.mult(vecLength));
        List<MovingObjectPosition> hits = new ArrayList<>();
        List<Entity> entities = mc.theWorld.getEntitiesInAABBexcluding(mc.thePlayer, AxisAlignedBB.fromBounds(
                vecFrom.xCoord, vecFrom.yCoord, vecFrom.zCoord,
                vecTo.xCoord, vecTo.yCoord, vecTo.zCoord
        ), (e) -> true);
        for (Entity e : entities) {
            MovingObjectPosition hit = e.getEntityBoundingBox().calculateIntercept(vecFrom, vecTo);
            if (hit == null || hit.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
                continue;
            }
            hit.typeOfHit = MovingObjectPosition.MovingObjectType.ENTITY;
            hit.entityHit = e;
            hits.add(hit);
        }
        if (!thruBlocks) {
            MovingObjectPosition hit = mc.theWorld.rayTraceBlocks(vecFrom, vecTo, false, false, false);
            if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                hits.add(hit);
            }
        }
        MovingObjectPosition closestHit = null;
        float minDistance = Float.MAX_VALUE;
        for (MovingObjectPosition h : hits) {
            float dist = (float) vecFrom.distanceTo(h.hitVec);
            if (dist < minDistance) {
                closestHit = h;
                minDistance = dist;
            }
        }
        if (closestHit == null) {
            return false;
        }
        if (closestHit.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) {
            return false;
        }
        if (closestHit.entityHit != target) {
            return false;
        }
        return true;
    }

    @Subscribe
    public void onRotTick (PostRotTick e) {
        if (target == null) {
            return;
        }

        if (mc.currentScreen != null && !get("inv", BooleanSetting.class).getValue()) {
            return;
        }

        boolean doRaycast = ((BooleanSetting) settings.get().get("raycast")).getValue();
        boolean thruWalls = ((BooleanSetting) settings.get().get("thruWalls")).getValue();
        float attackRange = ((FloatSetting) settings.get().get("attackRange")).getValue();
        boolean keepSprint = ((BooleanSetting) settings.get().get("keepSprint")).getValue();

        float yaw = e.getRotTicked().getCurrentYaw();
        float pitch = e.getRotTicked().getCurrentPitch();
        Vec3 lookVec = MathUtil.angles2vec(yaw, pitch);

        if (!doRaycast || raytrace(mc.thePlayer.getPositionEyes(1), lookVec, thruWalls, attackRange)) {
            boolean swingPre = !get("attackOrderFix", BooleanSetting.class).getValue();
            AutoblockSetting autoblock = get("autoblock", AutoblockSetting.class);

            if (swingPre) {
                mc.thePlayer.swingItem();
            }
            if (autoblock.doUnblock()) {
                mc.playerController.onStoppedUsingItem(mc.thePlayer);
            }
            mc.playerController.attackEntity(mc.thePlayer, target);

            ItemStack itemStack = BibirClient.INSTANCE.getHotbar().getItem();
            if (autoblock.isInteract() &&
                    Math.random() < autoblock.getBlockChance() &&
                    itemStack != null &&
                    itemStack.getItem() instanceof ItemSword) {
                mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, itemStack);
            }

            if (!swingPre) {
                mc.thePlayer.swingItem();
            }
            if (keepSprint) {
                mc.thePlayer.setSprinting(true);
            }
        }
    }

    @Subscribe
    public void onUpdate (EventTick e) {
        if (e.getPhase() != EventPhase.PRE || e.isCancelled()) return;

        float scanRange = ((FloatRangeSetting) settings.get().get("scanRange")).getRandomBetween();
        float scanRangeMax = ((FloatRangeSetting) settings.get().get("scanRange")).getMaxValue();
        ClickerSetting clicking = ((ClickerSetting) settings.get().get("clicking"));
        RotationSetting rotationSetting = (RotationSetting) settings.get().get("rotations");
        AimPointSetting aimPointSetting = (AimPointSetting) settings.get().get("aimPoint");

        if (target != null && (target.isDead)) {
            target = null;
            removeRot();
            removeClicker();
        }

        List<Entity> entities = new ArrayList<>();
        boolean[] selectedTargetTypes = get("targets", MultiChoiceSetting.class).getValue();
        for (Entity ent : mc.theWorld.loadedEntityList) {
            if (ent == mc.thePlayer) {
                continue;
            }
            if (mc.thePlayer.getDistanceToEntity(ent) > scanRange) {
                continue;
            }
            if (ent instanceof EntityPlayer && selectedTargetTypes[0]) {
                entities.add(ent);
            }
            else if (ent instanceof EntityMob && selectedTargetTypes[1]) {
                entities.add(ent);
            }
            else if (ent instanceof EntityAnimal && selectedTargetTypes[2]) {
                entities.add(ent);
            }
        }

        AntiBot antiBot = (AntiBot) BibirClient.INSTANCE.getModuleManager().getModule(AntiBot.class);
        Teams teams = (Teams) BibirClient.INSTANCE.getModuleManager().getModule(Teams.class);
        //search for target
        for (Entity entity : entities) {
            boolean isBot = antiBot.isBot(entity);
            boolean isTeam = teams.isTeam(entity);
            boolean isBivir = (entity instanceof EntityPlayer) && BivirManager.isBivir(((EntityPlayer) entity).getGameProfile().getName());

            if (isBot || isTeam || isBivir) {
                continue;
            }

            if (target == null) {
                target = entity;
                targetMaxHealth = 20;
            } else {
                String priorityMode = get("targetPriority", ChoiceSetting.class).getValue();
                switch (priorityMode) {
                    case "distance":
                        target = distancePriority(target, entity);
                        break;
                    case "health":
                        target = healthPriority(target, entity);
                        break;
                    case "direction":
                        target = directionPriority(target, entity);
                        break;
                }
                if (target == entity) {
                    targetMaxHealth = 20;
                }
            }
        }

        Backtrack backtrack = (Backtrack) BibirClient.INSTANCE.getModuleManager().getModule(Backtrack.class);
        AnimationManager animManager = BibirClient.INSTANCE.getAnimManager();
        RotationManager rotManager = BibirClient.INSTANCE.getRotationManager();
        ClickerManager clickerManager = BibirClient.INSTANCE.getClickerManager();
        //rotate to target
        if (target != null) {
            if (backtrack.isToggled()) {
                backtrack.setTarget(target);
            }
            float targetDistance = mc.thePlayer.getDistanceToEntity(target);
            float health = target.getDataWatcher().getWatchableObjectFloat(6);
            if (health > targetMaxHealth) {
                targetMaxHealth = health;
            }
            targetHealth = health;

            // remove target
            if (targetDistance > scanRangeMax) {
                target = null;
                removeRot();
                removeClicker();
            }
            // rotate
            else {
                AutoblockSetting autoblock = get("autoblock", AutoblockSetting.class);
                if (autoblock.isFake() && targetDistance < autoblock.getBlockRange()) {
                    animManager.fakeBlock = true;
                }

                Pair<Float, Float> aimPoint = aimPointSetting.getAimPointForEntity(target);
                float yaw = aimPoint.getA();
                float pitch = aimPoint.getB();

                if (rotation == null) {
                    //set rotation
                    rotation = rotationSetting.getRotation(yaw, pitch);
                    clicker = new Clicker(clicking);
                    rotManager.addRot(rotation);
                    clickerManager.addClicker(clicker);
                } else if (rotManager.getCurrentRot() != null) {
                    //change rotation
                    rotation.setTargetYaw(yaw);
                    rotation.setTargetPitch(pitch);
                }
            }
        } else {
            animManager.fakeBlock = false;
        }
    }

    private float targetMaxHealth = 20;
    private float targetHealth = 20;
    private final CustomFont font = new CustomFont("Segoe UI", 24, 0, true, true);

    @Subscribe
    public void on2D (Event2D e) {
        CategorySetting targethud = get("thud", CategorySetting.class);
        boolean enabled = ((BooleanSetting) targethud.get().get("enabled")).getValue();
        if (!enabled) return;
        if (target == null || !(target instanceof EntityPlayer)) return;

        float x = e.getSr().getScaledWidth() / 2.0f - 100 + ((IntSetting) targethud.get().get("x")).getValue();
        float y = e.getSr().getScaledHeight() / 2.0f - 20 + ((IntSetting) targethud.get().get("y")).getValue();
        int bgColor = ((ColorSetting) targethud.get().get("background")).getColor();
        int usernameColor = ((ColorSetting) targethud.get().get("username")).getColor();
        int healthColor = ((ColorSetting) targethud.get().get("health")).getColor();

        Render2d.rectWithSmoothCorners2(
                x, y,
                200, 40,
                5, 20,
                bgColor, true
        );
        font.drawString(((EntityPlayer) target).getGameProfile().getName(), x + 2, y + 2, usernameColor);
        Render2d.rectWithSmoothCorners2(
                x + 10,
                y + font.getHeight() + 5,
                targetHealth / targetMaxHealth * 180.0f,
                5, 2, 20,
                healthColor, true
        );
    }

    @Subscribe
    public void on3D (Event3D e) {
        if (e.getPhase() != EventPhase.POST) return;
        if (target == null) {
            return;
        }

        float partialTicks = e.getPartialTicks();
        ESPSetting esp = (ESPSetting) settings.get().get("esp");
        esp.renderESP(MathUtil.lerp(partialTicks,
                new Vec3(target.prevPosX, target.prevPosY, target.prevPosZ),
                new Vec3(target.posX, target.posY, target.posZ)), partialTicks);
    }
}