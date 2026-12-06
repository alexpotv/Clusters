package io.github.alexpotv.clusterapi;

import android.content.Intent;

/**
 * Constants needed to bind to the host's {@link IClusterDataService}.
 *
 * Usage:
 * <pre>{@code
 * Intent intent = new Intent(ClusterApiContract.ACTION_BIND_CLUSTER_DATA_SERVICE)
 *         .setPackage(ClusterApiContract.HOST_PACKAGE);
 * context.bindService(intent, connection, Context.BIND_AUTO_CREATE);
 * }</pre>
 *
 * The caller must hold {@link #PERMISSION_READ_VEHICLE_DATA} (declare it with
 * {@code <uses-permission>}) or the bind is rejected.
 */
public final class ClusterApiContract {

    /** Package of the app hosting {@link IClusterDataService}. Use with {@link Intent#setPackage}. */
    public static final String HOST_PACKAGE = "io.github.alexpotv.clusters";

    /** Action to bind to {@link IClusterDataService}. */
    public static final String ACTION_BIND_CLUSTER_DATA_SERVICE =
            "io.github.alexpotv.clusterapi.action.BIND_CLUSTER_DATA_SERVICE";

    /** Normal-protection permission required to bind to {@link IClusterDataService}. */
    public static final String PERMISSION_READ_VEHICLE_DATA =
            "io.github.alexpotv.clusterapi.permission.READ_VEHICLE_DATA";

    /**
     * Action to bind to {@code io.github.alexpotv.clusterapi.render.IClusterRenderService},
     * the entry point for drawing directly on the cluster canvas.
     */
    public static final String ACTION_BIND_CLUSTER_RENDER_SERVICE =
            "io.github.alexpotv.clusterapi.action.BIND_CLUSTER_RENDER_SERVICE";

    /**
     * Normal-protection permission required to register as the active cluster renderer.
     * Binding the render service only requires {@link #PERMISSION_READ_VEHICLE_DATA};
     * this stronger permission is checked on {@code registerRenderer} itself, since it
     * grants the caller a real (if low-stakes) capability: drawing on the cluster display.
     */
    public static final String PERMISSION_RENDER_CLUSTER_DISPLAY =
            "io.github.alexpotv.clusterapi.permission.RENDER_CLUSTER_DISPLAY";

    private ClusterApiContract() {}
}
