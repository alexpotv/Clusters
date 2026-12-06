package io.github.alexpotv.clusterapi.render;

import android.view.Surface;

/**
 * Implemented by a third-party app; called by the host to hand off the cluster
 * canvas' {@link Surface} and to signal when this renderer owns the display.
 *
 * Lifecycle: {@code onSurfaceReady} → {@code onActivated} → (draw directly on the
 * Surface at whatever rate you like) → {@code onDeactivated} → {@code onSurfaceDestroyed}.
 * The host may cycle a renderer through this sequence repeatedly, e.g. each time the
 * user switches away from and back to the external-render screen, or when a new
 * renderer registers and replaces this one. Draw calls are only valid between
 * {@code onSurfaceReady} and {@code onSurfaceDestroyed}; do not hold onto the Surface
 * past {@code onSurfaceDestroyed}.
 */
oneway interface IClusterRenderer {
    /**
     * The cluster canvas Surface is ready to draw on, sized widthPx × heightPx.
     * Use Surface#lockCanvas()/unlockCanvasAndPost(), or an EGL/GL context, to draw.
     */
    void onSurfaceReady(in Surface surface, int widthPx, int heightPx);

    /** The Surface handed to onSurfaceReady is no longer valid. Stop drawing on it. */
    void onSurfaceDestroyed();

    /** This renderer now owns the cluster canvas — its drawing is visible on the car's display. */
    void onActivated();

    /** This renderer no longer owns the cluster canvas. Its drawing is not visible. */
    void onDeactivated();
}
