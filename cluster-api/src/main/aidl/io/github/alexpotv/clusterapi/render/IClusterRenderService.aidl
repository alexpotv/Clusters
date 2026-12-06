package io.github.alexpotv.clusterapi.render;

import io.github.alexpotv.clusterapi.render.IClusterRenderer;

/**
 * Entry point for drawing directly on the cluster canvas. Bind to this service (see
 * {@link io.github.alexpotv.clusterapi.ClusterApiContract} for the bind action, host
 * package, and required permissions) and register an {@link IClusterRenderer}.
 *
 * Only one renderer is ever active at a time. The host decides which registered
 * renderer (if any) is currently attached to the visible canvas — registering does
 * not guarantee your renderer becomes active immediately, and a later registration
 * from another app will replace yours. Follow the {@link IClusterRenderer} lifecycle
 * to know when you actually own the display.
 */
interface IClusterRenderService {
    /**
     * Register as a candidate cluster renderer, replacing whichever renderer was
     * previously registered. Requires
     * {@link io.github.alexpotv.clusterapi.ClusterApiContract#PERMISSION_RENDER_CLUSTER_DISPLAY}.
     */
    void registerRenderer(IClusterRenderer renderer);

    /** Stop being a candidate renderer. No-op if not currently registered. */
    void unregisterRenderer(IClusterRenderer renderer);
}
