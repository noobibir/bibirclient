package net.bibirclient;

import de.florianmichael.viamcp.ViaMCP;
import me.zero.alpine.bus.EventBus;
import me.zero.alpine.bus.EventManager;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import me.zero.alpine.listener.Subscriber;
import net.bibirclient.module.Module;
import net.bibirclient.module.impl.misc.DiscordRPCModule;
import net.bibirclient.ui.animations.AnimationManager;
import net.bibirclient.util.BivirManager;
import net.bibirclient.util.Hotbar;
import net.minecraft.client.Minecraft;
import lombok.Getter;
import net.bibirclient.ui.clickgui.ClickGUI;
import net.bibirclient.command.CommandManager;
import net.bibirclient.event.impl.PostClientInit;
import net.bibirclient.event.impl.EventKey;
import net.bibirclient.module.ModuleManager;
import net.bibirclient.util.clickerUtil.ClickerManager;
import net.bibirclient.util.rotUtil.RotationManager;
import net.minecraft.client.gui.GuiMainMenu;
import org.lwjgl.opengl.Display;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;
import java.io.IOException;

@Getter
public enum BibirClient implements Subscriber {
    INSTANCE;

    public static final Minecraft MC = Minecraft.getMinecraft();
    public long timeStarted;
    private ModuleManager moduleManager;
    private RotationManager rotationManager;
    private ClickerManager clickerManager;
    private CommandManager commandManager;
    private AnimationManager animManager;
    private Hotbar hotbar;
    private ClickGUI clickGUI;

    public final File clientFolder = new File("bibir-client");
    public final File configFolder = new File("bibir-client/config");
    public final File bindsFile = new File("bibir-client/binds.bibir");
    public final File defaultConfig = new File("bibir-client/config/default.bibir");
    public final File bivirFile = new File("bibir-client/bivirs.bibir");
    public final File accountsFile = new File("bibir-client/accounts.bibir");

    public static final EventBus BUS = EventManager.builder()
            .setName("root/bibir")
            .setSuperListeners()
            .build();

    final private String
            name = "bibir client",
            version = "v0.5",
            commandPrefix = ".",
            clientPrefix = "[BIBIR] ";

    public final void init () {
        Display.setTitle(name + " - " + version);
        BUS.subscribe(this);

        rotationManager = new RotationManager();
        commandManager = new CommandManager();
        clickerManager = new ClickerManager();
        animManager = new AnimationManager();
        moduleManager = new ModuleManager();
        hotbar = new Hotbar();
        clickGUI = new ClickGUI();
        moduleManager.registerModule(clickGUI);
        clickGUI.createScreen();
        ViaMCP.create();
        ViaMCP.INSTANCE.fixTransactions();

        try {
            clientFolder.mkdir();
            configFolder.mkdir();
            defaultConfig.createNewFile();
            bindsFile.createNewFile();
        } catch (SecurityException | IOException ignored) {}

        BUS.post(new PostClientInit());
        moduleManager.loadConfig(defaultConfig);
        moduleManager.loadBinds(bindsFile);
        BivirManager.load(bivirFile);
        MC.displayGuiScreen(new GuiMainMenu());
        playSound();

        timeStarted = System.currentTimeMillis();
    }

    private void playSound() {
        new Thread(() -> {
            try {
                Clip clip = AudioSystem.getClip();
                AudioInputStream inputStream = AudioSystem.getAudioInputStream(getClass().getResourceAsStream("/assets/minecraft/bibirclient/welcome_to_bibir.wav"));
                clip.open(inputStream);
                clip.start();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public Minecraft getMC() {return MC;}
    public String getName() {return name;}
    public String getVersion() {return version;}
    public String getCommandPrefix() {return commandPrefix;}
    public String getClientPrefix() {return clientPrefix;}
    public CommandManager getCommandManager() {return commandManager;}
    public RotationManager getRotationManager() {return rotationManager;}
    public ClickerManager getClickerManager() {return clickerManager;}
    public ModuleManager getModuleManager() {return moduleManager;}
    public AnimationManager getAnimManager() {return animManager;}
    public Hotbar getHotbar() {return hotbar;}
    public ClickGUI getClickGUI() {return clickGUI;}

    public final void shutdown () {
        Module drpc = moduleManager.getModule(DiscordRPCModule.class);
        if (drpc.isToggled()) {
            drpc.onDisable();
        }

        moduleManager.saveConfig(defaultConfig);
        moduleManager.saveBinds(bindsFile);
        BivirManager.save(bivirFile);
        BUS.unsubscribe(this);
    }

    @Subscribe
    private final Listener<EventKey> eventKeyListener = new Listener<>((e) -> {
        if (moduleManager != null) {
            moduleManager.getModules().values().forEach(module -> {
                if (module.getKey() == e.getKey()) {
                    module.toggle();
                }
            });
        }
        if (clickGUI.getKey() == e.getKey()) {
            clickGUI.toggle();
        }
    });
}