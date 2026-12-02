package dev.scoutcam;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws box outlines, tracers and base-cluster markers.
 *
 * NOTE: Minecraft's render pipeline changed a lot in 1.21.5 - 26.x. If a method here fails to
 * compile on your exact 26.2 build, this is the one file that is most likely to need a tweak
 * (RenderTypes lookup / ShapeRenderer signature). Everything else is independent of it.
 */
public final class EspRenderer {
    private EspRenderer() {}

    public static void init() {
        LevelRenderEvents.AFTER_ENTITIES.register(EspRenderer::render);
    }

    private static void render(LevelRenderContext ctx) {
        Config cfg = Config.INSTANCE;
        if (!cfg.espEnabled) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        PoseStack pose = ctx.poseStack();
        MultiBufferSource buffers = ctx.bufferSource();
        Vec3 cam = mc.gameRenderer.getMainCamera().position();
        VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());

        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);

        for (EspScanner.Hit hit : EspScanner.hits()) {
            BlockPos p = hit.pos();
            AABB box = new AABB(p).inflate(0.002);
            ShapeRenderer.renderLineBox(pose, lines, box, hit.kind().r, hit.kind().g, hit.kind().b, 1f);
        }

        // Base candidates: tall box around the middle of the cluster + a tracer to it.
        for (EspScanner.Cluster c : EspScanner.clusters()) {
            int minX = c.chunk().getMinBlockX();
            int minZ = c.chunk().getMinBlockZ();
            double cy = c.center().y;
            AABB area = new AABB(minX, cy - 4, minZ, minX + 16, cy + 6, minZ + 16);
            ShapeRenderer.renderLineBox(pose, lines, area, 1f, 0.35f, 0.9f, 1f);

            if (cfg.tracers) {
                Vec3 from = cam.add(mc.gameRenderer.getMainCamera().forwardVector().scale(0.5));
                drawLine(pose, lines, from, c.center(), 1f, 0.35f, 0.9f);
            }
        }

        pose.popPose();
    }

    private static void drawLine(PoseStack pose, VertexConsumer vc, Vec3 a, Vec3 b, float r, float g, float bl) {
        var last = pose.last();
        float nx = (float) (b.x - a.x), ny = (float) (b.y - a.y), nz = (float) (b.z - a.z);
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-4f) return;
        nx /= len; ny /= len; nz /= len;
        vc.addVertex(last, (float) a.x, (float) a.y, (float) a.z).setColor(r, g, bl, 1f).setNormal(last, nx, ny, nz).setLineWidth(Config.INSTANCE.lineWidth);
        vc.addVertex(last, (float) b.x, (float) b.y, (float) b.z).setColor(r, g, bl, 1f).setNormal(last, nx, ny, nz).setLineWidth(Config.INSTANCE.lineWidth);
    }
}
