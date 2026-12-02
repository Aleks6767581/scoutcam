package dev.scoutcam;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Scans loaded chunks around the viewer for interesting block entities and groups them into
 * "base candidates" (chunks with many storage/utility blocks). Rescans every 10 ticks.
 */
public final class EspScanner {
    public enum Kind {
        STORAGE(0.20f, 0.85f, 1.00f),
        SPAWNER(1.00f, 0.25f, 0.25f),
        BED(1.00f, 0.85f, 0.20f),
        FURNACE(0.70f, 0.70f, 0.70f);

        public final float r, g, b;
        Kind(float r, float g, float b) { this.r = r; this.g = g; this.b = b; }
    }

    public record Hit(BlockPos pos, Kind kind) {}
    public record Cluster(ChunkPos chunk, int count, Vec3 center) {}

    private static volatile List<Hit> hits = List.of();
    private static volatile List<Cluster> clusters = List.of();
    private static int cooldown;

    private EspScanner() {}

    public static List<Hit> hits() { return hits; }
    public static List<Cluster> clusters() { return clusters; }

    public static void clear() {
        hits = List.of();
        clusters = List.of();
    }

    public static void tick(Minecraft mc) {
        Config cfg = Config.INSTANCE;
        if (!cfg.espEnabled || mc.level == null || mc.player == null) {
            clear();
            return;
        }
        if (cooldown-- > 0) return;
        cooldown = 10;

        ClientLevel level = mc.level;
        Vec3 origin = Freecam.origin(mc);
        int cx = SectionPos.blockToSectionCoord((int) origin.x);
        int cz = SectionPos.blockToSectionCoord((int) origin.z);
        int range = Math.max(1, cfg.espRangeChunks);

        List<Hit> newHits = new ArrayList<>();
        Map<ChunkPos, int[]> counts = new HashMap<>();   // [count, sumX, sumY, sumZ]

        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) continue;

                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    Kind kind = classify(be, cfg);
                    if (kind == null) continue;
                    BlockPos p = be.getBlockPos();
                    newHits.add(new Hit(p, kind));

                    if (kind == Kind.STORAGE || kind == Kind.FURNACE || kind == Kind.BED) {
                        int[] c = counts.computeIfAbsent(chunk.getPos(), k -> new int[4]);
                        c[0]++;
                        c[1] += p.getX();
                        c[2] += p.getY();
                        c[3] += p.getZ();
                    }
                }
            }
        }

        List<Cluster> newClusters = new ArrayList<>();
        if (cfg.showClusters) {
            for (var e : counts.entrySet()) {
                int[] c = e.getValue();
                if (c[0] >= cfg.clusterThreshold) {
                    newClusters.add(new Cluster(
                            e.getKey(), c[0],
                            new Vec3(c[1] / (double) c[0] + 0.5, c[2] / (double) c[0] + 0.5, c[3] / (double) c[0] + 0.5)));
                }
            }
        }

        hits = newHits;
        clusters = newClusters;
    }

    private static Kind classify(BlockEntity be, Config cfg) {
        if (cfg.showStorage && (be instanceof ChestBlockEntity
                || be instanceof BarrelBlockEntity
                || be instanceof ShulkerBoxBlockEntity
                || be instanceof EnderChestBlockEntity)) return Kind.STORAGE;
        if (cfg.showSpawners && be instanceof SpawnerBlockEntity) return Kind.SPAWNER;
        if (cfg.showBeds && be instanceof BedBlockEntity) return Kind.BED;
        if (cfg.showFurnaces && be instanceof AbstractFurnaceBlockEntity) return Kind.FURNACE;
        return null;
    }
}
