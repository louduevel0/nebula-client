package dev.nebula.util;

import dev.nebula.NebulaClient;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.NebulaRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * ESP-Rendering: laedt Entity-Bounding-Boxen als Welt-Linien mit der
 * vanilla-{@code LINES}-Pipeline (kein UI/Overlay, reines Welt-Rendering).
 *
 * <p>Die Koordinaten werden camera-relativ ( boundingBox - Kameraposition )
 * gezeichnet; die Model-Matrix stammt aus dem vom Fabric-World-Render-Event
 * bereitgestellten Matrix-Stack.</p>
 */
public final class RenderHelper {
    private RenderHelper() {
    }

    /**
     * Zeichnet die 1 Kanten einer Entity-Box in Weltkoordinaten (camera-relativ).
     *
     * @param context Fabric-World-Render-Kontext
     * @param entity  Ziel-Entity
     * @param color   0xRRGGBB-Farbe
     */
    public static void drawEntityBox(WorldRenderContext context, Entity entity, int color) {
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        if (camera == null) {
            return;
        }
        Vec3d cameraPos = camera.getCameraPos();
        Box box = entity.getBoundingBox().offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) {
            return;
        }

        float red = ((color >> 16) & 0xFF) / 255.0f;
        float green = ((color >> 8) & 0xFF) / 255.0f;
        float blue = (color & 0xFF) / 255.0f;
        final float alpha = 0.85f;

        matrices.push();
        try {
            VertexConsumer buffer = consumers.getBuffer(NebulaRenderLayers.lineLayer());
            MatrixStack.Entry entry = matrices.peek();

            // 12 Kanten der Bounding-Box
            line(buffer, entry, box.minX, box.minY, box.minZ, box.maxX, box.minY, box.minZ, red, green, blue, alpha);
            line(buffer, entry, box.maxX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ, red, green, blue, alpha);
            line(buffer, entry, box.maxX, box.minY, box.maxZ, box.minX, box.minY, box.maxZ, red, green, blue, alpha);
            line(buffer, entry, box.minX, box.minY, box.maxZ, box.minX, box.minY, box.minZ, red, green, blue, alpha);
            line(buffer, entry, box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.minZ, red, green, blue, alpha);
            line(buffer, entry, box.maxX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ, red, green, blue, alpha);
            line(buffer, entry, box.maxX, box.maxY, box.maxZ, box.minX, box.maxY, box.maxZ, red, green, blue, alpha);
            line(buffer, entry, box.minX, box.maxY, box.maxZ, box.minX, box.maxY, box.minZ, red, green, blue, alpha);
            line(buffer, entry, box.minX, box.minY, box.minZ, box.minX, box.maxY, box.minZ, red, green, blue, alpha);
            line(buffer, entry, box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ, red, green, blue, alpha);
            line(buffer, entry, box.maxX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ, red, green, blue, alpha);
            line(buffer, entry, box.minX, box.minY, box.maxZ, box.minX, box.maxY, box.maxZ, red, green, blue, alpha);
        } catch (Exception e) {
            NebulaClient.LOGGER.debug("ESP-Box fuer {} konnte nicht gezeichnet werden",
                    McUtils.entityName(entity), e);
        } finally {
            matrices.pop();
        }
    }

    private static void line(VertexConsumer buffer, MatrixStack.Entry entry,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             float red, float green, float blue, float alpha) {
        buffer.vertex(entry, (float) x1, (float) y1, (float) z1).color(red, green, blue, alpha);
        buffer.vertex(entry, (float) x2, (float) y2, (float) z2).color(red, green, blue, alpha);
    }
}