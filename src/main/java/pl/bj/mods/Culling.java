package pl.bj.mods;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Culling {
    private record Result(long time, boolean hidden) {}
    private static final Map<Object, Result> CACHE = new WeakHashMap<>();

    public static boolean hidden(Object key, Box box, BlockPos self) {
        long now = System.currentTimeMillis();
        Result old = CACHE.get(key);
        if (old != null && now - old.time < 100) return old.hidden;
        boolean result = check(box.expand(0.25), self);
        CACHE.put(key, new Result(now, result));
        return result;
    }

    private static boolean check(Box b, BlockPos self) {
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        if (cam.squaredDistanceTo(b.getCenter()) > (double) BjMods.distance * BjMods.distance) return false;
        if (visible(cam, b.getCenter(), self)) return false;
        for (int i = 0; i < 8; i++) {
            Vec3d corner = new Vec3d((i & 1) == 0 ? b.minX : b.maxX,
                    (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
            if (visible(cam, corner, self)) return false;
        }
        return true;
    }

    private static boolean visible(Vec3d from, Vec3d to, BlockPos self) {
        var world = MinecraftClient.getInstance().world;
        Vec3d diff = to.subtract(from);
        int steps = (int) (diff.length() / 0.25);
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 1; i < steps; i++) {
            double f = (double) i / steps;
            pos.set(from.x + diff.x * f, from.y + diff.y * f, from.z + diff.z * f);
            if (!pos.equals(self) && world.getBlockState(pos).isOpaqueFullCube()) return false;
        }
        return true;
    }
}
