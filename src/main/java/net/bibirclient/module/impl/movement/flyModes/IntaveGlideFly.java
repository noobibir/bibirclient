package net.bibirclient.module.impl.movement.flyModes;

import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.util.LinkedHashMap;

public class IntaveGlideFly extends FlyMode {
    private static final double GRAVITY = 0.08;
    private static final double FRICTION = 0.98;
    private static final double BOOST = 0.07;
    private static final int BOOST_TICKS = 3;
    private static final double SOFT_LAND_VY = -0.08;

    private int boostLeft;
    private double nextBaseVy;
    private boolean wasAirborne;
    private int groundDelay;

    public IntaveGlideFly(Minecraft mc, Fly flyModule) {
        super(mc, flyModule);
        settings = new CategorySetting("fly mode settings", new LinkedHashMap<>());
    }

    @Override
    public void onEnable() {
        boostLeft = 0;
        nextBaseVy = 0;
        wasAirborne = false;
        groundDelay = 0;
    }

    @Override
    public void tick() {
        EntityPlayer p = mc.thePlayer;
        if (p == null) return;

        boolean jump = mc.gameSettings.keyBindJump.isPressed();
        boolean sneak = mc.gameSettings.keyBindSneak.isPressed();

        if (p.onGround) {
            handleGround(p, jump, sneak);
        } else {
            handleAir(p);
        }
    }

    private void handleGround(EntityPlayer p, boolean jump, boolean sneak) {
        if (wasAirborne) {
            wasAirborne = false;
            boostLeft = 0;
            nextBaseVy = 0;
            groundDelay = 1;
        }
        if (groundDelay > 0) { groundDelay--; return; }
        if (!jump || sneak) return;

        nextBaseVy = (0.42 - GRAVITY) * FRICTION;
        boostLeft = BOOST_TICKS;
        wasAirborne = true;
    }

    private void handleAir(EntityPlayer p) {
        wasAirborne = true;
        groundDelay = 0;

        if (boostLeft > 0) {
            double vy = nextBaseVy + BOOST;
            p.setVelocity(p.motionX, vy, p.motionZ);
            nextBaseVy = (vy - GRAVITY) * FRICTION;
            boostLeft--;
        } else {
            double vy = nextBaseVy;
            if (vy < SOFT_LAND_VY) {
                vy = SOFT_LAND_VY;
            }
            p.setVelocity(p.motionX, vy, p.motionZ);
            nextBaseVy = (vy - GRAVITY) * FRICTION;
        }
    }
}
