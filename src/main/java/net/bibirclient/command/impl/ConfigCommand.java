package net.bibirclient.command.impl;

import net.bibirclient.BibirClient;
import net.bibirclient.command.Command;
import net.bibirclient.command.CommandInfo;
import net.bibirclient.module.ModuleManager;
import net.bibirclient.util.ChatUtil;

import java.io.File;

@CommandInfo(
        name="config",
        description = "loads/saves a config",
        usage = ".config <load/save> <config name>"
)
public class ConfigCommand extends Command {
    @Override
    public void execute(String... args) {
        if (args.length != 2) {
            ChatUtil.addChatMessage("Usage: ", true);
            ChatUtil.addChatMessage(this.getUsage(), true);
            return;
        }

        ModuleManager mm = BibirClient.INSTANCE.getModuleManager();
        String action = args[0];
        String configName = args[1];
        if (!configName.endsWith(".bibir")) {
            configName += ".bibir";
        }
        File configFile = new File(BibirClient.INSTANCE.configFolder.getAbsolutePath() + "/" + configName);

        if (action.equals("load")) {
            if (!configFile.exists()) {
                ChatUtil.addChatMessage("couldn't find config " + configName, true);
                return;
            }
            mm.loadConfig(configFile);
            ChatUtil.addChatMessage("loaded", true);
        }
        if (action.equals("save")) {
            mm.saveConfig(configFile);
            ChatUtil.addChatMessage("saved", true);

        }
    }
}
