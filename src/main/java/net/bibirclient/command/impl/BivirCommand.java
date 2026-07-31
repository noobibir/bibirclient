package net.bibirclient.command.impl;

import net.bibirclient.command.Command;
import net.bibirclient.command.CommandInfo;
import net.bibirclient.util.BivirManager;
import net.bibirclient.util.ChatUtil;

@CommandInfo(
        name="bivir",
        description="bivir manager (friend manager)",
        usage=".bivir list | .bivir <add/remove> <name>"
)
public class BivirCommand extends Command {
    @Override
    public void execute(String... args) {
        if (args.length == 1) {
            if (args[0].equals("list")) {
                ChatUtil.addChatMessage("bivir list:", true);
                for (String bivirName : BivirManager.getBivirList()) {
                    ChatUtil.addChatMessage(" " + bivirName, true);
                }
            } else {
                ChatUtil.addChatMessage("Usage: ", true);
                ChatUtil.addChatMessage(this.getUsage(), true);
            }
        }
        else if (args.length == 2) {
            if (args[0].equals("add")) {
                BivirManager.addBivir(args[1]);
                ChatUtil.addChatMessage("added bivir: " + args[1], true);
                return;
            }
            if (args[0].equals("remove")) {
                BivirManager.removeBivir(args[1]);
                ChatUtil.addChatMessage("removed bivir: " + args[1], true);
                return;
            }
            ChatUtil.addChatMessage("Usage: ", true);
            ChatUtil.addChatMessage(this.getUsage(), true);
        }
        else {
            ChatUtil.addChatMessage("Usage: ", true);
            ChatUtil.addChatMessage(this.getUsage(), true);
            return;
        }
    }
}
