package net.bibirclient.command.impl;

import net.bibirclient.BibirClient;
import net.bibirclient.command.Command;
import net.bibirclient.command.CommandException;
import net.bibirclient.command.CommandInfo;
import net.bibirclient.util.ChatUtil;

@CommandInfo(
        name = "help",
        description = "print help message",
        usage = ".help",
        aliases = {"h"}
)
public class HelpCommand extends Command {
    @Override
    public void execute (String... args) throws CommandException {
        if (args.length != 0) {
            ChatUtil.addChatMessage("Usage: ", true);
            ChatUtil.addChatMessage(this.getUsage(), true);
        } else {
            ChatUtil.addChatMessage("list of commands", true);
            BibirClient.INSTANCE.getCommandManager()
                    .getCommands()
                    .values()
                    .stream()
                    .forEach((command -> {
                        if (command instanceof NotFoundCommand) {
                            return;
                        }
                        ChatUtil.addChatMessage(command.getName() + " - " + command.getDescription() + " - " + command.getUsage(), true);
                    }));
        }
    }
}
