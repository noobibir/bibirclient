package net.bibirclient.util.clickerUtil;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import me.zero.alpine.listener.Subscriber;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventTick;

import java.util.ArrayList;
import java.util.List;

public class ClickerManager implements Subscriber {
    private final List<Clicker> clickers = new ArrayList<>();

    public ClickerManager() {
        BibirClient.BUS.subscribe(this);
    }

    public void addClicker(Clicker clicker) {
        clickers.add(clicker);
    }

    public void removeClicker(int id) {
        clickers.removeIf(cl -> cl.id == id);
    }

    public Clicker getClicker(int id) {
        for (Clicker cl : clickers) {
            if (cl.id == id) {
                return cl;
            }
        }
        return null;
    }

    @Subscribe
    private final Listener<EventTick> onUpdate = new Listener<>((e) -> {
        if (e.getPhase() != EventPhase.ON) return;
        for (Clicker cl : clickers) {
            cl.tick();
        }
    });
}
