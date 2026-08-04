package net.bibirclient.moduleSettings.settings.impl.complex;

import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.util.MapBuilder;
import net.bibirclient.util.PerlinNoiseGen;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class NoiseLayer {
    private PerlinNoiseGen noiseGen;
    private float scale;
    private float speed;
    private int callCounter;

    public NoiseLayer(float scale, float speed) {
        this.scale = scale;
        this.speed = speed;
        this.callCounter = 0;
        this.noiseGen = new PerlinNoiseGen();
    }

    public float getValue() {
        callCounter ++;
        return (float) (noiseGen.noise(callCounter / 20.0f * speed) * scale);
    }
}

public class AimPointSetting extends CategorySetting {
    private final Random random = new Random();
    private final List<NoiseLayer> noiseLayersYaw = new ArrayList<>();
    private final List<NoiseLayer> noiseLayersPitch = new ArrayList<>();
    private int time = 0;

    public AimPointSetting (String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("aimAt", new ChoiceSetting("aim at", new String[] {"closest", "center"}, "closest"))
                .add("yawrnd", new CategorySetting("yaw randomization", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                    .add("enabled", new BooleanSetting("enabled", true))
                    .add("layers", new IntRangeSetting("noise layers", 3, 5, 0, 10))
                    .add("scale", new FloatRangeSetting("noise scale", 0.2f, 2f, 0, 5))
                    .add("speed", new FloatRangeSetting("noise speed", 3, 5, 0, 20))
                    .getMap()))
                .add("pitchrnd", new CategorySetting("pitch randomization", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                        .add("enabled", new BooleanSetting("enabled", true))
                        .add("layers", new IntRangeSetting("noise layers", 3, 5, 0, 10))
                        .add("scale", new FloatRangeSetting("noise scale", 0.2f, 2f, 0, 5))
                        .add("speed", new FloatRangeSetting("noise speed", 3, 5, 0, 20))
                        .getMap()))
                .add("dist", new CategorySetting("based on distance", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                    .add("enabled", new BooleanSetting("enabled", true))
                    .add("factor", new FloatSetting("distance factor", 0.1f, 0, 1))
                    .getMap()))
                .add("predict", new CategorySetting("predict movement", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                    .add("other", new FloatRangeSetting("predict target movement", 0.1f, 0.2f, -1f, 1f))
                    .add("self", new FloatRangeSetting("predict own movement", 0f, 0f, -1f, 1f))
                    .getMap()))
                .getMap()
        );
    }

    public void generateNoiseLayers() {
        CategorySetting yawrnd = (CategorySetting) get().get("yawrnd");
        boolean yawEnabled = ((BooleanSetting) yawrnd.get().get("enabled")).getValue();
        int yawLayers = ((IntRangeSetting) yawrnd.get().get("layers")).getRandomBetween();

        CategorySetting pitchrnd = (CategorySetting) get().get("pitchrnd");
        boolean pitchEnabled = ((BooleanSetting) pitchrnd.get().get("enabled")).getValue();
        int pitchLayers = ((IntRangeSetting) pitchrnd.get().get("layers")).getRandomBetween();

        noiseLayersYaw.clear();
        noiseLayersPitch.clear();
        if (yawEnabled) {
            for (int i = 0; i < yawLayers; i++) {
                float yawScale = ((FloatRangeSetting) yawrnd.get().get("scale")).getRandomBetween();
                float yawSpeed = ((FloatRangeSetting) yawrnd.get().get("speed")).getRandomBetween();
                noiseLayersYaw.add(new NoiseLayer(yawScale, yawSpeed));
            }
        }
        if (pitchEnabled) {
            for (int i = 0; i < pitchLayers; i++) {
                float pitchScale = ((FloatRangeSetting) pitchrnd.get().get("scale")).getRandomBetween();
                float pitchSpeed = ((FloatRangeSetting) pitchrnd.get().get("speed")).getRandomBetween();
                noiseLayersPitch.add(new NoiseLayer(pitchScale, pitchSpeed));
            }
        }
    }

    public Pair<Float, Float> getAimPointForEntity(Entity e) {
        CategorySetting predict = (CategorySetting) get().get("predict");
        float predictOther = ((FloatRangeSetting) predict.get().get("other")).getRandomBetween();
        float predictSelf = ((FloatRangeSetting) predict.get().get("self")).getRandomBetween();

        AxisAlignedBB targetAABB = e.getEntityBoundingBox().offset(
                predictOther * (e.posX - e.prevPosX),
                predictOther * (e.posY - e.prevPosY),
                predictOther * (e.posZ - e.prevPosZ)
        );
        Vec3 posEyes = mc.thePlayer.getPositionEyes(1).addVector(
                predictSelf * (mc.thePlayer.posX - mc.thePlayer.prevPosX),
                predictSelf * (mc.thePlayer.posY - mc.thePlayer.prevPosY),
                predictSelf * (mc.thePlayer.posZ - mc.thePlayer.prevPosZ)
        );

        // calculate hit point
        String aimAtMode = ((ChoiceSetting) get().get("aimAt")).getValue();
        Vec3 hitVec = null;
        if (aimAtMode.equals("closest")) {
            hitVec = new Vec3(
                    MathHelper.clamp_double(posEyes.xCoord, targetAABB.minX, targetAABB.maxX),
                    MathHelper.clamp_double(posEyes.yCoord, targetAABB.minY, targetAABB.maxY),
                    MathHelper.clamp_double(posEyes.zCoord, targetAABB.minZ, targetAABB.maxZ)
            );
        }
        else if (aimAtMode.equals("center")) {
            hitVec = new Vec3(
                    (targetAABB.minX + targetAABB.maxX) / 2,
                    MathHelper.clamp_double(posEyes.yCoord, targetAABB.minY, targetAABB.maxY),
                    (targetAABB.minZ + targetAABB.maxZ) / 2
            );
        }

        double dx = posEyes.xCoord - hitVec.xCoord;
        double dy = posEyes.yCoord - hitVec.yCoord;
        double dz = posEyes.zCoord - hitVec.zCoord;

        //calculate best hit vec
        float yaw = (float) ((0.5 * Math.PI + Math.atan2(dz, dx)) * 180 / Math.PI);
        float pitch = (float) (Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI);

        float yawOffset = 0;
        float pitchOffset = 0;
        for (NoiseLayer l : noiseLayersYaw) {
            yawOffset += l.getValue();
        }
        for (NoiseLayer l : noiseLayersPitch) {
            pitchOffset += l.getValue();
        }

        CategorySetting dist = (CategorySetting) get().get("dist");
        boolean distEnabled = ((BooleanSetting) dist.get().get("enabled")).getValue();
        if (distEnabled) {
            float distFactor = ((FloatSetting) dist.get().get("factor")).getValue();
            float distance = mc.thePlayer.getDistanceToEntity(e);
            yawOffset /= (distFactor * distance);
            pitchOffset /= (distFactor * distance);
        }

        yaw += yawOffset;
        pitch += pitchOffset;
        pitch = MathHelper.clamp_float(pitch, -90, 90);

        return new Pair<>(yaw, pitch);
    }
}
