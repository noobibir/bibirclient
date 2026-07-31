package net.bibirclient.command;

import net.minecraft.client.Minecraft;
import net.bibirclient.BibirClient;
import org.apache.commons.lang3.Validate;

import java.util.Arrays;
import java.util.List;

public abstract class Command {
    protected final static Minecraft mc = BibirClient.INSTANCE.getMC();

    private final String name;
    private final String description;
    private final String usage;
    private final List<String> aliases;

    public Command() {
        final CommandInfo commandInfo = this.getClass().getAnnotation(CommandInfo.class);
        Validate.notNull(commandInfo, "wrong annotation exception");
        name = commandInfo.name();
        description = commandInfo.description();
        usage = commandInfo.usage();
        aliases = Arrays.asList(commandInfo.aliases());
    }

    public boolean isAlias(final String str) {
        return (aliases.contains(str));
    }

    public void execute(String... args) {}

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getUsage() {
        return usage;
    }
}
