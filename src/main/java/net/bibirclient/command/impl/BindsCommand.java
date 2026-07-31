package net.bibirclient.command.impl;

import net.bibirclient.BibirClient;
import net.bibirclient.command.Command;
import net.bibirclient.command.CommandInfo;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleManager;
import net.bibirclient.util.ChatUtil;
import org.lwjgl.input.Keyboard;

@CommandInfo(
        name="binds",
        description="prints a list of all binds",
        usage=".binds"
)
public class BindsCommand extends Command {
    @Override
    public void execute(String... args) {
        if (args.length != 0) {
            ChatUtil.addChatMessage("Usage: ", true);
            ChatUtil.addChatMessage(this.getUsage(), true);
            return;
        }

        ChatUtil.addChatMessage("binds:", true);
        ModuleManager mm = BibirClient.INSTANCE.getModuleManager();
        for (Module m : mm.getModules().values()) {
            if (m.getKey() != 0) {
                ChatUtil.addChatMessage(" " + m.getName() + ": " + Keyboard.getKeyName(m.getKey()), true);
            }
        }
    }
}
