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

import java.util.Random;

public class AimPointSetting extends CategorySetting {
    private final Random random = new Random();
    private PerlinNoiseGen noiseGen;
    private int time = 0;

    public AimPointSetting (String name) {
        super(name, new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                .add("aimAt", new ChoiceSetting("aim at", new String[] {"closest", "center"}, "closest"))
                .add("yawrnd", new CategorySetting("yaw randomization", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                    .add("enabled", new BooleanSetting("enabled", true))
                    .add("chance", new IntSetting("chance", 90, 0, 100))
                    .add("offset", new FloatSetting("offset", 0.2f, 0, 5))
                    .add("noise", new BooleanSetting("perlin noise", false))
                    .add("noiseSpeed", new FloatSetting("perlin noise speed", 3, 0, 20))
                    .getMap()))
                .add("pitchrnd", new CategorySetting("pitch randomization", new MapBuilder.LinkedHashMapBuilder<String, Setting>()
                    .add("enabled", new BooleanSetting("enabled", true))
                    .add("chance", new IntSetting("chance", 90, 0, 100))
                    .add("offset", new FloatSetting("offset", 0.2f, 0, 5))
                    .add("noise", new BooleanSetting("perlin noise", false))
                    .add("noiseSpeed", new FloatSetting("perlin noise speed", 3, 0, 20))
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
        noiseGen = new PerlinNoiseGen();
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

        CategorySetting yawrnd = (CategorySetting) get().get("yawrnd");
        boolean yawEnabled = ((BooleanSetting) yawrnd.get().get("enabled")).getValue();
        int yawChance = ((IntSetting) yawrnd.get().get("chance")).getValue();
        float yawOffset = ((FloatSetting) yawrnd.get().get("offset")).getValue();
        boolean yawNoise = ((BooleanSetting) yawrnd.get().get("noise")).getValue();
        float yawNoiseSpeed = ((FloatSetting) yawrnd.get().get("noiseSpeed")).getValue();

        CategorySetting pitchrnd = (CategorySetting) get().get("pitchrnd");
        boolean pitchEnabled = ((BooleanSetting) pitchrnd.get().get("enabled")).getValue();
        int pitchChance = ((IntSetting) pitchrnd.get().get("chance")).getValue();
        float pitchOffset = ((FloatSetting) pitchrnd.get().get("offset")).getValue();
        boolean pitchNoise = ((BooleanSetting) pitchrnd.get().get("noise")).getValue();
        float pitchNoiseSpeed = ((FloatSetting) pitchrnd.get().get("noiseSpeed")).getValue();

        CategorySetting dist = (CategorySetting) get().get("dist");
        boolean distEnabled = ((BooleanSetting) dist.get().get("enabled")).getValue();
        float distFactor = ((FloatSetting) dist.get().get("factor")).getValue();

        time++;
        if (yawEnabled && Math.random() * 100 <= yawChance) {
            float rnd;
            if (yawNoise) {
                rnd = (float) noiseGen.noise(time / 20.0f * yawNoiseSpeed, 0);
            } else {
                rnd = random.nextFloat() * 2 - 1;
            }

            float offset = yawOffset * rnd;
            if (distEnabled) {
                offset /= mc.thePlayer.getDistanceToEntity(e) * distFactor;
            }

            yaw += offset;
        }

        if (pitchEnabled && Math.random() * 100 <= pitchChance) {
            float rnd;
            if (pitchNoise) {
                rnd = (float) noiseGen.noise(0, time / 20.0f * pitchNoiseSpeed);
            } else {
                rnd = random.nextFloat() * 2 - 1;
            }

            float offset = pitchOffset * rnd;
            if (distEnabled) {
                offset /= mc.thePlayer.getDistanceToEntity(e) * distFactor;
            }

            pitch += offset;
        }

        return new Pair<>(yaw, pitch);
    }
}
