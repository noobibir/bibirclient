package net.bibirclient.ui.animations;

import me.zero.alpine.event.EventPhase;
import me.zero.alpine.listener.Listener;
import me.zero.alpine.listener.Subscribe;
import me.zero.alpine.listener.Subscriber;
import net.bibirclient.BibirClient;
import net.bibirclient.event.impl.EventTick;
import net.bibirclient.moduleSettings.settings.impl.complex.ItemTransform;

import java.util.ArrayList;

public class AnimationManager implements Subscriber {
    public boolean noEquipReset = true;
    public boolean noSwing = false;
    public boolean isEnabled = true;
    public boolean fakeBlock = false;
    public AnimationFrame defTransform;
    public Animation selectedAnim;

    public AnimationManager() {
        BibirClient.BUS.subscribe(this);
    }

    @Subscribe
    private final Listener<EventTick> tickListener = new Listener<>(e -> {
        if (selectedAnim != null && e.getPhase() == EventPhase.PRE) {
            selectedAnim.tick();
        }
    });
}
