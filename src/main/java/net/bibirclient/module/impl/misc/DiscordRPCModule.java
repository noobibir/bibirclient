package net.bibirclient.module.impl.misc;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Subscribe;
import net.arikia.dev.drpc.DiscordEventHandlers;
import net.arikia.dev.drpc.DiscordRPC;
import net.arikia.dev.drpc.DiscordRichPresence;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventGlobalTick;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.module.Category;
import net.bibirclient.module.Module;
import net.bibirclient.module.ModuleInfo;
import net.minecraft.client.multiplayer.ServerData;

@ModuleInfo(
        name = "DiscordRPC",
        description = "",
        category = Category.Misc
)
public class DiscordRPCModule extends Module {
    private int ticks;

    @Override
    public void onEnable() {
        super.onEnable();
        DiscordRPC.discordInitialize("1536683973613195324", new DiscordEventHandlers.Builder()
                .setReadyEventHandler((user) -> {
                    System.out.println("[bibir] initialized discord rich presence");
                })
                .build(), false);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        DiscordRPC.discordShutdown();
    }

    @Subscribe
    public void onGlobalTick(EventGlobalTick e) {
        if (e.getPhase() != EventPhase.PRE) return;
        ticks++;
        if (ticks > 100) {
            String state;
            if (mc.theWorld == null) {
                state = "in main menu";
            }
            else {
                ServerData sd = mc.getCurrentServerData();
                if (sd != null) {
                    state = "biviring on " + sd.serverIP;
                } else {
                    state = "playing singleplayer";
                }
            }

            DiscordRichPresence rich = new DiscordRichPresence.Builder(state)
                    .setDetails("version " + BibirClient.INSTANCE.getVersion())
                    .setStartTimestamps(BibirClient.INSTANCE.timeStarted)
                    .build();
            DiscordRPC.discordUpdatePresence(rich);

            DiscordRPC.discordRunCallbacks();
            ticks = 0;
        }
    }
}
