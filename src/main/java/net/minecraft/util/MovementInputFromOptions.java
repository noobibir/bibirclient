package net.minecraft.util;

import me.zero.alpine.event.EventPhase;
import net.bibirclient.BibirClient;
import net.bibirclient.BibirVariables;
import net.bibirclient.event.impl.EventTick;
import net.minecraft.client.settings.GameSettings;

public class MovementInputFromOptions extends MovementInput
{
    private final GameSettings gameSettings;

    public MovementInputFromOptions(GameSettings gameSettingsIn) {
        this.gameSettings = gameSettingsIn;
    }

    public void updatePlayerMoveState() {
        this.moveStrafe = 0.0F;
        this.moveForward = 0.0F;

        if (this.gameSettings.keyBindForward.isKeyDown()) {
            this.moveForward = 1;
        }
        if (this.gameSettings.keyBindBack.isKeyDown()) {
            this.moveForward--;
        }
        if (this.gameSettings.keyBindLeft.isKeyDown()) {
            this.moveStrafe = 1;
        }
        if (this.gameSettings.keyBindRight.isKeyDown()) {
            this.moveStrafe--;
        }

        this.jump = this.gameSettings.keyBindJump.isKeyDown();
        this.sneak = this.gameSettings.keyBindSneak.isKeyDown() || BibirVariables.phaseSneak;
        BibirClient.BUS.post(new EventTick(EventPhase.ON));

        float[] newInput = BibirClient.INSTANCE.getRotationManager().getStrafe(this.moveStrafe, this.moveForward);
        this.moveStrafe = newInput[0];
        this.moveForward = newInput[1];

        if (this.sneak) {
            this.moveStrafe = (float) ((double) this.moveStrafe * 0.3D);
            this.moveForward = (float) ((double) this.moveForward * 0.3D);
        }
    }
}
