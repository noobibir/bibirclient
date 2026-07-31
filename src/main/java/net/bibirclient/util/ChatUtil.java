package net.bibirclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.bibirclient.BibirClient;

public final class ChatUtil {

    static final Minecraft mc = BibirClient.INSTANCE.getMC();

    public static String fix(String str) {
        return str
                .replace("&", "§")
                .replace(">>", "→")
                .replace("<<", "←")
                .replace("->", "→")
                .replace("<-", "←");
    }

    public static void addChatMessage(final String msg, final boolean prefix) {
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }

        if (prefix) {
            mc.thePlayer.addChatMessage(new ChatComponentText(fix(BibirClient.INSTANCE.getClientPrefix()) + fix(msg)));
        } else {
            mc.thePlayer.addChatMessage(new ChatComponentText(fix(msg)));
        }
    }

}
