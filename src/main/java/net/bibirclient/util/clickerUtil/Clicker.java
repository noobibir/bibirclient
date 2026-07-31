package net.bibirclient.util.clickerUtil;

import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.moduleSettings.settings.impl.complex.ClickerSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.NormalDistrSetting;
import net.bibirclient.moduleSettings.settings.impl.complex.PerlinNoiseSetting;
import net.bibirclient.util.ChatUtil;

import java.util.Random;

public class Clicker {
    public int id;
    public int clicksThisTick;
    private float thisSecondCps = -1;
    private int ticksPast;
    private float graphSlope = -1;
    private int prevClicks;

    private boolean debug;
    private final FloatRangeSetting cps;
    private final PerlinNoiseSetting noiseMult;
    private final PerlinNoiseSetting noiseAdd;
    private final NormalDistrSetting gaussian;
    private final CategorySetting doubleClicking;
    private final Random rnd;

    public Clicker(
            FloatRangeSetting cps,
            PerlinNoiseSetting noiseMult,
            PerlinNoiseSetting noiseAdd,
            NormalDistrSetting gaussian,
            CategorySetting doubleClicking
    ) {
        id = (int) (Math.random() * 1_000_000);

        this.cps = cps;
        this.noiseMult = noiseMult;
        this.noiseAdd = noiseAdd;
        this.gaussian = gaussian;
        this.doubleClicking = doubleClicking;
        rnd = new Random();
    }

    public Clicker(ClickerSetting settings) {
        id = (int) (Math.random() * 1_000_000);

        this.cps = (FloatRangeSetting) settings.get().get("cps");
        this.noiseMult = (PerlinNoiseSetting) settings.get().get("noise");
        this.noiseAdd = (PerlinNoiseSetting) settings.get().get("noise2");
        this.gaussian = (NormalDistrSetting) settings.get().get("gaussian");
        this.doubleClicking = (CategorySetting) settings.get().get("doubleClick");
        this.debug = ((BooleanSetting) settings.get().get("debug")).getValue();
        rnd = new Random();
    }

    public void tick() {
        boolean noiseEnabled = this.noiseMult.isEnabled();
        float noiseValue = this.noiseMult.getNextValue();
        boolean noise2Enabled = this.noiseAdd.isEnabled();
        float noise2Value = this.noiseAdd.getNextValue();
        boolean gaussianEnabled = this.gaussian.isEnabled();
        float gaussianValue = this.gaussian.getNextValue();
        boolean doubleClickingEnabled = ((BooleanSetting) this.doubleClicking.get().get("enable")).getValue();
        float doubleClickChance = ((IntSetting) this.doubleClicking.get().get("doubleChance")).getValue();

        ticksPast ++;
        if (ticksPast >= 20) {
            thisSecondCps = -1;
            ticksPast = 0;
        }
        if (thisSecondCps == -1) {
            float randomValue;

            if (noiseEnabled && gaussianEnabled) {
                randomValue = noiseValue * gaussianValue;
            }
            else if (noiseEnabled) {
                randomValue = noiseValue;
            }
            else if (gaussianEnabled) {
                randomValue = gaussianValue;
            }
            else {
                randomValue = rnd.nextFloat();
            }

            thisSecondCps = cps.getValue1() + randomValue * (cps.getValue2() - cps.getValue1());

            if (noise2Enabled) {
                thisSecondCps += noise2Value;
            }
            if (debug) {
                ChatUtil.addChatMessage(thisSecondCps + " cps", false);
            }

            graphSlope = thisSecondCps / 20;
            prevClicks = 0;
        }

        int curClicks = Math.round(ticksPast * graphSlope);

        clicksThisTick = 0;
        if (curClicks > prevClicks) {
            clicksThisTick = curClicks - prevClicks;
            if (doubleClickingEnabled && rnd.nextInt(100) < doubleClickChance) {
                clicksThisTick *= 2;
            }
        }
        prevClicks = curClicks;
    }
}
