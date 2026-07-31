package net.bibirclient.command;

import lombok.Getter;
import net.bibirclient.BibirClient;
import net.bibirclient.command.impl.NotFoundCommand;
import net.bibirclient.util.ChatUtil;
import org.reflections.Reflections;

import java.util.*;

@Getter
public final class CommandManager {

    public static final String commandPrefix = BibirClient.INSTANCE.getCommandPrefix();

    private Map<String, Command> commands;

    public CommandManager() {
        this.init();
    }

    private void init() {
        this.commands = new HashMap<>();
        this.register();
    }

    private void register() throws CommandException {
        final Reflections reflections = new Reflections("net.bibirclient.command.impl");
        final Set<Class<? extends Command>> classes = reflections.getSubTypesOf(Command.class);

        for (Class<? extends Command> command : classes) {
            try {
                final Command cmd = command.newInstance();
                this.commands.put(cmd.getName(), cmd);
            } catch (InstantiationException | IllegalAccessException e) {
                System.out.println("Failed to initialize command: " + command.getName());
            }
        }
    }

    public boolean handleCommand(final String message) {
        if (message.isEmpty()) return false;
        final String[] args = message.substring(1).split(" ");

        if (message.equalsIgnoreCase(commandPrefix)) {
            ChatUtil.addChatMessage(String.format("type %shelp to get list of commands", commandPrefix), true);
            return true;
        }

        Command cmd = getCommand(args[0]);
        cmd.execute(Arrays.copyOfRange(args, 1, args.length));

        return true;
    }

    public Command getCommand(final String name) {
        final Command command = this.commands.get(name);
        if (command != null) {
            return command;
        }
        return this.commands
                .values()
                .stream()
                .filter(cmd -> cmd.isAlias(name))
                .findFirst()
                .orElse(new NotFoundCommand());
    }

    public Map<String, Command> getCommands() {
        return commands;
    }
}
