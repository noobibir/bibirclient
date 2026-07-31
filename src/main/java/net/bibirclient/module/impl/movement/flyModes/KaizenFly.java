package net.bibirclient.module.impl.movement.flyModes;

import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.bibirclient.event.impl.EventPacket;
import net.bibirclient.module.impl.movement.Fly;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.BooleanSetting;
import net.bibirclient.moduleSettings.settings.impl.basic.CategorySetting;
import net.bibirclient.moduleSettings.settings.impl.basic.FloatSetting;
import net.bibirclient.util.ChatUtil;
import net.bibirclient.util.MapBuilder;

public class KaizenFly extends FlyMode {
    private double playerY;
    private boolean didReceivePacket;
    private int flyTicksLeft;
    private final Item feather = Item.getByNameOrId("minecraft:feather");

    public KaizenFly(Minecraft mc, Fly flyModule) {
        super(mc, flyModule);

        settings = new CategorySetting("fly mode settings", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("flySpeed", new FloatSetting("fly speed", 0.1f, 0.01f, 3))
                .add("waitForFlying", new BooleanSetting("wait for flying packet", true))
                .getMap());
    }

    private int findFeather() {
        if (mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() == feather) {
            return -2;
        }

        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.thePlayer.inventory.getStackInSlot(i);
            if (itemStack == null) {
                continue;
            }

            Item item = itemStack.getItem();
            if (item == feather) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onEnable() {
        playerY = mc.thePlayer.posY;
        int slot = findFeather();

        if (slot == -1) {
            ChatUtil.addChatMessage("couldn't find a feather in the hotbar", true);
            flyModule.setToggled(false);
            flyModule.onDisable();
            flyModule.onToggle();
        }
        else if (slot != -2) {
            ItemStack itemStack = mc.thePlayer.inventory.getStackInSlot(slot);
            mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(slot));
            mc.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(itemStack));
        }
    }

    @Override
    public void packet(EventPacket e) {
        if (e.getPacket() instanceof S39PacketPlayerAbilities) {
            S39PacketPlayerAbilities packet = (S39PacketPlayerAbilities) e.getPacket();
            if (packet.isAllowFlying()) {
                didReceivePacket = true;
                flyTicksLeft = 100;
            }
        }
    }

    @Override
    public void tick() {
        if (!didReceivePacket) {
            return;
        }

        if (flyTicksLeft < 0) {
            flyModule.setToggled(false);
            flyModule.onDisable();
            return;
        }

        flyTicksLeft --;
        ChatUtil.addChatMessage("ticks left: " + flyTicksLeft, true);

        mc.thePlayer.motionX = 0;
        mc.thePlayer.motionY = 0;
        mc.thePlayer.motionZ = 0;

        float yaw = mc.thePlayer.rotationYaw;
        float speed = ((FloatSetting) settings.get().get("flySpeed")).getValue();

        boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
        boolean right = mc.gameSettings.keyBindRight.isKeyDown();
        boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
        boolean backward = mc.gameSettings.keyBindBack.isKeyDown();
        boolean up = mc.gameSettings.keyBindJump.isKeyDown();
        boolean down = mc.gameSettings.keyBindSneak.isKeyDown();

        double oldX = mc.thePlayer.posX;
        double oldZ = mc.thePlayer.posZ;

        if (left) {
            oldX += Math.sin(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
            oldZ += Math.cos(Math.toRadians(-yaw - 90) - (float)Math.PI) * speed;
        }
        if (right) {
            oldX += Math.sin(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
            oldZ += Math.cos(Math.toRadians(-yaw + 90) - (float)Math.PI) * speed;
        }
        if (forward) {
            oldX -= Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            oldZ -= Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (backward) {
            oldX += Math.sin(Math.toRadians(-yaw) - (float)Math.PI) * speed;
            oldZ += Math.cos(Math.toRadians(-yaw) - (float)Math.PI) * speed;
        }
        if (up) {
            playerY += speed;
        }
        if (down) {
            playerY -= speed;
        }

        mc.thePlayer.setPosition(oldX, playerY, oldZ);
    }
}