package steve_gall.create_all_aboard.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class PawUtil {
    public static Vec3 angleToVec(double yaw, double pitch) {
        double yawRad = Math.toRadians(yaw+180);
        double pitchRad = Math.toRadians(-pitch);

        double x = Math.cos(pitchRad) * Math.cos(yawRad);
        double y = Math.sin(pitchRad);
        double z = Math.cos(pitchRad) * Math.sin(yawRad);

        return new Vec3(x, y, z);
    }

    // 渲染箭头粒子
    public static void spawnArrowParticles(Level world, Vec3 pos, Vec3 direction, double length, int count) {
        if (!(world instanceof ServerLevel serverWorld)) return;

        Vec3 step = direction.normalize().scale(length / count);

        for (int i = 0; i < count; i++) {
            Vec3 particlePos = pos.add(step.scale(i));
            serverWorld.sendParticles(
                    ParticleTypes.END_ROD,
                    particlePos.x,
                    particlePos.y,
                    particlePos.z,
                    1,  // 每个位置生成粒子数量
                    0, 0, 0, 0
            );
        }
    }
    public static Vec3[] generateCuboid(Vec3 center, Vec3 dir, double width, double height, double depth) {
        Vec3 forward = dir.normalize();
        Vec3 up = new Vec3(0,1,0);
        Vec3 right = forward.cross(up).normalize();
        up = right.cross(forward).normalize();

        double hx = width / 2.0;
        double hy = height / 2.0;
        double hz = depth / 2.0;

        Vec3[] corners = new Vec3[8];
        corners[0] = center.add(right.scale(-hx)).add(up.scale(-hy)).add(forward.scale(-hz));
        corners[1] = center.add(right.scale(-hx)).add(up.scale(-hy)).add(forward.scale(hz));
        corners[2] = center.add(right.scale(-hx)).add(up.scale(hy)).add(forward.scale(-hz));
        corners[3] = center.add(right.scale(-hx)).add(up.scale(hy)).add(forward.scale(hz));
        corners[4] = center.add(right.scale(hx)).add(up.scale(-hy)).add(forward.scale(-hz));
        corners[5] = center.add(right.scale(hx)).add(up.scale(-hy)).add(forward.scale(hz));
        corners[6] = center.add(right.scale(hx)).add(up.scale(hy)).add(forward.scale(-hz));
        corners[7] = center.add(right.scale(hx)).add(up.scale(hy)).add(forward.scale(hz));

        return corners;
    }

    private static final int[][] EDGES = {
            {0,1},{0,2},{0,4},
            {1,3},{1,5},
            {2,3},{2,6},
            {3,7},
            {4,5},{4,6},
            {5,7},
            {6,7}
    };

    public static void renderCube(ServerLevel world,SimpleParticleType simpleParticleType, Vec3[] corners, int particlesPerEdge) {
        if (corners.length != 8) return;

        for (int[] edge : EDGES) {
            Vec3 start = corners[edge[0]];
            Vec3 end = corners[edge[1]];
            spawnLine(world,simpleParticleType, start, end, particlesPerEdge);
        }
    }

    // 沿线段生成粒子
    public static void spawnLine(ServerLevel world, SimpleParticleType particleType, Vec3 start, Vec3 end, int count) {
        Vec3 step = end.subtract(start).scale(1.0 / (count - 1));
        for (int i = 0; i < count; i++) {
            Vec3 pos = start.add(step.scale(i));
            world.sendParticles(particleType,pos.x,pos.y,pos.z,1,0,0,0,0);
        }
    }

    public static AABB fromCorners(Vec3[] corners) {
        if (corners == null || corners.length != 8) {
            throw new IllegalArgumentException("需要8个顶点");
        }

        double minX = corners[0].x;
        double minY = corners[0].y;
        double minZ = corners[0].z;
        double maxX = corners[0].x;
        double maxY = corners[0].y;
        double maxZ = corners[0].z;

        for (int i = 1; i < corners.length; i++) {
            Vec3 v = corners[i];
            if (v.x < minX) minX = v.x;
            if (v.y < minY) minY = v.y;
            if (v.z < minZ) minZ = v.z;

            if (v.x > maxX) maxX = v.x;
            if (v.y > maxY) maxY = v.y;
            if (v.z > maxZ) maxZ = v.z;
        }

        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
    public static Vec3[] getCorners(AABB box) {
        Vec3[] corners = new Vec3[8];

        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;

        corners[0] = new Vec3(minX, minY, minZ);
        corners[1] = new Vec3(minX, minY, maxZ);
        corners[2] = new Vec3(minX, maxY, minZ);
        corners[3] = new Vec3(minX, maxY, maxZ);
        corners[4] = new Vec3(maxX, minY, minZ);
        corners[5] = new Vec3(maxX, minY, maxZ);
        corners[6] = new Vec3(maxX, maxY, minZ);
        corners[7] = new Vec3(maxX, maxY, maxZ);

        return corners;
    }
    public static List<BlockPos> getBlocksFromAABB(AABB box) {
        List<BlockPos> blocks = new ArrayList<>();

        int minX = (int) Math.floor(box.minX);
        int minY = (int) Math.floor(box.minY);
        int minZ = (int) Math.floor(box.minZ);
        int maxX = (int) Math.floor(box.maxX);
        int maxY = (int) Math.floor(box.maxY);
        int maxZ = (int) Math.floor(box.maxZ);

        for (int y = minY; y <= maxY; y++) {           // 从下往上
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    blocks.add(new BlockPos(x, y, z));
                }
            }
        }

        return blocks;
    }

    public static boolean segmentIntersectsCube(Vec3 start, Vec3 end, Vec3[] corners) {
        if (corners == null || corners.length != 8) return false;

        AABB box = fromCorners(corners);

        Vec3 dir = end.subtract(start);
        double tMin = 0.0;
        double tMax = 1.0;

        // X
        if (Math.abs(dir.x) < 1e-8) {
            if (start.x < box.minX || start.x > box.maxX) return false;
        } else {
            double inv = 1.0 / dir.x;
            double t1 = (box.minX - start.x) * inv;
            double t2 = (box.maxX - start.x) * inv;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) return false;
        }

        // Y
        if (Math.abs(dir.y) < 1e-8) {
            if (start.y < box.minY || start.y > box.maxY) return false;
        } else {
            double inv = 1.0 / dir.y;
            double t1 = (box.minY - start.y) * inv;
            double t2 = (box.maxY - start.y) * inv;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) return false;
        }

        // Z
        if (Math.abs(dir.z) < 1e-8) {
            if (start.z < box.minZ || start.z > box.maxZ) return false;
        } else {
            double inv = 1.0 / dir.z;
            double t1 = (box.minZ - start.z) * inv;
            double t2 = (box.maxZ - start.z) * inv;
            if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) return false;
        }

        return true;
    }
}
