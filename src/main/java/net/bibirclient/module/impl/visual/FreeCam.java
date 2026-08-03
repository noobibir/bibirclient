package net.bibirclient.module.impl.visual;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Subscribe;
import net.bibirclient.BibirClient;
import net.bibirclient.BibirVariables;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.IntSetting;

import javax.vecmath.Vector3f;

@ModuleInfo(name = "FreeCam", category = Category.Visual, description = "")
public class FreeCam extends Module {
    public double cameraX, cameraY, cameraZ;
    public double prevcameraX, prevcameraY, prevcameraZ;
    boolean oldForward, oldBackward, oldRight, oldLeft, oldJump, oldSneak;

    public FreeCam() {
        settings.addSetting("speed", new FloatSetting("speed", 0.5f, 0, 5));
    }

    @Override
    public void onEnable() {
        BibirVariables.cameraClip = true;
        if (mc.thePlayer != null) {
            cameraX = mc.thePlayer.posX;
            cameraY = mc.thePlayer.posY;
            cameraZ = mc.thePlayer.posZ;
            prevcameraX = cameraX;
            prevcameraY = cameraY;
            prevcameraZ = cameraZ;
        }
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        BibirVariables.cameraClip = BibirClient.INSTANCE.getModuleManager().getModule(CameraClip.class).isToggled();
    }

    @Subscribe
    public void onTick(EventTick event) {
        if (event.getPhase() == EventPhase.ON)  {
            mc.gameSettings.keyBindForward.setPressed(oldForward);
            mc.gameSettings.keyBindBack.setPressed(oldBackward);
            mc.gameSettings.keyBindRight.setPressed(oldRight);
            mc.gameSettings.keyBindLeft.setPressed(oldLeft);
            mc.gameSettings.keyBindJump.setPressed(oldJump);
            mc.gameSettings.keyBindSneak.setPressed(oldSneak);
            return;
        }
        if (event.getPhase() != EventPhase.PRE) return;
        oldForward = mc.gameSettings.keyBindForward.isKeyDown();
        oldBackward = mc.gameSettings.keyBindBack.isKeyDown();
        oldRight = mc.gameSettings.keyBindRight.isKeyDown();
        oldLeft = mc.gameSettings.keyBindLeft.isKeyDown();
        oldJump = mc.gameSettings.keyBindJump.isKeyDown();
        oldSneak = mc.gameSettings.keyBindSneak.isKeyDown();
        mc.gameSettings.keyBindForward.setPressed(false);
        mc.gameSettings.keyBindBack.setPressed(false);
        mc.gameSettings.keyBindRight.setPressed(false);
        mc.gameSettings.keyBindLeft.setPressed(false);
        mc.gameSettings.keyBindJump.setPressed(false);
        mc.gameSettings.keyBindSneak.setPressed(false);

        Vector3f moveVec = new Vector3f(0,0, 0);
        {
            if (oldForward) moveVec.x +=1;
            if (oldBackward) moveVec.x -= 1;
            if (oldRight) moveVec.z -= 1;
            if (oldLeft) moveVec.z += 1;
            if (oldJump) moveVec.y += 1;
            if (oldSneak) moveVec.y -= 1;
        }

        float yaw = (float)Math.toRadians(mc.thePlayer.rotationYaw);

        double forwardX = -Math.sin(yaw);
        double forwardZ =  Math.cos(yaw);
        double forwardY = -Math.sin(Math.toRadians(mc.thePlayer.rotationPitch));
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);

        double speed = get("speed", FloatSetting.class).getValue();;

        prevcameraX = cameraX;
        prevcameraY = cameraY;
        prevcameraZ = cameraZ;

        cameraX += (forwardX * moveVec.x + rightX * moveVec.z) * speed;
        cameraY += (forwardY * moveVec.x + moveVec.y) * speed;
        cameraZ += (forwardZ * moveVec.x + rightZ * moveVec.z) * speed;
    }
}