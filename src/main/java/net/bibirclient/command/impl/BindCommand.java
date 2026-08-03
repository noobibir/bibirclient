package net.bibirclient.command.impl;

import net.bibirclient.BibirClient;
import net.bibirclient.command.Command;
import net.bibirclient.command.CommandInfo;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleManager;
import net.bibirclient.util.ChatUtil;
import org.lwjgl.input.Keyboard;

@CommandInfo(
        name="bind",
        description="bind a module",
        usage=".bind <module> <key>"
)
public class BindCommand extends Command {
    @Override
    public void execute(String... args) {
        if (args.length != 2) {
            ChatUtil.addChatMessage("Usage: ", true);
            ChatUtil.addChatMessage(this.getUsage(), true);
            return;
        }

        String moduleName = args[0];
        String key = args[1].toUpperCase();

        ModuleManager mm = BibirClient.INSTANCE.getModuleManager();
        for (Module m : mm.getModules().values()) {
            if (m.getName().equalsIgnoreCase(moduleName)) {
                if (key.equals("NONE")) {
                    m.setKey(Keyboard.KEY_NONE);
                    ChatUtil.addChatMessage("unbound module " + m.getName(), true);
                    return;
                }

                int index = Keyboard.getKeyIndex(key);
                if (index == 0) {
                    ChatUtil.addChatMessage("invalid key: " + key, true);
                } else {
                    m.setKey(index);
                    ChatUtil.addChatMessage("bound module " + m.getName() + " to key " + key, true);
                }
                return;
            }
        }
    }
}
