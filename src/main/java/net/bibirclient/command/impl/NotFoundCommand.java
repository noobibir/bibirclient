package net.bibirclient.command.impl;

import net.bibirclient.command.Command;
import net.bibirclient.command.CommandException;
import net.bibirclient.command.CommandInfo;
import net.bibirclient.util.ChatUtil;

@CommandInfo(
        name = "notFound",
        description = "not found",
        usage = "",
        aliases = {}
)
public class NotFoundCommand extends Command {
    @Override
    public void execute (String... args) throws CommandException {
        ChatUtil.addChatMessage("command not found", true);
    }
}
