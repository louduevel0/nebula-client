package net.minecraft.client.render;

import net.minecraft.client.gl.RenderPipelines;

/**
 * Helper in MC-Render-Paket, um die package-private {@code RenderLayer.of(...)}
 * fuer eine eigene ESP-Layer-Instanz aufrufen zu koennen.
 *
 * <p>Der Layer nutzt die oeffentliche {@code RenderPipelines.LINES}-Pipeline,
 * damit Welt-Linien (ESP-Boxen) ohne eigene Shader/Programme gezeichnet
 * werden koennen.</p>
 */
public final class NebulaRenderLayers {
    private static RenderLayer lineLayer;

    private NebulaRenderLayers() {
    }

    public static RenderLayer lineLayer() {
        if (lineLayer == null) {
            lineLayer = RenderLayer.of("nebula_esp_lines",
                    RenderSetup.builder(RenderPipelines.LINES).build());
        }
        return lineLayer;
    }
}