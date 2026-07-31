package net.bibirclient.command;

import net.minecraft.util.EnumChatFormatting;
import net.bibirclient.util.ChatUtil;

public class CommandException extends IllegalArgumentException {
    public CommandException(String message) {
        super(message);
        ChatUtil.addChatMessage(EnumChatFormatting.RED + message, false);
    }
}
