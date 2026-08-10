package net.bibirclient.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.*;
import oshi.util.tuples.Pair;

public class MathUtil {
    public static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    public static double lerp(float t, double a, double b) {
        return a + t * (b - a);
    }

    public static Vec3 lerp(float t, Vec3 a, Vec3 b) {
        return new Vec3(
                lerp(t, a.xCoord, b.xCoord),
                lerp(t, a.yCoord, b.yCoord),
                lerp(t, a.zCoord, b.zCoord)
        );
    }

    public static int RGBA2Int(int r, int g, int b, int a) {
        int rgba = a;
        rgba = rgba * 256 + r;
        rgba = rgba * 256 + g;
        rgba = rgba * 256 + b;
        return rgba;
    }

    public static int[] HSV2RGB(float h, float s, float v) {
        float r = 0, g = 0, b = 0;

        int i = (int) Math.floor(h * 6);
        float f = h * 6 - i;
        float p = v * (1 - s);
        float q = v * (1 - f * s);
        float t = v * (1 - (1 - f) * s);
        switch (i % 6) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            case 5: r = v; g = p; b = q; break;
        }

        return new int[] {
                (int) (r * 255),
                (int) (g * 255),
                (int) (b * 255)
        };
    }

    public static double getDistanceToEntity(Entity from, Entity to) {
        Vec3 vec1 = from.getPositionEyes(1);
        AxisAlignedBB aabb = to.getEntityBoundingBox();
        Vec3 vec2 = new Vec3(
                MathHelper.clamp_double(vec1.xCoord, aabb.minX, aabb.maxX),
                MathHelper.clamp_double(vec1.yCoord, aabb.minY, aabb.maxY),
                MathHelper.clamp_double(vec1.zCoord, aabb.minZ, aabb.maxZ)
        );
        return vec1.distanceTo(vec2);
    }

    public static float fixGCD(float angle, float mouseSensitivity) {
        float f = mouseSensitivity * 0.6F + 0.2F;
        float gcd = f * f * f * 8.0F;
        return (float) (Math.floor(angle / gcd) * gcd);
    }

    public static Vec3 angles2vec (float yaw, float pitch) {
        return new Vec3(
                Math.sin((float) Math.toRadians(-yaw) - (float)Math.PI) *
                        -Math.cos(Math.toRadians(-pitch)),
                Math.sin(Math.toRadians(-pitch)),
                Math.cos(Math.toRadians(-yaw) - (float)Math.PI) *
                        -Math.cos(Math.toRadians(-pitch))
        );
    }

    public static Vec3 angles2vec (Pair<Float, Float> angles) {
        float yaw = angles.getA();
        float pitch = angles.getB();
        return new Vec3(
                Math.sin(Math.toRadians(-yaw) - (float)Math.PI) *
                        -Math.cos(Math.toRadians(-pitch)),
                Math.sin(Math.toRadians(-pitch)),
                Math.cos(Math.toRadians(-yaw) - (float)Math.PI) *
                        -Math.cos(Math.toRadians(-pitch))
        );
    }

    public static Pair<Float, Float> vec2angles(Vec3 vec) {
        double dx = vec.xCoord;
        double dy = vec.yCoord;
        double dz = vec.zCoord;

        float yaw = (float) ((0.5 * Math.PI + Math.atan2(dz, dx)) * 180 / Math.PI);
        float pitch = (float) (Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI);

        return new Pair<>(yaw, pitch);
    }

    public static class Intersection {
        private final float pointX;
        private final float pointY;
        private final boolean intersect;

        public Intersection(float pointX, float pointY, boolean intersect) {
            this.pointX = pointX;
            this.pointY = pointY;
            this.intersect = intersect;
        }

        public static Intersection fromLines (
                float x1, float y1,
                float x2, float y2,
                float x3, float y3,
                float x4, float y4
        ) {
            return lineIntersection(x1, y1, x2, y2, x3, y3, x4, y4);
        }

        public float getPointX() {
            return pointX;
        }

        public float getPointY() {
            return pointY;
        }

        public boolean doIntersect() {
            return intersect;
        }
    }

    /* returns true and intersection point if lines intersect
       returns false and (0, 0) otherwise
        x1, y1 - start of the first line
        x2, y2 - end of the first line
        x3, y3 - start of the second line
        x4, y4 - end of the second line
    */
    public static Intersection lineIntersection(
            float x1, float y1,
            float x2, float y2,
            float x3, float y3,
            float x4, float y4
    ) {
        double a1 = y2 - y1;
        double b1 = x1 - x2;
        double c1 = a1 * x1 + b1 * y1;

        double a2 = y4 - y3;
        double b2 = x3 - x4;
        double c2 = a2 * x3 + b2 * y3;

        double delta = a1 * b2 - a2 * b1;

        float pointX = (float) ((b2 * c1 - b1 * c2) / delta);
        float pointY = (float) ((a1 * c2 - a2 * c1) / delta);

        // is point out of range
        boolean flag = false;
        float minX1 = Math.min(x1, x2);
        float maxX1 = Math.max(x1, x2);
        float minY1 = Math.min(y1, y2);
        float maxY1 = Math.max(y1, y2);
        float minX2 = Math.min(x3, x4);
        float maxX2 = Math.max(x3, x4);
        float minY2 = Math.min(y3, y4);
        float maxY2 = Math.max(y3, y4);

        if (pointX < minX1 || pointX < minX2) flag = true;
        if (pointY < minY1 || pointY < minY2) flag = true;
        if (pointX > maxX1 || pointX > maxX2) flag = true;
        if (pointY > maxY1 || pointY > maxY2) flag = true;

        if (!flag) {
            return new Intersection(pointX, pointY, true);
        }
        else {
            return new Intersection(0, 0, false);
        }
    }

    public static Vec3 faceIntersection(EnumFacing face, BlockPos block, Vec3 from, Vec3 to) {
        float x1 = (float) from.xCoord;
        float y1 = (float) from.yCoord;
        float z1 = (float) from.zCoord;

        float x2 = (float) to.xCoord;
        float y2 = (float) to.yCoord;
        float z2 = (float) to.zCoord;

        // center of the block
        float faceX1 = block.getX() + 0.5f;
        float faceY1 = block.getY() + 0.5f;
        float faceZ1 = block.getZ() + 0.5f;
        float faceX2 = block.getX() + 0.5f;
        float faceY2 = block.getY() + 0.5f;
        float faceZ2 = block.getZ() + 0.5f;

        // x++
        if      (face == EnumFacing.EAST)  {faceX1 += 0.5f; faceY1 -= 0.5f; faceZ1 -= 0.5f; faceX2 += 0.5f; faceY2 += 0.5f; faceZ2 += 0.5f;}
        // x--
        else if (face == EnumFacing.WEST)  {faceX1 -= 0.5f; faceY1 -= 0.5f; faceZ1 -= 0.5f; faceX2 -= 0.5f; faceY2 += 0.5f; faceZ2 += 0.5f;}
        // z++
        else if (face == EnumFacing.SOUTH) {faceX1 -= 0.5f; faceY1 -= 0.5f; faceZ1 += 0.5f; faceX2 += 0.5f; faceY2 += 0.5f; faceZ2 += 0.5f;}
        // z--
        else if (face == EnumFacing.NORTH) {faceX1 -= 0.5f; faceY1 -= 0.5f; faceZ1 -= 0.5f; faceX2 += 0.5f; faceY2 += 0.5f; faceZ2 -= 0.5f;}
        // y++
        else if (face == EnumFacing.UP)    {faceX1 -= 0.5f; faceY1 += 0.5f; faceZ1 -= 0.5f; faceX2 += 0.5f; faceY2 += 0.5f; faceZ2 += 0.5f;}
        // y--
        else if (face == EnumFacing.DOWN)    {faceX1 -= 0.5f; faceY1 -= 0.5f; faceZ1 -= 0.5f; faceX2 += 0.5f; faceY2 -= 0.5f; faceZ2 += 0.5f;}

        if (faceX1 == faceX2) {
            Intersection i1 = lineIntersection(x1, z1, x2, z2, faceX1, faceZ1, faceX2, faceZ2);
            Intersection i2 = lineIntersection(x1, y1, x2, y2, faceX1, faceY1, faceX2, faceY2);
            if (i1.doIntersect() && i2.doIntersect()) {
                return new Vec3(i1.getPointX(), i2.getPointY(), i1.getPointY());
            }
        } else if (faceZ1 == faceZ2) {
            Intersection i1 = lineIntersection(x1, z1, x2, z2, faceX1, faceZ1, faceX2, faceZ2);
            Intersection i2 = lineIntersection(z1, y1, z2, y2, faceZ1, faceY1, faceZ2, faceY2);
            if (i1.doIntersect() && i2.doIntersect()) {
                return new Vec3(i1.getPointX(), i2.getPointY(), i1.getPointY());
            }
        }
        else if (faceY1 == faceY2) {
            Intersection i1 = lineIntersection(x1, y1, x2, y2, faceX1, faceY1, faceX2, faceY2);
            Intersection i2 = lineIntersection(z1, y1, z2, y2, faceZ1, faceY1, faceZ2, faceY2);
            if (i1.doIntersect() && i2.doIntersect()) {
                return new Vec3(i1.getPointX(), i1.getPointY(), i2.getPointX());
            }
        }

        return null;
    }
}
